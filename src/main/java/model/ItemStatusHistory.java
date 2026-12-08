package model;

import java.time.LocalDateTime;

/** Model for SQL table ItemStatusHistory. OldStatus is NULL for the first status. */
public final class ItemStatusHistory {
    private Integer historyID;
    private int itemID;
    private int changedBy;
    private String notes;
    private String oldStatus;
    private String newStatus;
    private LocalDateTime changeDate = LocalDateTime.now(); // DB default: SYSDATETIME()

    public ItemStatusHistory() {}

    /** New row: ChangeDate = now. */
    public ItemStatusHistory(int itemID, int changedBy, String notes, String oldStatus, String newStatus) {
        setItemID(itemID);
        setChangedBy(changedBy);
        setNotes(notes);
        setOldStatus(oldStatus);
        setNewStatus(newStatus);
    }

    /** Existing row loaded from SQL Server. */
    public ItemStatusHistory(int historyID, int itemID, int changedBy, String notes,
                             String oldStatus, String newStatus, LocalDateTime changeDate) {
        this(itemID, changedBy, notes, oldStatus, newStatus);
        setHistoryID(historyID);
        setChangeDate(changeDate);
    }

    public Integer getHistoryID() { return historyID; }
    public void setHistoryID(int value) {
        Validate.positive("HistoryID", value);
        if (this.historyID != null && this.historyID != value) throw new IllegalStateException("HistoryID already assigned");
        this.historyID = value;
    }

    public int getItemID() { return itemID; }
    public void setItemID(int value) { this.itemID = Validate.positive("ItemID", value); }

    public int getChangedBy() { return changedBy; }
    public void setChangedBy(int value) { this.changedBy = Validate.positive("ChangedBy", value); }

    public String getNotes() { return notes; }
    public void setNotes(String value) { this.notes = Validate.optional("Notes", value, 200); }

    public String getOldStatus() { return oldStatus; }
    public void setOldStatus(String value) { this.oldStatus = Validate.optional("OldStatus", value, 20); }

    public String getNewStatus() { return newStatus; }
    public void setNewStatus(String value) { this.newStatus = Validate.required("NewStatus", value, 20); }

    public LocalDateTime getChangeDate() { return changeDate; }
    public void setChangeDate(LocalDateTime value) { this.changeDate = Validate.notNull("ChangeDate", value); }

    @Override
    public String toString() {
        return "ItemStatusHistory{historyID=" + historyID + ", itemID=" + itemID + ", " + oldStatus + " -> " + newStatus + "}";
    }
}
