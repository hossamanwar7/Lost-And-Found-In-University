package model;

import java.time.LocalDateTime;

/** Model for SQL table Notifications. */
public final class Notification {
    private Integer notificationID;
    private int userID;
    private int itemID;
    private String title;
    private String message;
    private LocalDateTime createdAt = LocalDateTime.now(); // DB default: SYSDATETIME()
    private boolean read;                                  // DB default: 0 (column IsRead)

    public Notification() {}

    /** New row: CreatedAt = now, IsRead = false. */
    public Notification(int userID, int itemID, String title, String message) {
        setUserID(userID);
        setItemID(itemID);
        setTitle(title);
        setMessage(message);
    }

    /** Existing row loaded from SQL Server. */
    public Notification(int notificationID, int userID, int itemID, String title, String message,
                        LocalDateTime createdAt, boolean read) {
        this(userID, itemID, title, message);
        setNotificationID(notificationID);
        setCreatedAt(createdAt);
        setRead(read);
    }

    public Integer getNotificationID() { return notificationID; }
    public void setNotificationID(int value) {
        Validate.positive("NotificationID", value);
        if (this.notificationID != null && this.notificationID != value) throw new IllegalStateException("NotificationID already assigned");
        this.notificationID = value;
    }

    public int getUserID() { return userID; }
    public void setUserID(int value) { this.userID = Validate.positive("UserID", value); }

    public int getItemID() { return itemID; }
    public void setItemID(int value) { this.itemID = Validate.positive("ItemID", value); }

    public String getTitle() { return title; }
    public void setTitle(String value) { this.title = Validate.required("Title", value, 50); }

    public String getMessage() { return message; }
    public void setMessage(String value) { this.message = Validate.optional("Message", value, 200); }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime value) { this.createdAt = Validate.notNull("CreatedAt", value); }

    /** Maps to column IsRead. */
    public boolean isRead() { return read; }
    public void setRead(boolean value) { this.read = value; }

    @Override
    public String toString() { return "Notification{notificationID=" + notificationID + ", userID=" + userID + ", title=" + title + "}"; }
}
