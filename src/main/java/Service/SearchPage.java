package Service;

import model.ItemSearchResult;

import java.util.List;

/**
 * One page of search results + the info the front end needs to draw the pager.
 */
public class SearchPage {

    public final List<ItemSearchResult> results;
    public final long total;
    public final int page;
    public final int pageSize;
    public final int totalPages;

    public SearchPage(
            List<ItemSearchResult> results,
            long total,
            int page,
            int pageSize
    ) {
        this.results = results;
        this.total = total;
        this.page = page;
        this.pageSize = pageSize;
        this.totalPages = (int) Math.ceil((double) total / pageSize);
    }
}