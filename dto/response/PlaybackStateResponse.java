package dto.response;

import domain.PlaybackStatus;
import domain.RepeatMode;
import domain.Song;
import java.util.List;

public class PlaybackStateResponse {
  
        private String sessionId;
        private Song currentSong;
        private long currentPosition;
        private List<Song> queue;
        private boolean shuffleMode;
        private RepeatMode repeatMode;
        private PlaybackStatus status;
        private String streamUrl;

        // Getters and setters
        public String getSessionId() { return sessionId; }
        public void setSessionId(String sessionId) { this.sessionId = sessionId; }
        public Song getCurrentSong() { return currentSong; }
        public void setCurrentSong(Song currentSong) { this.currentSong = currentSong; }
        public long getCurrentPosition() { return currentPosition; }
        public void setCurrentPosition(long currentPosition) { this.currentPosition = currentPosition; }
        public List<Song> getQueue() { return queue; }
        public void setQueue(List<Song> queue) { this.queue = queue; }
        public boolean isShuffleMode() { return shuffleMode; }
        public void setShuffleMode(boolean shuffleMode) { this.shuffleMode = shuffleMode; }
        public RepeatMode getRepeatMode() { return repeatMode; }
        public void setRepeatMode(RepeatMode repeatMode) { this.repeatMode = repeatMode; }
        public PlaybackStatus getStatus() { return status; }
        public void setStatus(PlaybackStatus status) { this.status = status; }
        public String getStreamUrl() { return streamUrl; }
        public void setStreamUrl(String streamUrl) { this.streamUrl = streamUrl; }
}
