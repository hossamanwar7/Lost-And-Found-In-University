package dao;

import  model.FoundReport;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FoundReportDAO {

    private static final String SELECT_ALL =
            "SELECT FoundReportId, ItemId, UserId, FoundLocationId, " +
                    "FoundDate, CreatedAt, HandedToAdmin FROM FoundReports ";

    // Insert a new FoundReport.
    // CreatedAt and HandedToAdmin use their database defaults.
    public void insert(Connection con, FoundReport foundReport) {

        String sql = "INSERT INTO FoundReports " +
                "(ItemId, UserId, FoundLocationId, FoundDate) " +
                "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps =
                     con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, foundReport.getItemID());
            ps.setInt(2, foundReport.getUserID());
            ps.setInt(3, foundReport.getFoundLocationID());

            if (foundReport.getFoundDate() == null) {
                ps.setNull(4, Types.DATE);
            } else {
                ps.setDate(4, Date.valueOf(foundReport.getFoundDate()));
            }

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    foundReport.setFoundReportID(keys.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert FoundReport", e);
        }
    }

    // Find by FoundReportID.
    public Optional<FoundReport> findById(Connection con, int id) {

        String sql = SELECT_ALL + "WHERE FoundReportId = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapRow(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to find FoundReport by id: " + id, e);
        }
    }

    // Find by ItemID.
    public Optional<FoundReport> findByItemId(Connection con, int itemId) {

        String sql = SELECT_ALL + "WHERE ItemId = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, itemId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapRow(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to find FoundReport by item id: " + itemId, e);
        }
    }

    // Find reports created by a specific user.
    public List<FoundReport> findByUserId(Connection con, int userId) {

        String sql = SELECT_ALL +
                "WHERE UserId = ? ORDER BY CreatedAt DESC, FoundReportId DESC";

        List<FoundReport> reports = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reports.add(mapRow(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to fetch FoundReports for user: " + userId, e);
        }

        return reports;
    }

    // Find all FoundReports.
    public List<FoundReport> findAll(Connection con) {

        String sql = SELECT_ALL +
                "ORDER BY CreatedAt DESC, FoundReportId DESC";

        List<FoundReport> reports = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                reports.add(mapRow(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch FoundReports", e);
        }

        return reports;
    }

    // Update report information only.
    // HandedToAdmin must be changed through updateHandedToAdmin().
    public void update(Connection con, FoundReport foundReport) {

        String sql = "UPDATE FoundReports SET " +
                "FoundLocationId = ?, FoundDate = ? " +
                "WHERE FoundReportId = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, foundReport.getFoundLocationID());

            if (foundReport.getFoundDate() == null) {
                ps.setNull(2, Types.DATE);
            } else {
                ps.setDate(2, Date.valueOf(foundReport.getFoundDate()));
            }

            ps.setInt(3, foundReport.getFoundReportID());

            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException(
                        "FoundReport not found: " +
                                foundReport.getFoundReportID());
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to update FoundReport: " +
                            foundReport.getFoundReportID(), e);
        }
    }

    // Change HandedToAdmin separately.
    public void updateHandedToAdmin(
            Connection con, int reportId, boolean handedToAdmin) {

        String sql = "UPDATE FoundReports " +
                "SET HandedToAdmin = ? WHERE FoundReportId = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBoolean(1, handedToAdmin);
            ps.setInt(2, reportId);

            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException(
                        "FoundReport not found: " + reportId);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to update HandedToAdmin for report: " + reportId, e);
        }
    }

    // Delete by FoundReportID.
    public void deleteById(Connection con, int id) {

        String sql = "DELETE FROM FoundReports WHERE FoundReportId = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException(
                        "FoundReport not found: " + id);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to delete FoundReport by id: " + id, e);
        }
    }

    // Map database row to FoundReport object.
    private FoundReport mapRow(ResultSet rs) throws SQLException {

        Date foundDate = rs.getDate("FoundDate");

        return new FoundReport(
                rs.getInt("FoundReportId"),
                rs.getInt("ItemId"),
                rs.getInt("UserId"),
                rs.getInt("FoundLocationId"),
                foundDate == null ? null : foundDate.toLocalDate(),
                rs.getTimestamp("CreatedAt").toLocalDateTime(),
                rs.getBoolean("HandedToAdmin")
        );
    }
}