package controller;

import domain.Playlist;
import java.util.List;
import service.PlaylistService;

public class PlaylistController {
  private PlaylistService playlistService;

  public PlaylistController(PlaylistService playlistService){
    this.playlistService = playlistService;
  }

  public Playlist createPlaylist(String userId, String name, List<String> songIds){
    return playlistService.createPlaylist(userId, name, songIds);
  }

  public Playlist updatePlaylist(String playlistId, String userId, String name, List<String> songIds){
    return playlistService.updatePlaylist(playlistId, userId, name, songIds);
  } 


}
