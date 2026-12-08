package dao;

import  model.Claim;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClaimDAO {

    private static final String SELECT_ALL =
            "SELECT ClaimID, FoundReportID, ClaimantUserID, ReviewedBy, " +
                    "ClaimDate, ClaimStatus, ReviewNotes FROM Claims ";

    public void insert(Connection con, Claim claim) {
        String sql = "INSERT INTO Claims " +
                "(FoundReportID, ClaimantUserID, ReviewedBy, ClaimDate, ClaimStatus, ReviewNotes) " +
                "VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, claim.getFoundReportID());
            ps.setInt(2, claim.getClaimantUserID());
            if (claim.getReviewedBy() == null) {
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(3, claim.getReviewedBy());
            }
            ps.setTimestamp(4, Timestamp.valueOf(claim.getClaimDate()));
            ps.setString(5, claim.getClaimStatus());
            ps.setString(6, claim.getReviewNotes());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    claim.setClaimID(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert Claim", e);
        }
    }

     //Updates the review data only (reviewer, status, notes).
    public void update(Connection con, Claim claim) {
        String sql = "UPDATE Claims SET ReviewedBy = ?, ClaimStatus = ?, ReviewNotes = ? " +
                "WHERE ClaimID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            if (claim.getReviewedBy() == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, claim.getReviewedBy());
            }
            ps.setString(2, claim.getClaimStatus());
            ps.setString(3, claim.getReviewNotes());
            ps.setInt(4, claim.getClaimID());
            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException("Claim not found: " + claim.getClaimID());
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update Claim: " + claim.getClaimID(), e);
        }
    }

    public void deleteById(Connection con, int id) {
        String sql = "DELETE FROM Claims WHERE ClaimID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException("Claim not found: " + id);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete Claim: " + id, e);
        }
    }

    public Optional<Claim> findById(Connection con, int claimId) {
        String sql = SELECT_ALL + "WHERE ClaimID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, claimId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find Claim by id: " + claimId, e);
        }
    }

    public List<Claim> findAll(Connection con) {
        List<Claim> claims = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(SELECT_ALL + "ORDER BY ClaimID DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                claims.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch Claims", e);
        }
        return claims;
    }

    public List<Claim> findByFoundReportId(Connection con, int foundReportId) {
        String sql = SELECT_ALL + "WHERE FoundReportID = ? ORDER BY ClaimDate ASC";
        List<Claim> claims = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, foundReportId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    claims.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch Claims for FoundReport: " + foundReportId, e);
        }
        return claims;
    }

    public List<Claim> findByClaimantUserId(Connection con, int userId) {
        String sql = SELECT_ALL + "WHERE ClaimantUserID = ? ORDER BY ClaimDate DESC";
        List<Claim> claims = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    claims.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch Claims of user: " + userId, e);
        }
        return claims;
    }

    public List<Claim> findByStatus(Connection con, String status) {
        String sql = SELECT_ALL + "WHERE ClaimStatus = ? ORDER BY ClaimDate ASC";
        List<Claim> claims = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    claims.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch Claims with status: " + status, e);
        }
        return claims;
    }

    public boolean existsByFoundReportAndClaimant(Connection con, int foundReportId, int userId) {
        String sql = "SELECT 1 FROM Claims WHERE FoundReportID = ? AND ClaimantUserID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, foundReportId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check existing Claim", e);
        }
    }

    private Claim mapRow(ResultSet rs) throws SQLException {
        int reviewedByValue = rs.getInt("ReviewedBy");
        Integer reviewedBy = rs.wasNull() ? null : reviewedByValue;
        return new Claim(
                rs.getInt("ClaimID"),
                rs.getInt("FoundReportID"),
                rs.getInt("ClaimantUserID"),
                reviewedBy,
                rs.getTimestamp("ClaimDate").toLocalDateTime(),
                rs.getString("ClaimStatus"),
                rs.getString("ReviewNotes")
        );
    }
}