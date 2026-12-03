
package com.campushub.database.dao;

import com.campushub.database.DatabaseConnection;
import com.campushub.database.model.Prerequisite;
import com.campushub.database.model.ResourcePrerequisite;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ResourcePrerequisiteDAO {

    public boolean addPrerequisiteToResource(int resourceId, int prerequisiteId)
            throws SQLException {

        String sql = """
                INSERT INTO resource_prerequisites (resource_id, prerequisite_id)
                VALUES (?, ?)
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, resourceId);
            statement.setInt(2, prerequisiteId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean removePrerequisiteFromResource(int resourceId, int prerequisiteId)
            throws SQLException {

        String sql = """
                DELETE FROM resource_prerequisites
                WHERE resource_id = ? AND prerequisite_id = ?
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, resourceId);
            statement.setInt(2, prerequisiteId);

            return statement.executeUpdate() > 0;
        }
    }

    //get ... by ...
    public List<ResourcePrerequisite> getResourcePrerequisites(int resourceId)
            throws SQLException {

        List<ResourcePrerequisite> prerequisites = new ArrayList<>();

        String sql = """
                SELECT * FROM resource_prerequisites
                WHERE resource_id = ?
                ORDER BY prerequisite_id
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, resourceId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    prerequisites.add(new ResourcePrerequisite(
                            result.getInt("resource_id"),
                            result.getInt("prerequisite_id")
                    ));
                }
            }
        }

        return prerequisites;
    }

    public List<Prerequisite> getPrerequisitesByResource(int resourceId)
            throws SQLException {

        List<Prerequisite> prerequisites = new ArrayList<>();

        String sql = """
                SELECT p.prerequisite_id, p.prerequisite_name, p.description
                FROM prerequisites p
                JOIN resource_prerequisites rp
                    ON p.prerequisite_id = rp.prerequisite_id
                WHERE rp.resource_id = ?
                ORDER BY p.prerequisite_name
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, resourceId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    prerequisites.add(new Prerequisite(
                            result.getInt("prerequisite_id"),
                            result.getString("prerequisite_name"),
                            result.getString("description")
                    ));
                }
            }
        }

        return prerequisites;
    }

    public List<Integer> getResourcesByPrerequisite(int prerequisiteId)
            throws SQLException {

        List<Integer> resourceIds = new ArrayList<>();

        String sql = """
                SELECT resource_id FROM resource_prerequisites
                WHERE prerequisite_id = ?
                ORDER BY resource_id
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, prerequisiteId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    resourceIds.add(result.getInt("resource_id"));
                }
            }
        }

        return resourceIds;
    }

}
