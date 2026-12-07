package com.campushub.database.dao;

import com.campushub.database.DatabaseConnection;
import com.campushub.database.model.WaitlistEntry;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class WaitlistDAO {

    public int joinWaitlist(int userId, int resourceId,
                            LocalDateTime startTime,
                            LocalDateTime endTime) throws SQLException {

        String sql = """
                INSERT INTO waitlists
                (user_id, resource_id, start_time, end_time, joined_at, status)
                VALUES (?, ?, ?, ?, ?, 'WAITING')
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, userId);
            statement.setInt(2, resourceId);
            statement.setString(3, startTime.toString());
            statement.setString(4, endTime.toString());
            statement.setString(5, LocalDateTime.now().toString());

            statement.executeUpdate();

            try (ResultSet result = statement.getGeneratedKeys()) {
                if (result.next()) {
                    return result.getInt(1);
                }
            }
        }

        return -1;
    }

    public WaitlistEntry getWaitlistEntryById(int waitlistId)
            throws SQLException {

        String sql = "SELECT * FROM waitlists WHERE waitlist_id = ?";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, waitlistId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapWaitlistEntry(result);
                }
            }
        }

        return null;
    }

    public List<WaitlistEntry> getWaitlistByResource(int resourceId)
            throws SQLException {

        List<WaitlistEntry> entries = new ArrayList<>();

        String sql = """
                SELECT * FROM waitlists
                WHERE resource_id = ?
                ORDER BY joined_at
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, resourceId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    entries.add(mapWaitlistEntry(result));
                }
            }
        }

        return entries;
    }

    public List<WaitlistEntry> getWaitlistByUser(int userId)
            throws SQLException {

        List<WaitlistEntry> entries = new ArrayList<>();

        String sql = """
                SELECT * FROM waitlists
                WHERE user_id = ?
                ORDER BY joined_at DESC
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    entries.add(mapWaitlistEntry(result));
                }
            }
        }

        return entries;
    }

    public List<WaitlistEntry> getWaitlistByResourceAndTime(
            int resourceId, LocalDateTime startTime, LocalDateTime endTime)
            throws SQLException {

        List<WaitlistEntry> entries = new ArrayList<>();

        String sql = """
                SELECT * FROM waitlists
                WHERE resource_id = ?
                  AND start_time = ?
                  AND end_time = ?
                  AND status = 'WAITING'
                ORDER BY joined_at
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, resourceId);
            statement.setString(2, startTime.toString());
            statement.setString(3, endTime.toString());

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    entries.add(mapWaitlistEntry(result));
                }
            }
        }

        return entries;
    }

    public WaitlistEntry getNextWaitingUser(int resourceId,
                                            LocalDateTime startTime,
                                            LocalDateTime endTime)
            throws SQLException {

        String sql = """
                SELECT * FROM waitlists
                WHERE resource_id = ?
                  AND start_time = ?
                  AND end_time = ?
                  AND status = 'WAITING'
                ORDER BY joined_at
                LIMIT 1
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, resourceId);
            statement.setString(2, startTime.toString());
            statement.setString(3, endTime.toString());

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapWaitlistEntry(result);
                }
            }
        }

        return null;
    }

    public List<WaitlistEntry> getWaitingOverlapping(int resourceId,
                                                     LocalDateTime startTime,
                                                     LocalDateTime endTime)
            throws SQLException {

        List<WaitlistEntry> entries = new ArrayList<>();

        String sql = """
                SELECT * FROM waitlists
                WHERE resource_id = ?
                  AND status = 'WAITING'
                  AND start_time < ?
                  AND end_time > ?
                ORDER BY waitlist_id
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, resourceId);
            statement.setString(2, endTime.toString());
            statement.setString(3, startTime.toString());

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    entries.add(mapWaitlistEntry(result));
                }
            }
        }

        return entries;
    }

    public boolean updateWaitlistStatus(int waitlistId, String status)
            throws SQLException {

        String sql = """
                UPDATE waitlists
                SET status = ?
                WHERE waitlist_id = ?
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setInt(2, waitlistId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean cancelWaitlistEntry(int waitlistId) throws SQLException {
        return updateWaitlistStatus(waitlistId, "CANCELLED");
    }

    private WaitlistEntry mapWaitlistEntry(ResultSet result)
            throws SQLException {

        return new WaitlistEntry(
                result.getInt("waitlist_id"),
                result.getInt("user_id"),
                result.getInt("resource_id"),
                LocalDateTime.parse(result.getString("start_time")),
                LocalDateTime.parse(result.getString("end_time")),
                LocalDateTime.parse(result.getString("joined_at")),
                result.getString("status")
        );
    }
}