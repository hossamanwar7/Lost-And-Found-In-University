package model;

import java.time.LocalDate;

/** Search/filter options sent by the front end. Any field left null is ignored. */
public class SearchCriteria {
    public static final String LOST = "LOST";
    public static final String FOUND = "FOUND";

    public String keyword;          // name, brand, color, description or category name
    public Integer categoryId;
    public Integer locationId;      // last seen location (lost) or found location (found)
    public String status;           // Lost / Found / Claimed / Returned
    public String reportType;       // LOST or FOUND
    public String color;
    public LocalDate dateFrom;      // lost/found date >= dateFrom
    public LocalDate dateTo;        // lost/found date <= dateTo
    public boolean includeClosed;   // false: hide Claimed/Returned when no status is chosen
    public int page = 1;
    public int pageSize = 10;
}
