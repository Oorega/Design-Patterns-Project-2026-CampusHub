
package com.campushub.database.dao;

import com.campushub.database.DatabaseConnection;
import com.campushub.database.model.ReservationResource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservationResourceDAO {

    public boolean addResourceToReservation(int reservationId, int resourceId)
            throws SQLException {

        String sql = """
                INSERT INTO reservation_resources (reservation_id, resource_id)
                VALUES (?, ?)
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reservationId);
            statement.setInt(2, resourceId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean removeResourceFromReservation(int reservationId, int resourceId)
            throws SQLException {

        String sql = """
                DELETE FROM reservation_resources
                WHERE reservation_id = ? AND resource_id = ?
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reservationId);
            statement.setInt(2, resourceId);

            return statement.executeUpdate() > 0;
        }
    }

    //get methods
    public List<ReservationResource> getResourcesByReservation(int reservationId)
            throws SQLException {

        List<ReservationResource> resources = new ArrayList<>();

        String sql = """
                SELECT * FROM reservation_resources
                WHERE reservation_id = ?
                ORDER BY resource_id
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reservationId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    resources.add(new ReservationResource(
                            result.getInt("reservation_id"),
                            result.getInt("resource_id")
                    ));
                }
            }
        }

        return resources;
    }

    public List<Integer> getReservationIdsByResource(int resourceId)
            throws SQLException {

        List<Integer> reservationIds = new ArrayList<>();

        String sql = """
                SELECT reservation_id FROM reservation_resources
                WHERE resource_id = ?
                ORDER BY reservation_id
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, resourceId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    reservationIds.add(result.getInt("reservation_id"));
                }
            }
        }

        return reservationIds;
    }
}
