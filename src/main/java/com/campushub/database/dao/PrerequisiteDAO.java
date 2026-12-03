
package com.campushub.database.dao;

import com.campushub.database.DatabaseConnection;
import com.campushub.database.model.Prerequisite;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PrerequisiteDAO {

    private Prerequisite mapPrerequisite(ResultSet result)
            throws SQLException {

        return new Prerequisite(
                result.getInt("prerequisite_id"),
                result.getString("prerequisite_name"),
                result.getString("description")
        );
    }

    public int addPrerequisite(String name, String description)
            throws SQLException {

        String sql = """
                INSERT INTO prerequisites (prerequisite_name, description)
                VALUES (?, ?)
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, name);
            statement.setString(2, description);

            statement.executeUpdate();

            try (ResultSet result = statement.getGeneratedKeys()) {
                if (result.next()) {
                    return result.getInt(1);
                }
            }
        }

        return -1;
    }

    public Prerequisite getPrerequisiteById(int prerequisiteId)
            throws SQLException {

        String sql = "SELECT * FROM prerequisites WHERE prerequisite_id = ?";

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, prerequisiteId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapPrerequisite(result);
                }
            }
        }

        return null;
    }


    //get prerequisites
    public Prerequisite getPrerequisiteByName(String name)
            throws SQLException {

        String sql = "SELECT * FROM prerequisites WHERE prerequisite_name = ?";

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapPrerequisite(result);
                }
            }
        }

        return null;
    }

    public List<Prerequisite> getAllPrerequisites() throws SQLException {

        List<Prerequisite> prerequisites = new ArrayList<>();

        String sql = """
                SELECT * FROM prerequisites
                ORDER BY prerequisite_id
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                prerequisites.add(mapPrerequisite(result));
            }
        }

        return prerequisites;
    }


    //update and delete
    public boolean updatePrerequisite(int prerequisiteId, String name,
                                      String description)
            throws SQLException {

        String sql = """
                UPDATE prerequisites
                SET prerequisite_name = ?, description = ?
                WHERE prerequisite_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);
            statement.setString(2, description);
            statement.setInt(3, prerequisiteId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean deletePrerequisite(int prerequisiteId)
            throws SQLException {

        String sql = """
                DELETE FROM prerequisites
                WHERE prerequisite_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, prerequisiteId);

            return statement.executeUpdate() > 0;
        }
    }


}
