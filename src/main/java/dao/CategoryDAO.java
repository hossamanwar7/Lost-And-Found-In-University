 package dao;

import  model.Category;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategoryDAO {

    private static final String SELECT_ALL_COLUMNS =
            "SELECT CategoryID, CategoryName, Description FROM Categories";

    // 1) إضافة تصنيف جديد
    public void insert(Connection con, Category category) {
        String sql = "INSERT INTO Categories (CategoryName, Description) VALUES (?, ?)";
        try (PreparedStatement ps =
                con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, category.getCategoryName());
            ps.setString(2, category.getDescription());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    category.setCategoryID(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert category: " + category.getCategoryName(), e);
        }
    }

    // 2) هات تصنيف برقمه
    public Optional<Category> findById(Connection con, int categoryId) {
        String sql = SELECT_ALL_COLUMNS + " WHERE CategoryID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find category with ID: " + categoryId, e);
        }
    }

    // 3) هات تصنيف باسمه
    public Optional<Category> findByName(Connection con, String categoryName) {
        String sql = SELECT_ALL_COLUMNS + " WHERE CategoryName = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, categoryName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find category by name: " + categoryName, e);
        }
    }

    // 4) هات كل التصنيفات
    public List<Category> findAll(Connection con) {
        String sql = SELECT_ALL_COLUMNS + " ORDER BY CategoryID ASC";
        List<Category> categories = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                categories.add(mapRow(rs));
            }
            return categories;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load categories", e);
        }
    }

    // 5) تعديل تصنيف
    public void update(Connection con, Category category) {
        String sql = "UPDATE Categories SET CategoryName = ?, Description = ? WHERE CategoryID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, category.getCategoryName());
            ps.setString(2, category.getDescription());
            ps.setInt(3, category.getCategoryID());
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new IllegalStateException("Category not found: " + category.getCategoryID());
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update category: " + category.getCategoryID(), e);
        }
    }

    // 6) مسح تصنيف
    public void deleteById(Connection con, int categoryId) {
        String sql = "DELETE FROM Categories WHERE CategoryID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new IllegalStateException("Category not found: " + categoryId);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete category: " + categoryId, e);
        }
    }

    // بتحول صف من الداتا بيز لكائن Category
    private Category mapRow(ResultSet rs) throws SQLException {
        return new Category(
                rs.getInt("CategoryID"),
                rs.getString("CategoryName"),
                rs.getString("Description")
        );
    }
}