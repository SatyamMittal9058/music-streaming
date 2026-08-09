package service;

import java.util.Optional;

import domain.AudioQuality;
import domain.SubscriptionTier;
import domain.User;
import repository.SongRepository;
import repository.UserRepository;

public class StreamingService {
  private SongRepository songRepository;
    private UserRepository userRepository;
    private CacheService cacheService;

    public StreamingService(SongRepository songRepository, UserRepository userRepository, 
                            CacheService cacheService) {
        this.songRepository = songRepository;
        this.userRepository = userRepository;
        this.cacheService = cacheService;
    }

    public String getStreamUrl(String songId, String userId) {
        Optional<Song> songOpt = songRepository.findBySongId(songId);
        if (songOpt.isEmpty()) {
            throw new IllegalArgumentException("Song not found: " + songId);
        }

        // Determine quality based on subscription tier
        Optional<User> userOpt = userRepository.findById(userId);
        AudioQuality quality = AudioQuality.STANDARD;
        if (userOpt.isPresent() && userOpt.get().getSubscriptionTier() == SubscriptionTier.PREMIUM) {
            quality = AudioQuality.PREMIUM;
        }

        Song song = songOpt.get();
        // TODO: Generate actual stream URL with quality parameter
        return song.getAudioUrl() + "?quality=" + quality.name();
    }
  
  public byte[] getChunk(String songId, long start, long end) {
        // Check cache first
        Optional<byte[]> cachedChunk = cacheService.getChunk(songId, start, end);
        if (cachedChunk.isPresent()) {
            return cachedChunk.get();
        }
        byte[] chunk = new byte[(int)(end - start + 1)]; 
        cacheService.putChunk(songId, start, end, chunk);
        
        return chunk;
    }

    public void downloadFullSong(String songId, String deviceId) {
        // TODO: Download full song and store in device cache
        // This would be async in production
    }
}
