
package com.campushub.database.dao;

import com.campushub.database.DatabaseConnection;
import com.campushub.database.model.UserPrerequisite;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class UserPrerequisiteDAO {

    private UserPrerequisite mapUserPrerequisite(ResultSet result)
            throws SQLException {

        String completionDate = result.getString("completion_date");
        String expiryDate = result.getString("expiry_date");

        return new UserPrerequisite(
                result.getInt("user_id"),
                result.getInt("prerequisite_id"),
                completionDate != null
                        ? LocalDate.parse(completionDate) : null,
                expiryDate != null
                        ? LocalDate.parse(expiryDate) : null,
                result.getString("status")
        );
    }

    public boolean assignPrerequisite(int userId, int prerequisiteId,
                                      LocalDate completionDate,
                                      LocalDate expiryDate, String status)
            throws SQLException {

        String sql = """
                INSERT INTO user_prerequisites
                (user_id, prerequisite_id, completion_date, expiry_date, status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setInt(2, prerequisiteId);
            statement.setString(3,
                    completionDate != null ? completionDate.toString() : null);
            statement.setString(4,
                    expiryDate != null ? expiryDate.toString() : null);
            statement.setString(5, status);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateUserPrerequisite(int userId, int prerequisiteId,
                                          LocalDate completionDate,
                                          LocalDate expiryDate, String status)
            throws SQLException {

        String sql = """
                UPDATE user_prerequisites
                SET completion_date = ?, expiry_date = ?, status = ?
                WHERE user_id = ? AND prerequisite_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1,
                    completionDate != null ? completionDate.toString() : null);
            statement.setString(2,
                    expiryDate != null ? expiryDate.toString() : null);
            statement.setString(3, status);
            statement.setInt(4, userId);
            statement.setInt(5, prerequisiteId);

            return statement.executeUpdate() > 0;
        }
    }


    //get ... by...
    public List<UserPrerequisite> getPrerequisitesByUser(int userId)
            throws SQLException {

        List<UserPrerequisite> prerequisites = new ArrayList<>();

        String sql = """
                SELECT * FROM user_prerequisites
                WHERE user_id = ?
                ORDER BY prerequisite_id
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    prerequisites.add(mapUserPrerequisite(result));
                }
            }
        }

        return prerequisites;
    }

    public List<UserPrerequisite> getUsersByPrerequisite(int prerequisiteId)
            throws SQLException {

        List<UserPrerequisite> users = new ArrayList<>();

        String sql = """
                SELECT * FROM user_prerequisites
                WHERE prerequisite_id = ?
                ORDER BY user_id
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, prerequisiteId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    users.add(mapUserPrerequisite(result));
                }
            }
        }

        return users;
    }


    public boolean hasValidPrerequisite(int userId, int prerequisiteId)
            throws SQLException {

        String sql = """
                SELECT COUNT(*) FROM user_prerequisites
                WHERE user_id = ?
                  AND prerequisite_id = ?
                  AND status = 'COMPLETED'
                  AND (expiry_date IS NULL OR expiry_date >= ?)
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setInt(2, prerequisiteId);
            statement.setString(3, LocalDate.now().toString());

            try (ResultSet result = statement.executeQuery()) {
                return result.next() && result.getInt(1) > 0;
            }
        }
    }

    public boolean removePrerequisite(int userId, int prerequisiteId)
            throws SQLException {

        String sql = """
                DELETE FROM user_prerequisites
                WHERE user_id = ? AND prerequisite_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setInt(2, prerequisiteId);

            return statement.executeUpdate() > 0;
        }
    }


}
