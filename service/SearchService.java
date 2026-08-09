package service;

import java.util.ArrayList;
import java.util.List;

import domain.Album;
import domain.Artist;
import domain.Song;
import dto.response.SearchResponse;
import repository.AlbumRepository;
import repository.ArtistRepository;
import repository.SongRepository;

public class SearchService {

    private SongRepository songRepository;
    private ArtistRepository artistRepository;
    private AlbumRepository albumRepository;

    public SearchService(SearchRepository searchRepository, SongRepository songRepository, ArtistRepository artistRepository, AlbumRepository albumRepository) {
        this.songRepository = songRepository;
        this.artistRepository = artistRepository;
        this.albumRepository = albumRepository;
    }

    public SearchResponse search(String query, String type){
      SearchResponse searchResponse = new SearchResponse();
      searchResponse.setSongs(songRepository.findByTitle(query));
      searchResponse.setArtists(artistRepository.findByName(query));
      searchResponse.setAlbums(albumRepository.findByTitle(query));
      return searchResponse;
    }

}
