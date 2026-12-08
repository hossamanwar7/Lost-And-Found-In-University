package dao;

import  model.ItemSearchResult;
import  model.SearchCriteria;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ItemSearchDAO {

    private static final String SELECT_COLUMNS =
            "SELECT i.ItemID, i.ItemName, i.Color, i.Brand, i.Description, i.CurrentStatus, " +
                    "c.CategoryID, c.CategoryName, lr.LostReportID, fr.FoundReportID, " +
                    "l.LocationID, l.LocationName, l.Building, " +
                    "COALESCE(lr.LostDate, fr.FoundDate) AS EventDate, " +
                    "COALESCE(lr.CreatedAt, fr.CreatedAt) AS ReportedAt ";

    private static final String FROM_CLAUSE =
            "FROM Items i " +
                    "JOIN Categories c ON c.CategoryID = i.CategoryID " +
                    "LEFT JOIN LostReports lr ON lr.ItemID = i.ItemID " +
                    "LEFT JOIN FoundReports fr ON fr.ItemID = i.ItemID " +
                    "LEFT JOIN Locations l ON l.LocationID = COALESCE(lr.LastSeenLocationID, fr.FoundLocationID) ";

    private static class Filter {
        final StringBuilder where = new StringBuilder("WHERE 1=1 ");
        final List<Object> params = new ArrayList<>();
    }

    public List<ItemSearchResult> search(Connection con, SearchCriteria c) {
        Filter f = buildFilter(c);
        String sql = SELECT_COLUMNS + FROM_CLAUSE + f.where +
                "ORDER BY COALESCE(lr.CreatedAt, fr.CreatedAt) DESC, i.ItemID DESC " +
                "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        List<ItemSearchResult> results = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, f.params);
            int next = f.params.size();
            ps.setInt(next + 1, (c.page - 1) * c.pageSize);
            ps.setInt(next + 2, c.pageSize);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to search items", e);
        }
        return results;
    }

    public long count(Connection con, SearchCriteria c) {
        Filter f = buildFilter(c);
        String sql = "SELECT COUNT(*) " + FROM_CLAUSE + f.where;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, f.params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to count search results", e);
        }
    }

    // Builds the WHERE part dynamically. Values always go through "?" (never concatenated).
    private Filter buildFilter(SearchCriteria c) {
        Filter f = new Filter();

        if (c.keyword != null && !c.keyword.isBlank()) {
            String like = "LIKE ? ESCAPE '\\' ";
            f.where.append("AND (i.ItemName ").append(like)
                    .append("OR i.Brand ").append(like)
                    .append("OR i.Color ").append(like)
                    .append("OR i.Description ").append(like)
                    .append("OR c.CategoryName ").append(like).append(") ");
            String pattern = "%" + escapeLike(c.keyword.trim()) + "%";
            for (int i = 0; i < 5; i++) {
                f.params.add(pattern);
            }
        }
        if (c.categoryId != null) {
            f.where.append("AND i.CategoryID = ? ");
            f.params.add(c.categoryId);
        }
        if (c.locationId != null) {
            f.where.append("AND COALESCE(lr.LastSeenLocationID, fr.FoundLocationID) = ? ");
            f.params.add(c.locationId);
        }
        if (c.status != null && !c.status.isBlank()) {
            f.where.append("AND i.CurrentStatus = ? ");
            f.params.add(c.status);
        } else if (!c.includeClosed) {
            f.where.append("AND i.CurrentStatus IN ('Lost','Found') ");
        }
        if (c.color != null && !c.color.isBlank()) {
            f.where.append("AND i.Color = ? ");
            f.params.add(c.color.trim());
        }
        if (SearchCriteria.LOST.equals(c.reportType)) {
            f.where.append("AND lr.LostReportID IS NOT NULL ");
        } else if (SearchCriteria.FOUND.equals(c.reportType)) {
            f.where.append("AND fr.FoundReportID IS NOT NULL ");
        }
        if (c.dateFrom != null) {
            f.where.append("AND COALESCE(lr.LostDate, fr.FoundDate) >= ? ");
            f.params.add(c.dateFrom);
        }
        if (c.dateTo != null) {
            f.where.append("AND COALESCE(lr.LostDate, fr.FoundDate) <= ? ");
            f.params.add(c.dateTo);
        }
        return f;
    }

    private void bind(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object p = params.get(i);
            int index = i + 1;
            if (p instanceof Integer) {
                ps.setInt(index, (Integer) p);
            } else if (p instanceof LocalDate) {
                ps.setDate(index, Date.valueOf((LocalDate) p));
            } else {
                ps.setString(index, (String) p);
            }
        }
    }

    /** So a keyword like "50%" or "a_b" is searched literally. */
    private static String escapeLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_").replace("[", "\\[");
    }

    private Integer nullableInt(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    private ItemSearchResult mapRow(ResultSet rs) throws SQLException {
        ItemSearchResult r = new ItemSearchResult();
        r.itemId = rs.getInt("ItemID");
        r.itemName = rs.getString("ItemName");
        r.color = rs.getString("Color");
        r.brand = rs.getString("Brand");
        r.description = rs.getString("Description");
        r.status = rs.getString("CurrentStatus");
        r.categoryId = rs.getInt("CategoryID");
        r.categoryName = rs.getString("CategoryName");
        r.lostReportId = nullableInt(rs, "LostReportID");
        r.foundReportId = nullableInt(rs, "FoundReportID");
        r.reportType = r.lostReportId != null ? SearchCriteria.LOST
                : (r.foundReportId != null ? SearchCriteria.FOUND : null);
        r.locationId = nullableInt(rs, "LocationID");
        r.locationName = rs.getString("LocationName");
        r.building = rs.getString("Building");
        Date eventDate = rs.getDate("EventDate");
        r.eventDate = eventDate == null ? null : eventDate.toLocalDate();
        Timestamp reportedAt = rs.getTimestamp("ReportedAt");
        r.reportedAt = reportedAt == null ? null : reportedAt.toLocalDateTime();
        return r;
    }
}