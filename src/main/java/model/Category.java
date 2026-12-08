package model;

/** Model for SQL table Categories. */
public final class Category {
    private Integer categoryID;
    private String categoryName;
    private String description;

    public Category() {}

    /** New row. */
    public Category(String categoryName, String description) {
        setCategoryName(categoryName);
        setDescription(description);
    }

    /** Existing row loaded from SQL Server. */
    public Category(int categoryID, String categoryName, String description) {
        this(categoryName, description);
        setCategoryID(categoryID);
    }

    public Integer getCategoryID() { return categoryID; }
    public void setCategoryID(int value) {
        Validate.positive("CategoryID", value);
        if (this.categoryID != null && this.categoryID != value) throw new IllegalStateException("CategoryID already assigned");
        this.categoryID = value;
    }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String value) { this.categoryName = Validate.required("CategoryName", value, 50); }

    public String getDescription() { return description; }
    public void setDescription(String value) { this.description = Validate.optional("Description", value, 100); }

    @Override
    public String toString() { return "Category{categoryID=" + categoryID + ", categoryName=" + categoryName + "}"; }
}
