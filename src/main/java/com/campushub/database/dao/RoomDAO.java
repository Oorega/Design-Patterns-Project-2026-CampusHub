
package com.campushub.database.dao;

import com.campushub.database.DatabaseConnection;
import com.campushub.database.model.Room;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {

    private Room mapRoom(ResultSet result) throws SQLException {

        int floorValue = result.getInt("floor");
        Integer floor = result.wasNull() ? null : floorValue;

        return new Room(
                result.getInt("resource_id"),
                result.getString("room_type"),
                floor,
                result.getInt("capacity"),
                result.getString("description"),
                result.getInt("accessibility") == 1
        );
    }

    public int addRoom(String name, Integer buildingId, String roomType,
                       Integer floor, int capacity, String description,
                       boolean accessible) throws SQLException {

        String resourceSql = """
                INSERT INTO resources (name, resource_type, building_id)
                VALUES (?, 'ROOM', ?)
                """;

        String roomSql = """
                INSERT INTO rooms
                (resource_id, room_type, floor, capacity, description, accessibility)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection()) {

            connection.setAutoCommit(false);

            try {
                int resourceId;

                try (PreparedStatement resourceStatement =
                             connection.prepareStatement(
                                     resourceSql, Statement.RETURN_GENERATED_KEYS)) {

                    resourceStatement.setString(1, name);

                    if (buildingId != null) {
                        resourceStatement.setInt(2, buildingId);
                    } else {
                        resourceStatement.setNull(2, Types.INTEGER);
                    }

                    resourceStatement.executeUpdate();

                    try (ResultSet result = resourceStatement.getGeneratedKeys()) {
                        if (!result.next()) {
                            throw new SQLException("Failed to create room resource.");
                        }

                        resourceId = result.getInt(1);
                    }
                }

                try (PreparedStatement roomStatement =
                             connection.prepareStatement(roomSql)) {

                    roomStatement.setInt(1, resourceId);
                    roomStatement.setString(2, roomType);

                    if (floor != null) {
                        roomStatement.setInt(3, floor);
                    } else {
                        roomStatement.setNull(3, Types.INTEGER);
                    }

                    roomStatement.setInt(4, capacity);
                    roomStatement.setString(5, description);
                    roomStatement.setInt(6, accessible ? 1 : 0);

                    roomStatement.executeUpdate();
                }

                connection.commit();
                return resourceId;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    //get room by...
    public Room getRoomById(int resourceId) throws SQLException {

        String sql = """
                SELECT * FROM rooms
                WHERE resource_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, resourceId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapRoom(result);
                }
            }
        }

        return null;
    }

    public List<Room> getAllRooms() throws SQLException {

        List<Room> rooms = new ArrayList<>();

        String sql = """
                SELECT * FROM rooms
                ORDER BY resource_id
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                rooms.add(mapRoom(result));
            }
        }

        return rooms;
    }

    public List<Room> getRoomsByType(String roomType) throws SQLException {

        List<Room> rooms = new ArrayList<>();

        String sql = """
                SELECT * FROM rooms
                WHERE room_type = ?
                ORDER BY resource_id
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, roomType);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    rooms.add(mapRoom(result));
                }
            }
        }

        return rooms;
    }

    public List<Room> getRoomsByMinimumCapacity(int minimumCapacity)
            throws SQLException {

        List<Room> rooms = new ArrayList<>();

        String sql = """
                SELECT * FROM rooms
                WHERE capacity >= ?
                ORDER BY capacity, resource_id
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, minimumCapacity);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    rooms.add(mapRoom(result));
                }
            }
        }

        return rooms;
    }

    public List<Room> getRoomsByFloor(int floor) throws SQLException {

        List<Room> rooms = new ArrayList<>();

        String sql = """
                SELECT * FROM rooms
                WHERE floor = ?
                ORDER BY resource_id
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, floor);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    rooms.add(mapRoom(result));
                }
            }
        }

        return rooms;
    }

    public List<Room> getRoomsByAccessibility(boolean accessible)
            throws SQLException {

        List<Room> rooms = new ArrayList<>();

        String sql = """
                SELECT * FROM rooms
                WHERE accessibility = ?
                ORDER BY resource_id
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, accessible ? 1 : 0);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    rooms.add(mapRoom(result));
                }
            }
        }

        return rooms;
    }


    public boolean updateRoom(int resourceId, String roomType,
                              Integer floor, int capacity,
                              String description, boolean accessible)
            throws SQLException {

        String sql = """
                UPDATE rooms
                SET room_type = ?, floor = ?, capacity = ?,
                    description = ?, accessibility = ?
                WHERE resource_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, roomType);

            if (floor != null) {
                statement.setInt(2, floor);
            } else {
                statement.setNull(2, Types.INTEGER);
            }

            statement.setInt(3, capacity);
            statement.setString(4, description);
            statement.setInt(5, accessible ? 1 : 0);
            statement.setInt(6, resourceId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteRoom(int resourceId) throws SQLException {

        String sql = "DELETE FROM resources WHERE resource_id = ?";

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, resourceId);

            return statement.executeUpdate() > 0;
        }
    }

}
