package model;

/** Model for SQL table Locations. */
public final class Location {
    private Integer locationID;
    private String locationName;
    private String details;
    private String building;

    public Location() {}

    /** New row. */
    public Location(String locationName, String details, String building) {
        setLocationName(locationName);
        setDetails(details);
        setBuilding(building);
    }

    /** Existing row loaded from SQL Server. */
    public Location(int locationID, String locationName, String details, String building) {
        this(locationName, details, building);
        setLocationID(locationID);
    }

    public Integer getLocationID() { return locationID; }
    public void setLocationID(int value) {
        Validate.positive("LocationID", value);
        if (this.locationID != null && this.locationID != value) throw new IllegalStateException("LocationID already assigned");
        this.locationID = value;
    }

    public String getLocationName() { return locationName; }
    public void setLocationName(String value) { this.locationName = Validate.required("LocationName", value, 50); }

    public String getDetails() { return details; }
    public void setDetails(String value) { this.details = Validate.optional("Details", value, 100); }

    public String getBuilding() { return building; }
    public void setBuilding(String value) { this.building = Validate.optional("Building", value, 50); }

    @Override
    public String toString() { return "Location{locationID=" + locationID + ", locationName=" + locationName + ", building=" + building + "}"; }
}
