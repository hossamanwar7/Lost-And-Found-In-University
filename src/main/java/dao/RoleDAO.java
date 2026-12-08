 package dao;

import model.Role;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RoleDAO {

    private static final String SELECT_ALL_COLUMNS =
            "SELECT RoleID, RoleName, Description FROM Roles";

    // 1) إضافة دور جديد
    public void insert(Connection con, Role role) {
        String sql = "INSERT INTO Roles (RoleName, Description) VALUES (?, ?)";
        try (PreparedStatement ps =
                con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, role.getRoleName());
            ps.setString(2, role.getDescription());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    role.setRoleID(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert role: " + role.getRoleName(), e);
        }
    }

    // 2) هات دور برقمه
    public Optional<Role> findById(Connection con, int roleId) {
        String sql = SELECT_ALL_COLUMNS + " WHERE RoleID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, roleId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find role with ID: " + roleId, e);
        }
    }

    // 3) هات دور باسمه
    public Optional<Role> findByName(Connection con, String roleName) {
        String sql = SELECT_ALL_COLUMNS + " WHERE RoleName = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, roleName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find role by name: " + roleName, e);
        }
    }

    // 4) هات كل الأدوار
    public List<Role> findAll(Connection con) {
        String sql = SELECT_ALL_COLUMNS + " ORDER BY RoleID ASC";
        List<Role> roles = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                roles.add(mapRow(rs));
            }
            return roles;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load roles", e);
        }
    }

    // 5) تعديل دور
    public void update(Connection con, Role role) {
        String sql = "UPDATE Roles SET RoleName = ?, Description = ? WHERE RoleID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, role.getRoleName());
            ps.setString(2, role.getDescription());
            ps.setInt(3, role.getRoleID());
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new IllegalStateException("Role not found: " + role.getRoleID());
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update role: " + role.getRoleID(), e);
        }
    }

    // 6) مسح دور
    public void deleteById(Connection con, int roleId) {
        String sql = "DELETE FROM Roles WHERE RoleID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, roleId);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new IllegalStateException("Role not found: " + roleId);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete role: " + roleId, e);
        }
    }

    // بتحول صف من الداتا بيز لكائن Role
    private Role mapRow(ResultSet rs) throws SQLException {
        return new Role(
                rs.getInt("RoleID"),
                rs.getString("RoleName"),
                rs.getString("Description")
        );
    }
}