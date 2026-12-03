
package com.campushub.database.dao;

import com.campushub.database.DatabaseConnection;
import com.campushub.database.model.Resource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ResourceDAO {

    private Resource mapResource(ResultSet result) throws SQLException {

        int buildingValue = result.getInt("building_id");
        Integer buildingId = result.wasNull() ? null : buildingValue;

        return new Resource(
                result.getInt("resource_id"),
                result.getString("name"),
                result.getString("resource_type"),
                buildingId
        );
    }

    public int addResource(String name, String resourceType,
                           Integer buildingId) throws SQLException {

        String sql = """
                INSERT INTO resources (name, resource_type, building_id)
                VALUES (?, ?, ?)
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, name);
            statement.setString(2, resourceType);

            if (buildingId != null) {
                statement.setInt(3, buildingId);
            } else {
                statement.setNull(3, Types.INTEGER);
            }

            statement.executeUpdate();

            try (ResultSet result = statement.getGeneratedKeys()) {
                if (result.next()) {
                    return result.getInt(1);
                }
            }
        }

        return -1;
    }


    //get resource by...
    public Resource getResourceById(int resourceId) throws SQLException {

        String sql = "SELECT * FROM resources WHERE resource_id = ?";

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, resourceId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapResource(result);
                }
            }
        }

        return null;
    }

    public List<Resource> getAllResources() throws SQLException {

        List<Resource> resources = new ArrayList<>();

        String sql = "SELECT * FROM resources ORDER BY resource_id";

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                resources.add(mapResource(result));
            }
        }

        return resources;
    }

    public List<Resource> getResourcesByType(String resourceType)
            throws SQLException {

        List<Resource> resources = new ArrayList<>();

        String sql = """
                SELECT * FROM resources
                WHERE resource_type = ?
                ORDER BY resource_id
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, resourceType);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    resources.add(mapResource(result));
                }
            }
        }

        return resources;
    }

    public List<Resource> getResourcesByBuilding(int buildingId)
            throws SQLException {

        List<Resource> resources = new ArrayList<>();

        String sql = """
                SELECT * FROM resources
                WHERE building_id = ?
                ORDER BY resource_id
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, buildingId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    resources.add(mapResource(result));
                }
            }
        }

        return resources;
    }


    public boolean updateResource(int resourceId, String name,
                                  String resourceType, Integer buildingId)
            throws SQLException {

        String sql = """
                UPDATE resources
                SET name = ?, resource_type = ?, building_id = ?
                WHERE resource_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);
            statement.setString(2, resourceType);

            if (buildingId != null) {
                statement.setInt(3, buildingId);
            } else {
                statement.setNull(3, Types.INTEGER);
            }

            statement.setInt(4, resourceId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteResource(int resourceId) throws SQLException {

        String sql = "DELETE FROM resources WHERE resource_id = ?";

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, resourceId);

            return statement.executeUpdate() > 0;
        }
    }

}
