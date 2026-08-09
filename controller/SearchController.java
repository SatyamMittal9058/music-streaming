package controller;

import dto.response.SearchResponse;
import service.SearchService;

public class SearchController {
  private SearchService searchService;

  public SearchController(SearchService searchService){
    this.searchService = searchService;
  }

  public SearchResponse search(String query, String type){
    return searchService.search(query, type);
  }
}
