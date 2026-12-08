 package dao;

import  model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDAO {

    private static final String SELECT_ALL_COLUMNS =
            "SELECT UserID, RoleID, FullName, Email, Phone, PasswordHash, IsActive, CreatedAt "
            + "FROM Users";

    // 1) تسجيل حساب جديد
    public void insert(Connection con, User user) {
        String sql = "INSERT INTO Users "
                + "(RoleID, FullName, Email, Phone, PasswordHash, IsActive, CreatedAt) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps =
                con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, user.getRoleID());
            ps.setString(2, user.getFullName());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getPasswordHash());
            ps.setBoolean(6, user.isActive());
            ps.setTimestamp(7, Timestamp.valueOf(user.getCreatedAt()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setUserID(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert user: " + user.getEmail(), e);
        }
    }

    // 2) هات مستخدم برقمه
    public Optional<User> findById(Connection con, int userId) {
        String sql = SELECT_ALL_COLUMNS + " WHERE UserID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user with ID: " + userId, e);
        }
    }

    // 3) هات مستخدم بإيميله (تسجيل الدخول) - بترجّعه حتى لو حسابه معطّل
    public Optional<User> findByEmail(Connection con, String email) {
        String sql = SELECT_ALL_COLUMNS + " WHERE Email = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user by email: " + email, e);
        }
    }

    // 4) هل الإيميل ده مستخدم قبل كده؟ (آه / لأ)
    public boolean existsByEmail(Connection con, String email) {
        String sql = "SELECT 1 FROM Users WHERE Email = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check email: " + email, e);
        }
    }

    // 5) هات كل المستخدمين
    public List<User> findAll(Connection con) {
        String sql = SELECT_ALL_COLUMNS + " ORDER BY UserID ASC";
        List<User> users = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(mapRow(rs));
            }
            return users;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load users", e);
        }
    }

    // 6) هات كل المستخدمين اللي دورهم كذا
    public List<User> findByRole(Connection con, int roleId) {
        String sql = SELECT_ALL_COLUMNS + " WHERE RoleID = ? ORDER BY UserID ASC";
        List<User> users = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, roleId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(mapRow(rs));
                }
            }
            return users;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load users of role: " + roleId, e);
        }
    }

    // 7) تعديل بيانات المستخدم (الاسم والتليفون فقط)
    public void update(Connection con, User user) {
        String sql = "UPDATE Users SET FullName = ?, Phone = ? WHERE UserID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getPhone());
            ps.setInt(3, user.getUserID());
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new IllegalStateException("User not found: " + user.getUserID());
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update user: " + user.getUserID(), e);
        }
    }

    // 8) تغيير الباسورد (بيجي مشفّر من شخص 5)
    public void updatePasswordHash(Connection con, int userId, String newPasswordHash) {
        String sql = "UPDATE Users SET PasswordHash = ? WHERE UserID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newPasswordHash);
            ps.setInt(2, userId);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new IllegalStateException("User not found: " + userId);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update password of user: " + userId, e);
        }
    }

    // 9) تعطيل حساب
    public void deactivate(Connection con, int userId) {
        setActive(con, userId, false);
    }

    // 10) إعادة تفعيل حساب
    public void activate(Connection con, int userId) {
        setActive(con, userId, true);
    }

    // دالة مساعدة بيستخدمها التعطيل والتفعيل
    private void setActive(Connection con, int userId, boolean active) {
        String sql = "UPDATE Users SET IsActive = ? WHERE UserID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, userId);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new IllegalStateException("User not found: " + userId);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to change active status of user: " + userId, e);
        }
    }

    // بتحول صف من الداتا بيز لكائن User
    private User mapRow(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("UserID"),
                rs.getInt("RoleID"),
                rs.getString("FullName"),
                rs.getString("Email"),
                rs.getString("Phone"),
                rs.getString("PasswordHash"),
                rs.getBoolean("IsActive"),
                rs.getTimestamp("CreatedAt").toLocalDateTime()
        );
    }
}