package repository;

import java.util.Optional;

import domain.Artist;
import java.util.List;

public interface ArtistRepository {
  Artist save(Artist artist);
  Optional<Artist> findById(String id);
  Optional<Artist> findByArtistId(String artistId);
  List<Artist> findByName(String name);
}
