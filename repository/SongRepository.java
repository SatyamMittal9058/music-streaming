package repository;

import java.util.Optional;

import domain.Song;
import java.util.List;

public interface  SongRepository {
  Song save(Song song);
  Optional<Song> findBySongId(String songId);
  Optional<Song> findById(String id);
  List<Song> findByAlbumId(String AlbumId);
  List<Song> findByArtistId(String ArtistId);
  List<Song> findByTitle(String title);
  List<Song> findByGenre(String genre);
  List<Song> findAllByIds(List<String> songIds);
}
