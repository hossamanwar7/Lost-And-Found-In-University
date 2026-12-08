package model;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

/** Model for SQL table Users. Uniqueness (Email) is enforced by SQL constraints. */
public final class User {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private Integer userID;
    private int roleID;
    private String fullName;
    private String email;
    private String phone;
    private String passwordHash;
    private boolean active = true;                         // DB default: 1
    private LocalDateTime createdAt = LocalDateTime.now(); // DB default: SYSDATETIME()

    public User() {}

    /** New row: IsActive = true and CreatedAt = now, like the DB defaults. */
    public User(int roleID, String fullName, String email, String phone, String passwordHash) {
        setRoleID(roleID);
        setFullName(fullName);
        setEmail(email);
        setPhone(phone);
        setPasswordHash(passwordHash);
    }

    /** Existing row loaded from SQL Server. */
    public User(int userID, int roleID, String fullName, String email, String phone,
                String passwordHash, boolean active, LocalDateTime createdAt) {
        this(roleID, fullName, email, phone, passwordHash);
        setUserID(userID);
        setActive(active);
        setCreatedAt(createdAt);
    }

    public Integer getUserID() { return userID; }
    public void setUserID(int value) {
        Validate.positive("UserID", value);
        if (this.userID != null && this.userID != value) throw new IllegalStateException("UserID already assigned");
        this.userID = value;
    }

    public int getRoleID() { return roleID; }
    public void setRoleID(int value) { this.roleID = Validate.positive("RoleID", value); }

    public String getFullName() { return fullName; }
    public void setFullName(String value) { this.fullName = Validate.required("FullName", value, 100); }

    public String getEmail() { return email; }
    public void setEmail(String value) {
        Validate.required("Email", value, 100);
        if (!EMAIL_PATTERN.matcher(value).matches()) throw new IllegalArgumentException("Invalid email format");
        this.email = value;
    }

    public String getPhone() { return phone; }
    public void setPhone(String value) { this.phone = Validate.optional("Phone", value, 20); }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String value) { this.passwordHash = Validate.required("PasswordHash", value, 255); }

    public boolean isActive() { return active; }
    public void setActive(boolean value) { this.active = value; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime value) { this.createdAt = Validate.notNull("CreatedAt", value); }

    /** Never include passwordHash here. */
    @Override
    public String toString() { return "User{userID=" + userID + ", roleID=" + roleID + ", email=" + email + "}"; }
}
