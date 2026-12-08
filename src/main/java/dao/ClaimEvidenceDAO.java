
        package dao;

import  model.ClaimEvidence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClaimEvidenceDAO {

    private static final String SELECT_ALL =
            "SELECT EvidenceID, ClaimID, AttachmentID, SubmittedAt, "
                    + "EvidenceDescription FROM ClaimEvidence ";

    // 1: Insert new claim evidence
    // SubmittedAt is generated automatically by SQL Server
    public void insert(Connection con, ClaimEvidence evidence) {

        String sql = "INSERT INTO ClaimEvidence "
                + "(ClaimID, AttachmentID, EvidenceDescription) "
                + "VALUES (?, ?, ?)";

        try (PreparedStatement ps =
                     con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, evidence.getClaimID());
            ps.setInt(2, evidence.getAttachmentID());
            ps.setString(3, evidence.getEvidenceDescription());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    evidence.setEvidenceID(keys.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert ClaimEvidence", e);
        }
    }

    // 2) Update existing claim evidence
    public void update(Connection con, ClaimEvidence evidence) {

        String sql = "UPDATE ClaimEvidence SET "
                + "ClaimID = ?, AttachmentID = ?, "
                + "SubmittedAt = ?, EvidenceDescription = ? "
                + "WHERE EvidenceID = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, evidence.getClaimID());
            ps.setInt(2, evidence.getAttachmentID());
            ps.setTimestamp(3, Timestamp.valueOf(evidence.getSubmittedAt()));
            ps.setString(4, evidence.getEvidenceDescription());
            ps.setInt(5, evidence.getEvidenceID());

            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException(
                        "ClaimEvidence not found: " + evidence.getEvidenceID()
                );
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to update ClaimEvidence: " + evidence.getEvidenceID(), e
            );
        }
    }

    // 3) Delete evidence by ID
    public void deleteById(Connection con, int id) {

        String sql = "DELETE FROM ClaimEvidence WHERE EvidenceID = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException(
                        "ClaimEvidence not found: " + id
                );
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to delete ClaimEvidence: " + id, e
            );
        }
    }

    // 4) Find evidence by ID
    public Optional<ClaimEvidence> findById(Connection con, int id) {

        String sql = SELECT_ALL + "WHERE EvidenceID = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapRow(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to find ClaimEvidence by ID: " + id, e
            );
        }
    }

    // 5) Find all claim evidence records
    // Ordered from newest to oldest
    public List<ClaimEvidence> findAll(Connection con) {

        String sql = SELECT_ALL
                + "ORDER BY SubmittedAt DESC, EvidenceID DESC";

        List<ClaimEvidence> evidenceList = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                evidenceList.add(mapRow(rs));
            }

            return evidenceList;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to fetch all ClaimEvidence", e
            );
        }
    }

    // 6) Find all evidence belonging to a specific claim
    // Ordered from oldest to newest
    public List<ClaimEvidence> findByClaimId(Connection con, int claimId) {

        String sql = SELECT_ALL
                + "WHERE ClaimID = ? "
                + "ORDER BY SubmittedAt ASC, EvidenceID ASC";

        List<ClaimEvidence> list = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, claimId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }

            return list;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to fetch evidence of claim: " + claimId, e
            );
        }
    }

    // 7) Map ResultSet row to ClaimEvidence object
    private ClaimEvidence mapRow(ResultSet rs) throws SQLException {

        return new ClaimEvidence(
                rs.getInt("EvidenceID"),
                rs.getInt("ClaimID"),
                rs.getInt("AttachmentID"),
                rs.getTimestamp("SubmittedAt").toLocalDateTime(),
                rs.getString("EvidenceDescription")
        );
    }
}