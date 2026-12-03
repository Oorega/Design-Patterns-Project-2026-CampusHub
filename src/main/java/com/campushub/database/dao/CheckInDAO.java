
package com.campushub.database.dao;

import com.campushub.database.DatabaseConnection;
import com.campushub.database.model.CheckIn;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CheckInDAO {

    public int createCheckInRecord(int reservationId) throws SQLException {

        String sql = """
                INSERT INTO check_ins
                (reservation_id, checked_in, attendance_status)
                VALUES (?, 0, 'PENDING')
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, reservationId);
            statement.executeUpdate();

            try (ResultSet result = statement.getGeneratedKeys()) {
                if (result.next()) {
                    return result.getInt(1);
                }
            }
        }

        return -1;
    }

    public boolean checkIn(int reservationId) throws SQLException {

        String sql = """
                UPDATE check_ins
                SET checked_in = 1,
                    check_in_time = ?,
                    attendance_status = 'CHECKED_IN'
                WHERE reservation_id = ?
                  AND attendance_status = 'PENDING'
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, LocalDateTime.now().toString());
            statement.setInt(2, reservationId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean markNoShow(int reservationId) throws SQLException {

        String sql = """
                UPDATE check_ins
                SET checked_in = 0,
                    attendance_status = 'NO_SHOW'
                WHERE reservation_id = ?
                  AND attendance_status = 'PENDING'
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reservationId);

            return statement.executeUpdate() > 0;
        }
    }

    //get methods
    public CheckIn getCheckInByReservation(int reservationId)
            throws SQLException {

        String sql = "SELECT * FROM check_ins WHERE reservation_id = ?";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reservationId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapCheckIn(result);
                }
            }
        }

        return null;
    }

    public CheckIn getCheckInById(int checkInId) throws SQLException {

        String sql = "SELECT * FROM check_ins WHERE check_in_id = ?";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, checkInId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapCheckIn(result);
                }
            }
        }

        return null;
    }

    public List<CheckIn> getAllCheckIns() throws SQLException {

        List<CheckIn> records = new ArrayList<>();

        String sql = "SELECT * FROM check_ins ORDER BY check_in_id";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                records.add(mapCheckIn(result));
            }
        }

        return records;
    }

    public List<CheckIn> getCheckInsByStatus(String status)
            throws SQLException {

        List<CheckIn> records = new ArrayList<>();

        String sql = """
                SELECT * FROM check_ins
                WHERE attendance_status = ?
                ORDER BY check_in_id
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    records.add(mapCheckIn(result));
                }
            }
        }

        return records;
    }


    private CheckIn mapCheckIn(ResultSet result) throws SQLException {

        String time = result.getString("check_in_time");

        return new CheckIn(
                result.getInt("check_in_id"),
                result.getInt("reservation_id"),
                result.getInt("checked_in") == 1,
                time != null ? LocalDateTime.parse(time) : null,
                result.getString("attendance_status")
        );
    }
}
