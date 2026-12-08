package Service;

import dao.CategoryDAO;
import dao.ItemDAO;
import dao.ItemSearchDAO;
import dao.ItemStatusHistoryDAO;
import dao.LocationDAO;

import model.Category;
import model.Item;
import model.ItemSearchResult;
import model.ItemStatusHistory;
import model.Location;
import model.SearchCriteria;

import java.util.ArrayList;
import java.util.List;

public class SearchService {

    private static final int MAX_PAGE_SIZE = 50;

    private final TransactionManager tx;
    private final ValidationService validator = new ValidationService();

    private final ItemSearchDAO itemSearchDAO = new ItemSearchDAO();
    private final ItemDAO itemDAO = new ItemDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final LocationDAO locationDAO = new LocationDAO();
    private final ItemStatusHistoryDAO historyDAO = new ItemStatusHistoryDAO();

    public SearchService(TransactionManager tx) {
        this.tx = tx;
    }

    // ---------------------------------------------------------------
    // 1) Search + filters + paging
    // ---------------------------------------------------------------
    public SearchPage search(SearchCriteria criteria) {
        SearchCriteria c = criteria == null ? new SearchCriteria() : criteria;
        validate(c);

        return tx.execute(con -> {
            long total = itemSearchDAO.count(con, c);
            List<ItemSearchResult> results = total == 0
                    ? new ArrayList<>()
                    : itemSearchDAO.search(con, c);

            return new SearchPage(results, total, c.page, c.pageSize);
        });
    }

    // ---------------------------------------------------------------
    // 2) Data the front end needs to fill the filter dropdowns
    // ---------------------------------------------------------------
    public List<Category> getCategories() {
        return tx.execute(categoryDAO::findAll);
    }

    public List<Location> getLocations() {
        return tx.execute(locationDAO::findAll);
    }

    // ---------------------------------------------------------------
    // 3) Status history of an item (oldest -> newest)
    // ---------------------------------------------------------------
    public List<ItemStatusHistory> getItemHistory(int itemId) {
        validator.validatePositiveId(itemId, "Item ID");

        return tx.execute(con -> {
            Item item = itemDAO.findById(con, itemId)
                    .orElseThrow(() -> new NotFoundException("Item not found: " + itemId));

            return historyDAO.findByItemId(con, item.getItemID());
        });
    }

    // ---------------------------------------------------------------
    // Validation
    // ---------------------------------------------------------------
    private void validate(SearchCriteria c) {
        validator.validateOptional(c.keyword, 100, "Keyword");
        validator.validateOptional(c.color, 30, "Color");
        validator.validatePositiveIdOrNull(c.categoryId, "Category");
        validator.validatePositiveIdOrNull(c.locationId, "Location");

        if (c.status != null && !c.status.isBlank()) {
            validator.validateStatus(c.status, Item.STATUSES, "Status");
        }

        if (c.reportType != null
                && !SearchCriteria.LOST.equals(c.reportType)
                && !SearchCriteria.FOUND.equals(c.reportType)) {
            throw new ValidationException("Report type must be LOST or FOUND.");
        }

        if (c.dateFrom != null && c.dateTo != null && c.dateFrom.isAfter(c.dateTo)) {
            throw new ValidationException("Start date can't be after end date.");
        }

        if (c.page < 1) {
            throw new ValidationException("Page must be 1 or more.");
        }

        if (c.pageSize < 1 || c.pageSize > MAX_PAGE_SIZE) {
            throw new ValidationException(
                    "Page size must be between 1 and " + MAX_PAGE_SIZE + "."
            );
        }
    }
}