package Service;

import java.time.LocalDate;

public class LostReportRequest {
    public int userId;
    public int categoryId;
    public String itemName;
    public String color;
    public String brand;
    public String itemDescription;
    public int lastSeenLocationId;
    public String additionalDetails;
    public LocalDate lostDate;
}
