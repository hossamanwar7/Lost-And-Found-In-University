package dao;

import  model.ItemImage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ItemImageDAO {

    private static final String SELECT_ALL =
            "SELECT ItemID, AttachmentID FROM ItemImages";

    // 1. Link an attachment to an item
    public void insert(Connection con, ItemImage itemImage) {

        String sql = "INSERT INTO ItemImages (ItemID, AttachmentID) " +
                "VALUES (?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, itemImage.getItemID());
            ps.setInt(2, itemImage.getAttachmentID());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to link attachment " +
                            itemImage.getAttachmentID() +
                            " to item " + itemImage.getItemID(), e
            );
        }
    }

    // 2. Find all images linked to a specific item
    public List<ItemImage> findByItemId(Connection con, int itemId) {

        String sql = SELECT_ALL +
                " WHERE ItemID = ? ORDER BY AttachmentID ASC";

        List<ItemImage> images = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, itemId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    images.add(mapRow(rs));
                }
            }

            return images;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to load images of item: " + itemId, e
            );
        }
    }

    // 3. Find all items linked to a specific attachment
    public List<ItemImage> findByAttachmentId(
            Connection con, int attachmentId) {

        String sql = SELECT_ALL +
                " WHERE AttachmentID = ? ORDER BY ItemID ASC";

        List<ItemImage> images = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, attachmentId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    images.add(mapRow(rs));
                }
            }

            return images;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to load items linked to attachment: " +
                            attachmentId, e
            );
        }
    }

    // 4. Find all item-image relationships
    public List<ItemImage> findAll(Connection con) {

        String sql = SELECT_ALL +
                " ORDER BY ItemID ASC, AttachmentID ASC";

        List<ItemImage> images = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                images.add(mapRow(rs));
            }

            return images;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to load all item-image relationships", e
            );
        }
    }

    // 5. Check whether an attachment is linked to an item
    public boolean exists(
            Connection con, int itemId, int attachmentId) {

        String sql = "SELECT 1 FROM ItemImages " +
                "WHERE ItemID = ? AND AttachmentID = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, itemId);
            ps.setInt(2, attachmentId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to check item-image relationship", e
            );
        }
    }

    // 6. Delete a specific item-image relationship
    public void deleteByItemAndAttachmentId(
            Connection con, int itemId, int attachmentId) {

        String sql = "DELETE FROM ItemImages " +
                "WHERE ItemID = ? AND AttachmentID = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, itemId);
            ps.setInt(2, attachmentId);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new IllegalArgumentException(
                        "Item-image relationship not found. ItemID: " +
                                itemId + ", AttachmentID: " + attachmentId
                );
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to delete item-image relationship", e
            );
        }
    }

    // 7. Delete all image relationships of a specific item
    public void deleteByItemId(Connection con, int itemId) {

        String sql = "DELETE FROM ItemImages WHERE ItemID = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, itemId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to delete images of item: " + itemId, e
            );
        }
    }

    // 8. Convert ResultSet row to ItemImage object
    private ItemImage mapRow(ResultSet rs) throws SQLException {

        return new ItemImage(
                rs.getInt("ItemID"),
                rs.getInt("AttachmentID")
        );
    }
}