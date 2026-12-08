package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * One row in the search results:
 * item + category + report + location in a flat shape.
 */
public class ItemSearchResult {

    public int itemId;
    public String itemName;
    public String color;
    public String brand;
    public String description;
    public String status;

    public int categoryId;
    public String categoryName;

    // LOST or FOUND
    public String reportType;

    public Integer lostReportId;
    public Integer foundReportId;

    public Integer locationId;
    public String locationName;
    public String building;

    public LocalDate eventDate;
    public LocalDateTime reportedAt;

    // Used by MatchingDAO
    public int reportUserId;
    public int matchScore;
}