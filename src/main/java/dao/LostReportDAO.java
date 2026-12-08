package dao;

import model.LostReport;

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

public class LostReportDAO {

    private static final String SELECT_ALL =
            "SELECT LostReportId, ItemId, UserId, LastSeenLocationId, " +
                    "AdditionalDetails, LostDate, CreatedAt FROM LostReports ";

    // Insert a new LostReport.
    // CreatedAt uses its database default.
    public void insert(Connection con, LostReport lostReport) {

        String sql = "INSERT INTO LostReports " +
                "(ItemId, UserId, LastSeenLocationId, AdditionalDetails, LostDate) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps =
                     con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, lostReport.getItemID());
            ps.setInt(2, lostReport.getUserID());
            ps.setInt(3, lostReport.getLastSeenLocationID());
            ps.setString(4, lostReport.getAdditionalDetails());

            if (lostReport.getLostDate() == null) {
                ps.setNull(5, Types.DATE);
            } else {
                ps.setDate(5, Date.valueOf(lostReport.getLostDate()));
            }

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    lostReport.setLostReportID(keys.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert LostReport", e);
        }
    }

    // Find by LostReportID.
    public Optional<LostReport> findById(Connection con, int id) {

        String sql = SELECT_ALL + "WHERE LostReportId = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapRow(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to find LostReport by id: " + id, e);
        }
    }

    // Find by ItemID.
    public Optional<LostReport> findByItemId(Connection con, int itemId) {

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
                    "Failed to find LostReport by item id: " + itemId, e);
        }
    }

    // Find reports created by a specific user.
    public List<LostReport> findByUserId(Connection con, int userId) {

        String sql = SELECT_ALL +
                "WHERE UserId = ? ORDER BY CreatedAt DESC, LostReportId DESC";

        List<LostReport> reports = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reports.add(mapRow(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to fetch LostReports for user: " + userId, e);
        }

        return reports;
    }

    // Find all LostReports.
    public List<LostReport> findAll(Connection con) {

        String sql = SELECT_ALL +
                "ORDER BY CreatedAt DESC, LostReportId DESC";

        List<LostReport> reports = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                reports.add(mapRow(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch LostReports", e);
        }

        return reports;
    }

    // Update report information.
    public void update(Connection con, LostReport lostReport) {

        String sql = "UPDATE LostReports SET " +
                "AdditionalDetails = ?, LostDate = ?, LastSeenLocationId = ? " +
                "WHERE LostReportId = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, lostReport.getAdditionalDetails());

            if (lostReport.getLostDate() == null) {
                ps.setNull(2, Types.DATE);
            } else {
                ps.setDate(2, Date.valueOf(lostReport.getLostDate()));
            }

            ps.setInt(3, lostReport.getLastSeenLocationID());
            ps.setInt(4, lostReport.getLostReportID());

            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException(
                        "LostReport not found: " +
                                lostReport.getLostReportID());
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to update LostReport: " +
                            lostReport.getLostReportID(), e);
        }
    }

    // Delete by LostReportID.
    public void delete(Connection con, int id) {

        String sql = "DELETE FROM LostReports WHERE LostReportId = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException(
                        "LostReport not found: " + id);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to delete LostReport: " + id, e);
        }
    }

    // Map database row to LostReport object.
    private LostReport mapRow(ResultSet rs) throws SQLException {

        Date lostDate = rs.getDate("LostDate");

        return new LostReport(
                rs.getInt("LostReportId"),
                rs.getInt("ItemId"),
                rs.getInt("UserId"),
                rs.getInt("LastSeenLocationId"),
                rs.getString("AdditionalDetails"),
                lostDate == null ? null : lostDate.toLocalDate(),
                rs.getTimestamp("CreatedAt").toLocalDateTime()
        );
    }
}