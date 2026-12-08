package Service;
import java.util.ArrayList;
import java.util.List;

public class ClaimRequest {

    public static class Evidence {
        public int attachmentId;
        public String description;
    }

    public int userId;
    public int foundReportId;
    public List<Evidence> evidence = new ArrayList<>();
}
