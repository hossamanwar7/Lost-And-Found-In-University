package model;

/** Model for SQL table Roles. */
public final class Role {
    private Integer roleID;
    private String roleName;
    private String description;

    public Role() {}

    /** New row: no manually supplied primary key. */
    public Role(String roleName, String description) {
        setRoleName(roleName);
        setDescription(description);
    }

    /** Existing row loaded from SQL Server. */
    public Role(int roleID, String roleName, String description) {
        this(roleName, description);
        setRoleID(roleID);
    }

    public Integer getRoleID() { return roleID; }
    public void setRoleID(int value) {
        Validate.positive("RoleID", value);
        if (this.roleID != null && this.roleID != value) throw new IllegalStateException("RoleID already assigned");
        this.roleID = value;
    }

    public String getRoleName() { return roleName; }
    public void setRoleName(String value) { this.roleName = Validate.required("RoleName", value, 20); }

    public String getDescription() { return description; }
    public void setDescription(String value) { this.description = Validate.optional("Description", value, 100); }

    @Override
    public String toString() { return "Role{roleID=" + roleID + ", roleName=" + roleName + "}"; }
}
