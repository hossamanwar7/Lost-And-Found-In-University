 package dao;

import  model.Item;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ItemDAO {

    private static final String SELECT_ALL_COLUMNS =
            "SELECT ItemID, CategoryID, ItemName, Color, Brand, Description, CurrentStatus "
            + "FROM Items";

    // 1) إضافة غرض جديد
    public void insert(Connection con, Item item) {
        String sql = "INSERT INTO Items "
                + "(CategoryID, ItemName, Color, Brand, Description, CurrentStatus) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps =
                con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, item.getCategoryID());
            ps.setString(2, item.getItemName());
            ps.setString(3, item.getColor());
            ps.setString(4, item.getBrand());
            ps.setString(5, item.getDescription());
            ps.setString(6, item.getCurrentStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    item.setItemID(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert item: " + item.getItemName(), e);
        }
    }

    // 2) هات غرض برقمه
    public Optional<Item> findById(Connection con, int itemId) {
        String sql = SELECT_ALL_COLUMNS + " WHERE ItemID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find item with ID: " + itemId, e);
        }
    }

    // 3) تعديل بيانات الغرض (من غير الحالة)
    public void update(Connection con, Item item) {
        String sql = "UPDATE Items "
                + "SET CategoryID = ?, ItemName = ?, Color = ?, Brand = ?, Description = ? "
                + "WHERE ItemID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, item.getCategoryID());
            ps.setString(2, item.getItemName());
            ps.setString(3, item.getColor());
            ps.setString(4, item.getBrand());
            ps.setString(5, item.getDescription());
            ps.setInt(6, item.getItemID());
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new IllegalStateException("Item not found: " + item.getItemID());
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update item: " + item.getItemID(), e);
        }
    }

    // 4) تغيير حالة الغرض فقط
    public void updateStatus(Connection con, int itemId, String newStatus) {
        if (!Item.STATUSES.contains(newStatus)) {
            throw new IllegalArgumentException("Invalid status: " + newStatus
                    + ". Allowed: " + Item.STATUSES);
        }
        String sql = "UPDATE Items SET CurrentStatus = ? WHERE ItemID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, itemId);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new IllegalStateException("Item not found: " + itemId);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update status of item: " + itemId, e);
        }
    }

    // 5) هات الأغراض اللي حالتها كذا (مفقودات / موجودات ...)
    public List<Item> findByStatus(Connection con, String status) {
        String sql = SELECT_ALL_COLUMNS + " WHERE CurrentStatus = ? ORDER BY ItemID DESC";
        List<Item> items = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRow(rs));
                }
            }
            return items;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load items with status: " + status, e);
        }
    }

    // 6) هات الأغراض اللي من تصنيف معين
    public List<Item> findByCategory(Connection con, int categoryId) {
        String sql = SELECT_ALL_COLUMNS + " WHERE CategoryID = ? ORDER BY ItemID DESC";
        List<Item> items = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRow(rs));
                }
            }
            return items;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load items of category: " + categoryId, e);
        }
    }

    // 7) بحث بكلمة (في الاسم أو الماركة أو الوصف)
    public List<Item> searchByKeyword(Connection con, String keyword) {
        String sql = SELECT_ALL_COLUMNS
                + " WHERE ItemName LIKE ? OR Brand LIKE ? OR Description LIKE ?"
                + " ORDER BY ItemID DESC";
        String pattern = "%" + keyword + "%";
        List<Item> items = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRow(rs));
                }
            }
            return items;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to search items: " + keyword, e);
        }
    }

    // 8) هات كل الأغراض
    public List<Item> findAll(Connection con) {
        String sql = SELECT_ALL_COLUMNS + " ORDER BY ItemID DESC";
        List<Item> items = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                items.add(mapRow(rs));
            }
            return items;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load items", e);
        }
    }

    // بتحول صف من الداتا بيز لكائن Item
    private Item mapRow(ResultSet rs) throws SQLException {
        return new Item(
                rs.getInt("ItemID"),
                rs.getInt("CategoryID"),
                rs.getString("ItemName"),
                rs.getString("Color"),
                rs.getString("Brand"),
                rs.getString("Description"),
                rs.getString("CurrentStatus")
        );
    }
}