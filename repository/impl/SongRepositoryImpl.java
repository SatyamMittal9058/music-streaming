package repository.impl;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import domain.Song;
import repository.SongRepository;

import java.util.List;
import java.util.stream.Collectors;

public class SongRepositoryImpl implements SongRepository {
  private Map<String, Song> songByIds = new ConcurrentHashMap<>();
  private Map<String, String> songsBySongsId = new ConcurrentHashMap<>();

  @Override
  public Song save(Song song){
    songByIds.put(song.getId(), song);
    songsBySongsId(song.getSongId(), song.getId());
    return song;
  }

  @Override
  public Optional<Song> findById(String id){
    return Optional.ofNullable(songByIds.get(id));
  }

  @Override
  public Optional<Song> findBySongId(String songId){
    String id = songsBySongsId.get(songId);
    if(id == null) Optional.empty();
    return Optional.ofNullable(songByIds.get(id));
  }

  @Override
  public List<Song> findByTitle(String title){
    String lowerTittle = title.toLowerCase();
    return songByIds.values().stream().filter(song-> song.getTitle().toLowerCase().contains(lowerTittle)).collect(Collectors.toList());
  }

  @Override 
  public List<Song> findByArtistId(String artistId){
    return songByIds.values().stream().filter(song-> song.getArtistId().equals(artistId)).collect(Collectors.toList());
  }

  @Override
  public List<Song> findByAlbumId(String albumId){
    return songByIds.values().stream().filter(song-> albumId!=null && song.getAlbumId().equals(albumId)).collect(Collectors.toList());
  }

  @Override
  public List<Song> findByGenre(String genre){
    String lowerGenre = genre.toLowerCase();
    return songByIds.values().stream().filter(song-> song.getGenre().toLowerCase().contains(lowerGenre)).collect(Collectors.toList());
  }

  @Override
  public List<Song> findAllByIds(List<String> songIds) {
    return songIds.stream().map(this::findBySongId).filter(Optional::isPresent).map(Optional::get).collect(Collectors.toList());
  }
}

// songIds
//    ↓
// List<String>
//    ↓ stream()
// IDs
//    ↓ map(findBySongId)
// Optional<Song>
//    ↓ filter(isPresent)
// Optional<Song>
//    ↓ map(get)
// Song
//    ↓ collect(toList)
// List<Song>
