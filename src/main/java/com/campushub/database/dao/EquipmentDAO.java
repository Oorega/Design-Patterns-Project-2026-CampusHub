
package com.campushub.database.dao;

import com.campushub.database.DatabaseConnection;
import com.campushub.database.model.Equipment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EquipmentDAO {

    private Equipment mapEquipment(ResultSet result) throws SQLException {

        return new Equipment(
                result.getInt("resource_id"),
                result.getString("equipment_type"),
                result.getString("description")
        );
    }

    public int addEquipment(String name, Integer buildingId,
                            String equipmentType, String description)
            throws SQLException {

        String resourceSql = """
                INSERT INTO resources (name, resource_type, building_id)
                VALUES (?, 'EQUIPMENT', ?)
                """;

        String equipmentSql = """
                INSERT INTO equipment (resource_id, equipment_type, description)
                VALUES (?, ?, ?)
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
                            throw new SQLException("Failed to create equipment resource.");
                        }

                        resourceId = result.getInt(1);
                    }
                }

                try (PreparedStatement equipmentStatement =
                             connection.prepareStatement(equipmentSql)) {

                    equipmentStatement.setInt(1, resourceId);
                    equipmentStatement.setString(2, equipmentType);
                    equipmentStatement.setString(3, description);

                    equipmentStatement.executeUpdate();
                }

                connection.commit();
                return resourceId;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }


    //get equipment by...
    public Equipment getEquipmentById(int resourceId) throws SQLException {

        String sql = """
                SELECT * FROM equipment
                WHERE resource_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, resourceId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapEquipment(result);
                }
            }
        }

        return null;
    }

    public List<Equipment> getAllEquipment() throws SQLException {

        List<Equipment> equipmentList = new ArrayList<>();

        String sql = """
                SELECT * FROM equipment
                ORDER BY resource_id
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                equipmentList.add(mapEquipment(result));
            }
        }

        return equipmentList;
    }

    public List<Equipment> getEquipmentByType(String equipmentType)
            throws SQLException {

        List<Equipment> equipmentList = new ArrayList<>();

        String sql = """
                SELECT * FROM equipment
                WHERE equipment_type = ?
                ORDER BY resource_id
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, equipmentType);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    equipmentList.add(mapEquipment(result));
                }
            }
        }

        return equipmentList;
    }


    public boolean updateEquipment(int resourceId, String equipmentType,
                                   String description) throws SQLException {

        String sql = """
                UPDATE equipment
                SET equipment_type = ?, description = ?
                WHERE resource_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, equipmentType);
            statement.setString(2, description);
            statement.setInt(3, resourceId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteEquipment(int resourceId) throws SQLException {

        String sql = "DELETE FROM resources WHERE resource_id = ?";

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, resourceId);

            return statement.executeUpdate() > 0;
        }
    }

}
