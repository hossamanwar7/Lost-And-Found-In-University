 package dao;

import  model.Location;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LocationDAO {

    private static final String SELECT_ALL_COLUMNS =
            "SELECT LocationID, LocationName, Details, Building FROM Locations";

    // 1) إضافة مكان جديد
    public void insert(Connection con, Location location) {
        String sql = "INSERT INTO Locations (LocationName, Details, Building) VALUES (?, ?, ?)";
        try (PreparedStatement ps =
                con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, location.getLocationName());
            ps.setString(2, location.getDetails());
            ps.setString(3, location.getBuilding());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    location.setLocationID(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert location: " + location.getLocationName(), e);
        }
    }

    // 2) هات مكان برقمه
    public Optional<Location> findById(Connection con, int locationId) {
        String sql = SELECT_ALL_COLUMNS + " WHERE LocationID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, locationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find location with ID: " + locationId, e);
        }
    }

    // 3) هات كل الأماكن
    public List<Location> findAll(Connection con) {
        String sql = SELECT_ALL_COLUMNS + " ORDER BY LocationName ASC";
        List<Location> locations = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                locations.add(mapRow(rs));
            }
            return locations;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load locations", e);
        }
    }

    // 4) هات الأماكن اللي في مبنى معين
    public List<Location> findByBuilding(Connection con, String building) {
        String sql = SELECT_ALL_COLUMNS + " WHERE Building = ? ORDER BY LocationName ASC";
        List<Location> locations = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, building);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    locations.add(mapRow(rs));
                }
            }
            return locations;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find locations in building: " + building, e);
        }
    }

    // 5) دوّر على أماكن باسم فيه الكلمة دي
    public List<Location> searchByName(Connection con, String keyword) {
        String sql = SELECT_ALL_COLUMNS + " WHERE LocationName LIKE ? ORDER BY LocationName ASC";
        List<Location> locations = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    locations.add(mapRow(rs));
                }
            }
            return locations;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to search locations: " + keyword, e);
        }
    }

    // 6) تعديل مكان
    public void update(Connection con, Location location) {
        String sql = "UPDATE Locations SET LocationName = ?, Details = ?, Building = ? WHERE LocationID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, location.getLocationName());
            ps.setString(2, location.getDetails());
            ps.setString(3, location.getBuilding());
            ps.setInt(4, location.getLocationID());
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new IllegalStateException("Location not found: " + location.getLocationID());
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update location: " + location.getLocationID(), e);
        }
    }

    // 7) مسح مكان
    public void deleteById(Connection con, int locationId) {
        String sql = "DELETE FROM Locations WHERE LocationID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, locationId);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new IllegalStateException("Location not found: " + locationId);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete location: " + locationId, e);
        }
    }

    // بتحول صف من الداتا بيز لكائن Location
    private Location mapRow(ResultSet rs) throws SQLException {
        return new Location(
                rs.getInt("LocationID"),
                rs.getString("LocationName"),
                rs.getString("Details"),
                rs.getString("Building")
        );
    }
}