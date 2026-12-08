package dao;

import  model.ItemSearchResult;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class MatchingDAO {

    private static final String LOST_MATCHES_SQL = """
        SELECT
            candidate.ItemID AS ItemID,
            candidate.ItemName AS ItemName,
            candidate.Color AS Color,
            candidate.Brand AS Brand,
            candidate.Description AS Description,
            candidate.CurrentStatus AS CurrentStatus,

            category.CategoryID AS CategoryID,
            category.CategoryName AS CategoryName,

            lost.LostReportID AS LostReportID,
            CAST(NULL AS INT) AS FoundReportID,

            lost.LastSeenLocationID AS LocationID,
            location.LocationName AS LocationName,
            location.Building AS Building,

            lost.LostDate AS EventDate,
            lost.CreatedAt AS ReportedAt,

            lost.UserID AS ReportUserID,

            (
                40
                + CASE
                    WHEN LOWER(LTRIM(RTRIM(candidate.ItemName))) =
                         LOWER(LTRIM(RTRIM(target.ItemName)))
                    THEN 20 ELSE 0
                  END
                + CASE
                    WHEN candidate.Brand IS NOT NULL
                     AND target.Brand IS NOT NULL
                     AND LOWER(LTRIM(RTRIM(candidate.Brand))) =
                         LOWER(LTRIM(RTRIM(target.Brand)))
                    THEN 15 ELSE 0
                  END
                + CASE
                    WHEN candidate.Color IS NOT NULL
                     AND target.Color IS NOT NULL
                     AND LOWER(LTRIM(RTRIM(candidate.Color))) =
                         LOWER(LTRIM(RTRIM(target.Color)))
                    THEN 15 ELSE 0
                  END
                + CASE
                    WHEN lost.LastSeenLocationID =
                         targetReport.FoundLocationID
                    THEN 10 ELSE 0
                  END
            ) AS MatchScore

        FROM Items target

        INNER JOIN FoundReports targetReport
            ON targetReport.ItemID = target.ItemID

        INNER JOIN Items candidate
            ON candidate.CategoryID = target.CategoryID

        INNER JOIN LostReports lost
            ON lost.ItemID = candidate.ItemID

        INNER JOIN Categories category
            ON category.CategoryID = candidate.CategoryID

        LEFT JOIN Locations location
            ON location.LocationID = lost.LastSeenLocationID

        WHERE target.ItemID = ?
          AND target.CurrentStatus = 'Found'
          AND candidate.CurrentStatus = 'Lost'
          AND candidate.ItemID <> target.ItemID
          AND lost.UserID <> targetReport.UserID

          AND (
                candidate.Color IS NULL
                OR target.Color IS NULL
                OR LTRIM(RTRIM(candidate.Color)) = ''
                OR LTRIM(RTRIM(target.Color)) = ''
                OR LOWER(LTRIM(RTRIM(candidate.Color))) =
                   LOWER(LTRIM(RTRIM(target.Color)))
          )

        ORDER BY MatchScore DESC, lost.CreatedAt DESC
        """;


    private static final String FOUND_MATCHES_SQL = """
        SELECT
            candidate.ItemID AS ItemID,
            candidate.ItemName AS ItemName,
            candidate.Color AS Color,
            candidate.Brand AS Brand,
            candidate.Description AS Description,
            candidate.CurrentStatus AS CurrentStatus,

            category.CategoryID AS CategoryID,
            category.CategoryName AS CategoryName,

            CAST(NULL AS INT) AS LostReportID,
            found.FoundReportID AS FoundReportID,

            found.FoundLocationID AS LocationID,
            location.LocationName AS LocationName,
            location.Building AS Building,

            found.FoundDate AS EventDate,
            found.CreatedAt AS ReportedAt,

            found.UserID AS ReportUserID,

            (
                40
                + CASE
                    WHEN LOWER(LTRIM(RTRIM(candidate.ItemName))) =
                         LOWER(LTRIM(RTRIM(target.ItemName)))
                    THEN 20 ELSE 0
                  END
                + CASE
                    WHEN candidate.Brand IS NOT NULL
                     AND target.Brand IS NOT NULL
                     AND LOWER(LTRIM(RTRIM(candidate.Brand))) =
                         LOWER(LTRIM(RTRIM(target.Brand)))
                    THEN 15 ELSE 0
                  END
                + CASE
                    WHEN candidate.Color IS NOT NULL
                     AND target.Color IS NOT NULL
                     AND LOWER(LTRIM(RTRIM(candidate.Color))) =
                         LOWER(LTRIM(RTRIM(target.Color)))
                    THEN 15 ELSE 0
                  END
                + CASE
                    WHEN found.FoundLocationID =
                         targetReport.LastSeenLocationID
                    THEN 10 ELSE 0
                  END
            ) AS MatchScore

        FROM Items target

        INNER JOIN LostReports targetReport
            ON targetReport.ItemID = target.ItemID

        INNER JOIN Items candidate
            ON candidate.CategoryID = target.CategoryID

        INNER JOIN FoundReports found
            ON found.ItemID = candidate.ItemID

        INNER JOIN Categories category
            ON category.CategoryID = candidate.CategoryID

        LEFT JOIN Locations location
            ON location.LocationID = found.FoundLocationID

        WHERE target.ItemID = ?
          AND target.CurrentStatus = 'Lost'
          AND candidate.CurrentStatus = 'Found'
          AND candidate.ItemID <> target.ItemID
          AND found.UserID <> targetReport.UserID

          AND (
                candidate.Color IS NULL
                OR target.Color IS NULL
                OR LTRIM(RTRIM(candidate.Color)) = ''
                OR LTRIM(RTRIM(target.Color)) = ''
                OR LOWER(LTRIM(RTRIM(candidate.Color))) =
                   LOWER(LTRIM(RTRIM(target.Color)))
          )

        ORDER BY MatchScore DESC, found.CreatedAt DESC
        """;


    public List<ItemSearchResult> findLostMatchesForFoundItem(
            Connection con,
            int foundItemId
    ) {
        return executeQuery(con, LOST_MATCHES_SQL, foundItemId);
    }


    public List<ItemSearchResult> findFoundMatchesForLostItem(
            Connection con,
            int lostItemId
    ) {
        return executeQuery(con, FOUND_MATCHES_SQL, lostItemId);
    }


    private List<ItemSearchResult> executeQuery(
            Connection con,
            String sql,
            int itemId
    ) {
        List<ItemSearchResult> results = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, itemId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }

            return results;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to retrieve matching items",
                    e
            );
        }
    }


    private ItemSearchResult mapRow(ResultSet rs)
            throws SQLException {

        ItemSearchResult result = new ItemSearchResult();

        result.itemId = rs.getInt("ItemID");
        result.itemName = rs.getString("ItemName");
        result.color = rs.getString("Color");
        result.brand = rs.getString("Brand");
        result.description = rs.getString("Description");
        result.status = rs.getString("CurrentStatus");

        result.categoryId = rs.getInt("CategoryID");
        result.categoryName = rs.getString("CategoryName");

        int lostId = rs.getInt("LostReportID");
        result.lostReportId =
                rs.wasNull() ? null : lostId;

        int foundId = rs.getInt("FoundReportID");
        result.foundReportId =
                rs.wasNull() ? null : foundId;

        int locationId = rs.getInt("LocationID");
        result.locationId =
                rs.wasNull() ? null : locationId;

        result.locationName = rs.getString("LocationName");
        result.building = rs.getString("Building");

        Date eventDate = rs.getDate("EventDate");
        result.eventDate =
                eventDate == null ? null : eventDate.toLocalDate();

        Timestamp reportedAt = rs.getTimestamp("ReportedAt");
        result.reportedAt =
                reportedAt == null
                        ? null
                        : reportedAt.toLocalDateTime();

        result.reportUserId = rs.getInt("ReportUserID");
        result.matchScore = rs.getInt("MatchScore");

        return result;
    }
}