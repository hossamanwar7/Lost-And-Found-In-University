package Controller;

import Service.SearchService;
import Service.SearchPage;

import model.SearchCriteria;
import model.ItemSearchResult;
import  model.Category;
import model.Location;
import  model.ItemStatusHistory;

import java.util.List;

public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {

        if (searchService == null) {
            throw new IllegalArgumentException(
                    "SearchService cannot be null"
            );
        }

        this.searchService = searchService;
    }

    // Search items with filters and pagination
    public SearchPage search(SearchCriteria criteria) {
        return searchService.search(criteria);
    }

    // Get categories for filter dropdown
    public List<Category> getCategories() {
        return searchService.getCategories();
    }

    // Get locations for filter dropdown
    public List<Location> getLocations() {
        return searchService.getLocations();
    }

    // Get item status history
    public List<ItemStatusHistory> getItemHistory(int itemId) {
        return searchService.getItemHistory(itemId);
    }
}