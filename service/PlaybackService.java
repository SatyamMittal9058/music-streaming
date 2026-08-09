package service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import domain.Album;
import domain.ListeningHistory;
import domain.PlaybackSession;
import domain.PlaybackSource;
import domain.PlaybackStatus;
import domain.Playlist;
import domain.RepeatMode;
import domain.Song;
import domain.User;
import dto.response.PlaybackStateResponse;

import java.util.ArrayList;
import java.util.stream.Collectors;
import repository.AlbumRepository;
import repository.ListeningHistoryRepository;
import repository.PlaybackSessionRepository;
import repository.PlaylistRepository;
import repository.SongRepository;
import repository.UserRepository;

public class PlaybackService {

    private AlbumRepository albumRepository;
    private SongRepository songRepository;
    private PlaybackSessionRepository sessionRepository;
    private PlaylistRepository playlistRepository;
    private UserRepository userRepository;
    private ListeningHistoryRepository listeningHistoryRepository;
    private StreamingService streamingService;

    public PlaybackService(PlaybackSessionRepository sessionRepository, SongRepository songRepository,
            AlbumRepository albumRepository, PlaylistRepository playlistRepository,
            UserRepository userRepository, ListeningHistoryRepository listeningHistoryRepository,
            StreamingService streamingService) {
        this.sessionRepository = sessionRepository;
        this.songRepository = songRepository;
        this.albumRepository = albumRepository;
        this.playlistRepository = playlistRepository;
        this.userRepository = userRepository;
        this.listeningHistoryRepository = listeningHistoryRepository;
        this.streamingService = streamingService;
    }

    public PlaybackStateResponse play(String userId, PlaybackSource sourceType, String sourceId, Long startPosition) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("No user found");
        }

        List<String> queue = buildQueue(sourceType, sourceId);
        PlaybackSession session;

        if (queue.isEmpty()) {
            throw new IllegalArgumentException("No songs found");
        }
        String currentSongId = queue.get(0);
        Long currentPosition = startPosition != null ? startPosition : 0;

        Optional<PlaybackSession> existingSession = sessionRepository.findByUserId(userId);
        PlaybackSession session;

        if (existingSession.isPresent()) {
            session = existingSession.get();
            session.setCurrentSongId(currentSongId);
            session.setCurrentPosition(currentPosition);
            session.setQueue(queue);
            session.setPlaybackSource(sourceType);
            session.setSourceId(sourceId);
            session.setStatus(PlaybackStatus.PLAYING);
            session.setLastUpdatedAt(System.currentTimeMillis());
        } else {
            String id = UUID.randomUUID().toString();
            String sessionId = "SESS_" + id.substring(0, 8);
            long now = System.currentTimeMillis();

            session = new PlaybackSession(id, sessionId, userId, currentSongId, position,
                    sourceType, sourceId, queue, false, RepeatMode.OFF,
                    PlaybackStatus.PLAYING, "device_" + userId, now, now);
        }

        sessionRepository.save(session);
        String streamUrl = streamingService.getStreamUrl(currentSongId, userId);

        return buildPlaybackStateResponse(session, streamUrl);

    }

    public List<String> buildQueue(PlaybackSource sourceType, String sourceId) {
        switch (sourceType) {
            case SONG:
                return Collections.singletonList(sourceId);
            case ALBUM:
                return buildAlbumQueue(sourceId);
            case PLAYLIST:
                return buildPlaylistQueue(sourceId);
            default:
                throw new AssertionError();
        }
    }

    public List<String> buildAlbumQueue(String sourceId) {
        Optional<Album> albumOpt = albumRepository.findByAlbumId(sourceId);
        if (albumOpt.isEmpty()) {
            return Collections.emptyList();
        }

        List<Song> songs = songRepository.findByAlbumId(sourceId);
        return songs.stream().map(Song::getSongId).collect(Collectors.toList());
    }

    public List<String> buildPlayListQueue(String sourceId) {
        Optional<Playlist> playlistOpt = playlistRepository.findByPlaylistId(sourceId);
        if (playlistOpt.isEmpty()) {
            return Collections.emptyList();
        }
        return new ArrayList<>(playlistOpt.get().getSongIds());
    }

    private PlaybackStateResponse buildPlaybackStateResponse(PlaybackSession session, String streamUrl) {
        PlaybackStateResponse response = new PlaybackStateResponse();
        response.setSessionId(session.getSessionId());

        Optional<Song> songOpt = songRepository.findBySongId(session.getCurrentSongId());
        if (songOpt.isPresent()) {
            response.setCurrentSong(songOpt.get());
        }

        response.setCurrentPosition(session.getCurrentPosition());
        response.setQueue(session.getQueue().stream().map(songId -> songRepository.findBySongId(songId).orElse(null))
                .filter(Objects::nonNull)
                .collect(java.util.stream.Collectors.toList()));
        response.setShuffleMode(session.isShuffleMode());
        response.setRepeatMode(session.getRepeatMode());
        response.setStatus(session.getStatus());
        response.setStreamUrl(streamUrl);

        return response;
    }

    public PlaybackStateResponse pause(String sessionId) {
        PlaybackSession session = getSession(sessionId);
        // State Pattern can check for transition 
        // User 
        session.setStatus(PlaybackStatus.PAUSED);
        session.setLastUpdatedAt(System.currentTimeMillis());
        session = sessionRepository.save(session);
        return buildPlaybackStateResponse(session, null);
    }

    public PlaybackStateResponse resume(String sessionId) {
        PlaybackSession session = getSession(sessionId);
        session.setStatus(PlaybackStatus.PLAYING);
        session.setLastUpdatedAt(System.currentTimeMillis());
        session = sessionRepository.save(session);
        return buildPlaybackStateResponse(session, null);
    }

    public PlaybackStateResponse skipNext(String sessionId) {
        PlaybackSession session = getSession(sessionId);
        saveListeningHistory(session.getUserId(), session.getCurrentSongId(), session.getCurrentPosition(), false);

        String nextSongId = getNextSong(session);
        if (nextSongId == null) {
            session.setStatus(PlaybackStatus.STOPPED);
        } else {
            session.setCurrentSongId(nextSongId);
            session.setCurrentPosition(0);
        }
        session.setLastUpdatedAt(System.currentTimeMillis());
        session = sessionRepository.save(session);

        String streamUrl = nextSongId != null ? streamingService.getStreamUrl(nextSongId, session.getUserId()) : null;
        return buildPlaybackStateResponse(session, streamUrl);
    }

    public PlaybackStateResponse skipPrevious(String sessionId) {
        PlaybackSession session = getSession(sessionId);
        String prevSongId = getPreviousSong(session);
        if (prevSongId != null) {
            session.setCurrentSongId(prevSongId);
            session.setCurrentPosition(0);
        }
        session.setLastUpdatedAt(System.currentTimeMillis());
        session = sessionRepository.save(session);

        String streamUrl = prevSongId != null ? streamingService.getStreamUrl(prevSongId, session.getUserId()) : null;
        return buildPlaybackStateResponse(session, streamUrl);
    }

    private PlaybackSession getSession(String sessionId) {
        Optional<PlaybackSession> sessionOpt = sessionRepository.findBySessionId(sessionId);
        if (sessionOpt.isEmpty()) {
            throw new IllegalArgumentException("Session not found: " + sessionId);
        }
        return sessionOpt.get();
    }

    private void saveListeningHistory(String userId, String songId, long playDuration, boolean completed) {
        long now = System.currentTimeMillis();

        // Check if history exists for today
        ListeningHistory existing = listeningHistoryRepository.findByUserIdAndSongIdAndDate(userId, songId, now);

        if (existing != null) {
            // Update existing
            existing.setPlayDuration(playDuration);
            existing.setCompleted(completed);
            existing.setPlayedAt(now);
            listeningHistoryRepository.save(existing);
        } else {
            // Create new
            String id = UUID.randomUUID().toString();
            ListeningHistory history = new ListeningHistory(id, userId, songId, now, playDuration, completed);
            listeningHistoryRepository.save(history);
        }
    }

    private String getNextSong(PlaybackSession session) {
        List<String> queue = session.getQueue();
        if (queue.isEmpty()) {
            return null;
        }

        int currentIndex = queue.indexOf(session.getCurrentSongId());
        if (currentIndex == -1) {
            return queue.get(0);
        }

        switch (session.getRepeatMode()) {
            case ONE:
                return session.getCurrentSongId();
            case OFF:
            default:
                if (currentIndex + 1 < queue.size()) {
                    return queue.get(currentIndex + 1);
                }
                return null;
        }
    }

    public String getPreviousSong(PlaybackSession session) {
        List<String> queue = session.getQueue();
        if (queue.isEmpty()) {
            return null;
        }
        int currentIndex = queue.indexOf(session.getCurrentSongId());
        if (currentIndex <= 0) {
            return null;
        }
        return queue.get(currentIndex - 1);
    }

    public PlaybackStateResponse getState(String sessionId) {
        PlaybackSession session = getSession(sessionId);
        return buildPlaybackStateResponse(session, null);
    }

    public void updatePosition(String sessionId, long position) {
        PlaybackSession session = getSession(sessionId);
        session.setCurrentPosition(position);
        session.setLastUpdatedAt(System.currentTimeMillis());
        sessionRepository.save(session);

        // Save/update listening history
        Optional<Song> songOpt = songRepository.findBySongId(session.getCurrentSongId());
        if (songOpt.isPresent()) {
            Song song = songOpt.get();
            boolean completed = position >= (song.getDuration() * COMPLETION_THRESHOLD);
            saveListeningHistory(session.getUserId(), session.getCurrentSongId(), position, completed);
        }
    }

    public PlaybackStateResponse toggleShuffle(String sessionId, boolean enabled) {
        // Enabled is true 
        // Shuffle the queue you have in the session 
        PlaybackSession session = getSession(sessionId);
        session.setShuffleMode(enabled);
        session.setLastUpdatedAt(System.currentTimeMillis());
        session = sessionRepository.save(session);
        return buildPlaybackStateResponse(session, null);
    }

    public PlaybackStateResponse setRepeatMode(String sessionId, RepeatMode mode) {
        PlaybackSession session = getSession(sessionId);
        session.setRepeatMode(mode);
        session.setLastUpdatedAt(System.currentTimeMillis());
        session = sessionRepository.save(session);
        return buildPlaybackStateResponse(session, null);
    }

  }
