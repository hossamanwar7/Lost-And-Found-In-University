
        package dao;

import  model.ItemStatusHistory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ItemStatusHistoryDAO {

    private static final String SELECT_ALL_COLUMNS =
            "SELECT HistoryID, ItemID, ChangedBy, Notes, OldStatus, NewStatus, ChangeDate "
                    + "FROM ItemStatusHistory";

    // 1) تسجيل تغيير حالة جديد
    // ChangeDate يتم تحديده تلقائياً بواسطة SQL Server
    public void insert(Connection con, ItemStatusHistory history) {

        String sql = "INSERT INTO ItemStatusHistory "
                + "(ItemID, ChangedBy, Notes, OldStatus, NewStatus) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps =
                     con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, history.getItemID());
            ps.setInt(2, history.getChangedBy());
            ps.setString(3, history.getNotes());
            ps.setString(4, history.getOldStatus());
            ps.setString(5, history.getNewStatus());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    history.setHistoryID(keys.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to insert status history for item: "
                            + history.getItemID(), e
            );
        }
    }

    // 2) جلب كل سجلات تغيير الحالات
    // من الأحدث إلى الأقدم
    public List<ItemStatusHistory> findAll(Connection con) {

        String sql = SELECT_ALL_COLUMNS
                + " ORDER BY ChangeDate DESC, HistoryID DESC";

        List<ItemStatusHistory> list = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }

            return list;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to load all item status history", e
            );
        }
    }

    // 3) جلب تاريخ التغييرات لغرض معين
    // من الأقدم إلى الأحدث
    public List<ItemStatusHistory> findByItemId(Connection con, int itemId) {

        String sql = SELECT_ALL_COLUMNS
                + " WHERE ItemID = ? ORDER BY ChangeDate ASC, HistoryID ASC";

        List<ItemStatusHistory> list = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, itemId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }

            return list;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to load history of item: " + itemId, e
            );
        }
    }

    // 4) جلب كل التغييرات التي قام بها مستخدم معين
    // من الأحدث إلى الأقدم
    public List<ItemStatusHistory> findByChangedBy(Connection con, int userId) {

        String sql = SELECT_ALL_COLUMNS
                + " WHERE ChangedBy = ? ORDER BY ChangeDate DESC, HistoryID DESC";

        List<ItemStatusHistory> list = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }

            return list;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to load changes made by user: " + userId, e
            );
        }
    }

    // 5) تحويل Row من Database إلى ItemStatusHistory Object
    private ItemStatusHistory mapRow(ResultSet rs) throws SQLException {

        return new ItemStatusHistory(
                rs.getInt("HistoryID"),
                rs.getInt("ItemID"),
                rs.getInt("ChangedBy"),
                rs.getString("Notes"),
                rs.getString("OldStatus"),
                rs.getString("NewStatus"),
                rs.getTimestamp("ChangeDate").toLocalDateTime()
        );
    }
}
