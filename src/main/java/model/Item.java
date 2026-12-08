package model;

import java.util.Set;

/** Model for SQL table Items. */
public final class Item {
    /** Mirrors CK_Items_Status. */
    public static final Set<String> STATUSES = Set.of("Lost", "Found", "Claimed", "Returned");

    private Integer itemID;
    private int categoryID;
    private String itemName;
    private String color;
    private String brand;
    private String description;
    private String currentStatus = "Lost"; // DB default

    public Item() {}

    /** New row: CurrentStatus = 'Lost' like the DB default. */
    public Item(int categoryID, String itemName, String color, String brand, String description) {
        setCategoryID(categoryID);
        setItemName(itemName);
        setColor(color);
        setBrand(brand);
        setDescription(description);
    }

    /** Existing row loaded from SQL Server. */
    public Item(int itemID, int categoryID, String itemName, String color, String brand,
                String description, String currentStatus) {
        this(categoryID, itemName, color, brand, description);
        setItemID(itemID);
        setCurrentStatus(currentStatus);
    }

    public Integer getItemID() { return itemID; }
    public void setItemID(int value) {
        Validate.positive("ItemID", value);
        if (this.itemID != null && this.itemID != value) throw new IllegalStateException("ItemID already assigned");
        this.itemID = value;
    }

    public int getCategoryID() { return categoryID; }
    public void setCategoryID(int value) { this.categoryID = Validate.positive("CategoryID", value); }

    public String getItemName() { return itemName; }
    public void setItemName(String value) { this.itemName = Validate.required("ItemName", value, 50); }

    public String getColor() { return color; }
    public void setColor(String value) { this.color = Validate.optional("Color", value, 30); }

    public String getBrand() { return brand; }
    public void setBrand(String value) { this.brand = Validate.optional("Brand", value, 30); }

    public String getDescription() { return description; }
    public void setDescription(String value) { this.description = Validate.optional("Description", value, 100); }

    public String getCurrentStatus() { return currentStatus; }
    public void setCurrentStatus(String value) {
        Validate.required("CurrentStatus", value, 20);
        if (!STATUSES.contains(value)) throw new IllegalArgumentException("CurrentStatus must be one of " + STATUSES);
        this.currentStatus = value;
    }

    @Override
    public String toString() { return "Item{itemID=" + itemID + ", itemName=" + itemName + ", status=" + currentStatus + "}"; }
}
