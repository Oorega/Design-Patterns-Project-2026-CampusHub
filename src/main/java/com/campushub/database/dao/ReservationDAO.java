
package com.campushub.database.dao;

import com.campushub.database.DatabaseConnection;
import com.campushub.database.model.Reservation;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {

    public int addReservation(int userId, LocalDateTime startTime,
                              LocalDateTime endTime, String purpose,
                              String status) throws SQLException {

        String sql = """
                INSERT INTO reservations
                (user_id, start_time, end_time, purpose, status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, userId);
            statement.setString(2, startTime.toString());
            statement.setString(3, endTime.toString());
            statement.setString(4, purpose);
            statement.setString(5, status);

            statement.executeUpdate();

            try (ResultSet result = statement.getGeneratedKeys()) {
                if (result.next()) {
                    return result.getInt(1);
                }
            }
        }

        return -1;
    }

    //the get methods
    public Reservation getReservationById(int reservationId)
            throws SQLException {

        String sql = "SELECT * FROM reservations WHERE reservation_id = ?";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reservationId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapReservation(result);
                }
            }
        }

        return null;
    }

    public List<Reservation> getReservationsByUser(int userId)
            throws SQLException {

        List<Reservation> reservations = new ArrayList<>();

        String sql = """
                SELECT * FROM reservations
                WHERE user_id = ?
                ORDER BY start_time DESC
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    reservations.add(mapReservation(result));
                }
            }
        }

        return reservations;
    }

    public List<Reservation> getAllReservations() throws SQLException {

        List<Reservation> reservations = new ArrayList<>();

        String sql = """
                SELECT * FROM reservations
                ORDER BY start_time DESC
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                reservations.add(mapReservation(result));
            }
        }

        return reservations;
    }

    public List<Reservation> getReservationsByStatus(String status)
            throws SQLException {

        List<Reservation> reservations = new ArrayList<>();

        String sql = """
                SELECT * FROM reservations
                WHERE status = ?
                ORDER BY start_time
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    reservations.add(mapReservation(result));
                }
            }
        }

        return reservations;
    }

    public List<Reservation> getReservationsByResource(int resourceId)
            throws SQLException {

        List<Reservation> reservations = new ArrayList<>();

        String sql = """
                SELECT r.*
                FROM reservations r
                JOIN reservation_resources rr
                    ON r.reservation_id = rr.reservation_id
                WHERE rr.resource_id = ?
                ORDER BY r.start_time
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, resourceId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    reservations.add(mapReservation(result));
                }
            }
        }

        return reservations;
    }


    //the update methods
    public boolean updateReservation(int reservationId,
                                     LocalDateTime startTime,
                                     LocalDateTime endTime,
                                     String purpose) throws SQLException {

        String sql = """
                UPDATE reservations
                SET start_time = ?, end_time = ?, purpose = ?
                WHERE reservation_id = ?
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, startTime.toString());
            statement.setString(2, endTime.toString());
            statement.setString(3, purpose);
            statement.setInt(4, reservationId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateReservationStatus(int reservationId, String status)
            throws SQLException {

        String sql = """
                UPDATE reservations
                SET status = ?
                WHERE reservation_id = ?
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setInt(2, reservationId);

            return statement.executeUpdate() > 0;
        }
    }


    public boolean cancelReservation(int reservationId)
            throws SQLException {

        return updateReservationStatus(reservationId, "CANCELLED");
    }

    public boolean deleteReservation(int reservationId)
            throws SQLException {

        String sql = "DELETE FROM reservations WHERE reservation_id = ?";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reservationId);

            return statement.executeUpdate() > 0;
        }
    }


    //checks for overlap with other reservations of the same resource
    //cancelled and rejected reservations are ignored.
    public boolean hasOverlappingReservation(int resourceId,
                                             LocalDateTime startTime,
                                             LocalDateTime endTime)
            throws SQLException {

        String sql = """
                SELECT COUNT(*)
                FROM reservations r
                JOIN reservation_resources rr
                    ON r.reservation_id = rr.reservation_id
                WHERE rr.resource_id = ?
                  AND r.status NOT IN ('CANCELLED', 'REJECTED')
                  AND r.start_time < ?
                  AND r.end_time > ?
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, resourceId);
            statement.setString(2, endTime.toString());
            statement.setString(3, startTime.toString());

            try (ResultSet result = statement.executeQuery()) {
                return result.next() && result.getInt(1) > 0;
            }
        }
    }


    private Reservation mapReservation(ResultSet result) throws SQLException {

        return new Reservation(
                result.getInt("reservation_id"),
                result.getInt("user_id"),
                LocalDateTime.parse(result.getString("start_time")),
                LocalDateTime.parse(result.getString("end_time")),
                result.getString("purpose"),
                result.getString("status")
        );
    }
}
