package Service;
import java.time.LocalDate;

public class FoundReportRequest {
    public int userId;
    public int categoryId;
    public String itemName;
    public String color;
    public String brand;
    public String itemDescription;
    public int foundLocationId;
    public LocalDate foundDate;
    public boolean handedToAdmin;
}

