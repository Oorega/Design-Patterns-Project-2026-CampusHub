package com.campushub.database.dao;

import com.campushub.database.DatabaseConnection;
import com.campushub.database.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    private User mapUser(ResultSet result) throws SQLException {

        return new User(
                result.getInt("user_id"),
                result.getString("name"),
                result.getString("email"),
                result.getString("university_id"),
                result.getString("phone_number"),
                result.getString("password_hash"),
                result.getString("user_type"),
                result.getString("account_status")
        );
    }

    public int addUser(String name, String email, String universityId,
                       String phoneNumber, String passwordHash, String userType)
            throws SQLException {

        String sql = """
                INSERT INTO users
                (name, email, university_id, phone_number, password_hash, user_type)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, name);
            statement.setString(2, email);
            statement.setString(3, universityId);
            statement.setString(4, phoneNumber);
            statement.setString(5, passwordHash);
            statement.setString(6, userType);
            statement.executeUpdate();
            try (ResultSet result = statement.getGeneratedKeys()) {
                if (result.next()) {
                    return result.getInt(1);
                }
            }
        }

        return -1;
    }

    //get user by...
    public User getUserById(int userId) throws SQLException {

        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapUser(result);
                }
            }
        }

        return null;
    }

    public User getUserByEmail(String email) throws SQLException {

        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapUser(result);
                }
            }
        }

        return null;
    }

    public User getUserByUniversityId(String universityId) throws SQLException {

        String sql = "SELECT * FROM users WHERE university_id = ?";

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, universityId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapUser(result);
                }
            }
        }

        return null;
    }

    public List<User> getAllUsers() throws SQLException {

        List<User> users = new ArrayList<>();

        String sql = "SELECT * FROM users ORDER BY user_id";

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                users.add(mapUser(result));
            }
        }

        return users;
    }


    //update methods
    public boolean updateUser(int userId, String name, String email,
                              String universityId, String phoneNumber)
            throws SQLException {

        String sql = """
            UPDATE users
            SET name = ?, email = ?, university_id = ?, phone_number = ?
            WHERE user_id = ?
            """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);
            statement.setString(2, email);
            statement.setString(3, universityId);
            statement.setString(4, phoneNumber);
            statement.setInt(5, userId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updatePassword(int userId, String passwordHash)
            throws SQLException {

        String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, passwordHash);
            statement.setInt(2, userId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateAccountStatus(int userId, String status)
            throws SQLException {

        String sql = "UPDATE users SET account_status = ? WHERE user_id = ?";

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setInt(2, userId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateUserType(int userId, String userType)
            throws SQLException {

        String sql = "UPDATE users SET user_type = ? WHERE user_id = ?";

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, userType);
            statement.setInt(2, userId);

            return statement.executeUpdate() > 0;
        }
    }

    //delete method
    public boolean deleteUser(int userId) throws SQLException {

        String sql = "DELETE FROM users WHERE user_id = ?";

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            return statement.executeUpdate() > 0;
        }
    }
}
