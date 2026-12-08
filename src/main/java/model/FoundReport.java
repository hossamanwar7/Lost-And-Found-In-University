package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Model for SQL table FoundReports. ItemID is UNIQUE: one found report per item. */
public final class FoundReport {
    private Integer foundReportID;
    private int itemID;
    private int userID;
    private int foundLocationID;
    private LocalDate foundDate;
    private LocalDateTime createdAt = LocalDateTime.now(); // DB default: SYSDATETIME()
    private boolean handedToAdmin;                         // DB default: 0

    public FoundReport() {}

    /** New row: CreatedAt = now, HandedToAdmin = false. */
    public FoundReport(int itemID, int userID, int foundLocationID, LocalDate foundDate) {
        setItemID(itemID);
        setUserID(userID);
        setFoundLocationID(foundLocationID);
        setFoundDate(foundDate);
    }

    /** Existing row loaded from SQL Server. */
    public FoundReport(int foundReportID, int itemID, int userID, int foundLocationID,
                       LocalDate foundDate, LocalDateTime createdAt, boolean handedToAdmin) {
        this(itemID, userID, foundLocationID, foundDate);
        setFoundReportID(foundReportID);
        setCreatedAt(createdAt);
        setHandedToAdmin(handedToAdmin);
    }

    public Integer getFoundReportID() { return foundReportID; }
    public void setFoundReportID(int value) {
        Validate.positive("FoundReportID", value);
        if (this.foundReportID != null && this.foundReportID != value) throw new IllegalStateException("FoundReportID already assigned");
        this.foundReportID = value;
    }

    public int getItemID() { return itemID; }
    public void setItemID(int value) { this.itemID = Validate.positive("ItemID", value); }

    public int getUserID() { return userID; }
    public void setUserID(int value) { this.userID = Validate.positive("UserID", value); }

    public int getFoundLocationID() { return foundLocationID; }
    public void setFoundLocationID(int value) { this.foundLocationID = Validate.positive("FoundLocationID", value); }

    public LocalDate getFoundDate() { return foundDate; }
    public void setFoundDate(LocalDate value) { this.foundDate = Validate.notFuture("FoundDate", value); }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime value) { this.createdAt = Validate.notNull("CreatedAt", value); }

    public boolean isHandedToAdmin() { return handedToAdmin; }
    public void setHandedToAdmin(boolean value) { this.handedToAdmin = value; }

    @Override
    public String toString() { return "FoundReport{foundReportID=" + foundReportID + ", itemID=" + itemID + ", userID=" + userID + "}"; }
}
