package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Model for SQL table LostReports. ItemID is UNIQUE: one lost report per item. */
public final class LostReport {
    private Integer lostReportID;
    private int itemID;
    private int userID;
    private int lastSeenLocationID;
    private String additionalDetails;
    private LocalDate lostDate;
    private LocalDateTime createdAt = LocalDateTime.now(); // DB default: SYSDATETIME()

    public LostReport() {}

    /** New row: CreatedAt = now. */
    public LostReport(int itemID, int userID, int lastSeenLocationID, String additionalDetails, LocalDate lostDate) {
        setItemID(itemID);
        setUserID(userID);
        setLastSeenLocationID(lastSeenLocationID);
        setAdditionalDetails(additionalDetails);
        setLostDate(lostDate);
    }

    /** Existing row loaded from SQL Server. */
    public LostReport(int lostReportID, int itemID, int userID, int lastSeenLocationID,
                      String additionalDetails, LocalDate lostDate, LocalDateTime createdAt) {
        this(itemID, userID, lastSeenLocationID, additionalDetails, lostDate);
        setLostReportID(lostReportID);
        setCreatedAt(createdAt);
    }

    public Integer getLostReportID() { return lostReportID; }
    public void setLostReportID(int value) {
        Validate.positive("LostReportID", value);
        if (this.lostReportID != null && this.lostReportID != value) throw new IllegalStateException("LostReportID already assigned");
        this.lostReportID = value;
    }

    public int getItemID() { return itemID; }
    public void setItemID(int value) {
        this.itemID = Validate.positive("ItemID", value); }

    public int getUserID() { return userID; }
    public void setUserID(int value) {
        this.userID = Validate.positive("UserID", value); }

    public int getLastSeenLocationID() { return lastSeenLocationID; }
    public void setLastSeenLocationID(int value) {
        this.lastSeenLocationID = Validate.positive("LastSeenLocationID", value); }

    public String getAdditionalDetails() { return additionalDetails; }
    public void setAdditionalDetails(String value) {
        this.additionalDetails = Validate.optional("AdditionalDetails", value, 100); }

    public LocalDate getLostDate() { return lostDate; }
    public void setLostDate(LocalDate value) {
        this.lostDate = Validate.notFuture("LostDate", value); }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime value) {
        this.createdAt = Validate.notNull("CreatedAt", value); }

    @Override
    public String toString() { return "LostReport{lostReportID=" + lostReportID
            + ", itemID=" + itemID + ", userID=" + userID + "}"; }
}
