
package com.campushub.database.dao;

import com.campushub.database.DatabaseConnection;
import com.campushub.database.model.Building;

import java.sql.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class BuildingDAO {

    private Building mapBuilding(ResultSet result) throws SQLException {

        String openingTime = result.getString("opening_time");
        String closingTime = result.getString("closing_time");

        return new Building(
                result.getInt("building_id"),
                result.getString("name"),
                result.getString("location"),
                result.getString("ownership"),
                openingTime != null ? LocalTime.parse(openingTime) : null,
                closingTime != null ? LocalTime.parse(closingTime) : null
        );
    }

    public int addBuilding(String name, String location, String ownership,
                           LocalTime openingTime, LocalTime closingTime)
            throws SQLException {

        String sql = """
                INSERT INTO buildings
                (name, location, ownership, opening_time, closing_time)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, name);
            statement.setString(2, location);
            statement.setString(3, ownership);
            statement.setString(4, openingTime.toString());
            statement.setString(5, closingTime.toString());

            statement.executeUpdate();

            try (ResultSet result = statement.getGeneratedKeys()) {
                if (result.next()) {
                    return result.getInt(1);
                }
            }
        }

        return -1;
    }


    //get building by...
    public Building getBuildingById(int buildingId) throws SQLException {

        String sql = "SELECT * FROM buildings WHERE building_id = ?";

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, buildingId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapBuilding(result);
                }
            }
        }

        return null;
    }

    public Building getBuildingByName(String name) throws SQLException {

        String sql = "SELECT * FROM buildings WHERE name = ?";

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapBuilding(result);
                }
            }
        }

        return null;
    }

    public List<Building> getAllBuildings() throws SQLException {

        List<Building> buildings = new ArrayList<>();

        String sql = "SELECT * FROM buildings ORDER BY building_id";

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                buildings.add(mapBuilding(result));
            }
        }

        return buildings;
    }


    public boolean updateBuilding(int buildingId, String name,
                                  String location, String ownership,
                                  LocalTime openingTime, LocalTime closingTime)
            throws SQLException {

        String sql = """
                UPDATE buildings
                SET name = ?, location = ?, ownership = ?,
                    opening_time = ?, closing_time = ?
                WHERE building_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);
            statement.setString(2, location);
            statement.setString(3, ownership);
            statement.setString(4, openingTime.toString());
            statement.setString(5, closingTime.toString());
            statement.setInt(6, buildingId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteBuilding(int buildingId) throws SQLException {

        String sql = "DELETE FROM buildings WHERE building_id = ?";

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, buildingId);

            return statement.executeUpdate() > 0;
        }
    }

}
