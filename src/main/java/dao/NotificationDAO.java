package dao;

import  model.Notification;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class NotificationDAO {

    private static final String SELECT_ALL =
            "SELECT NotificationID, UserID, ItemID, Title, Message, CreatedAt, IsRead " +
                    "FROM Notifications ";

    public void insert(Connection con, Notification notification) {
        String sql = "INSERT INTO Notifications " +
                "(UserID, ItemID, Title, Message, CreatedAt, IsRead) " +
                "VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, notification.getUserID());
            ps.setInt(2, notification.getItemID());
            ps.setString(3, notification.getTitle());
            ps.setString(4, notification.getMessage());
            ps.setTimestamp(5, Timestamp.valueOf(notification.getCreatedAt()));
            ps.setBoolean(6, notification.isRead());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    notification.setNotificationID(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert Notification", e);
        }
    }

    public Optional<Notification> findById(Connection con, int id) {
        String sql = SELECT_ALL + "WHERE NotificationID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find Notification by id: " + id, e);
        }
    }

    public List<Notification> findAll(Connection con) {
        List<Notification> notifications = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                notifications.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch Notifications", e);
        }
        return notifications;
    }

    public List<Notification> findByUserId(Connection con, int userId) {
        String sql = SELECT_ALL + "WHERE UserID = ? ORDER BY CreatedAt DESC";
        List<Notification> notifications = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    notifications.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch Notifications for user: " + userId, e);
        }
        return notifications;
    }

    public List<Notification> findUnreadByUserId(Connection con, int userId) {
        String sql = SELECT_ALL + "WHERE UserID = ? AND IsRead = 0 ORDER BY CreatedAt DESC";
        List<Notification> notifications = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    notifications.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch unread Notifications for user: " + userId, e);
        }
        return notifications;
    }
    public int countUnreadByUserId(Connection con, int userId) {
        String sql = "SELECT COUNT(*) FROM Notifications WHERE UserID = ? AND IsRead = 0";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to count unread Notifications for user: " + userId, e);
        }
    }

    // Returns how many notifications were marked.
    public int markAllAsRead(Connection con, int userId) {
        String sql = "UPDATE Notifications SET IsRead = 1 WHERE UserID = ? AND IsRead = 0";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to mark all Notifications as read for user: " + userId, e);
        }
    }

    public void update(Connection con, Notification notification) {
        String sql = "UPDATE Notifications SET Title = ?, Message = ?, IsRead = ? " +
                "WHERE NotificationID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, notification.getTitle());
            ps.setString(2, notification.getMessage());
            ps.setBoolean(3, notification.isRead());
            ps.setInt(4, notification.getNotificationID());
            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException(
                        "Notification not found: " + notification.getNotificationID());
            }
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to update Notification: " + notification.getNotificationID(), e);
        }
    }

    public void markAsRead(Connection con, int id) {
        String sql = "UPDATE Notifications SET IsRead = 1 WHERE NotificationID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException("Notification not found: " + id);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to mark Notification as read: " + id, e);
        }
    }

    public void deleteById(Connection con, int id) {
        String sql = "DELETE FROM Notifications WHERE NotificationID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException("Notification not found: " + id);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete Notification: " + id, e);
        }
    }

    private Notification mapRow(ResultSet rs) throws SQLException {
        return new Notification(
                rs.getInt("NotificationID"),
                rs.getInt("UserID"),
                rs.getInt("ItemID"),
                rs.getString("Title"),
                rs.getString("Message"),
                rs.getTimestamp("CreatedAt").toLocalDateTime(),
                rs.getBoolean("IsRead")
        );
    }
}