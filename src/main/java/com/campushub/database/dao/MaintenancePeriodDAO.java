
package com.campushub.database.dao;

import com.campushub.database.DatabaseConnection;
import com.campushub.database.model.MaintenancePeriod;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MaintenancePeriodDAO {

    private int addMaintenance(Integer buildingId, Integer resourceId,
                               LocalDateTime startTime, LocalDateTime endTime,
                               String reason) throws SQLException {

        String sql = """
                INSERT INTO maintenance_periods
                (building_id, resource_id, start_time, end_time, reason)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            if (buildingId != null) {
                statement.setInt(1, buildingId);
            } else {
                statement.setNull(1, Types.INTEGER);
            }

            if (resourceId != null) {
                statement.setInt(2, resourceId);
            } else {
                statement.setNull(2, Types.INTEGER);
            }

            statement.setString(3, startTime.toString());
            statement.setString(4, endTime.toString());
            statement.setString(5, reason);

            statement.executeUpdate();

            try (ResultSet result = statement.getGeneratedKeys()) {
                if (result.next()) {
                    return result.getInt(1);
                }
            }
        }

        return -1;
    }

    public int addBuildingMaintenance(int buildingId,
                                      LocalDateTime startTime,
                                      LocalDateTime endTime,
                                      String reason) throws SQLException {
        return addMaintenance(buildingId, null, startTime, endTime, reason);
    }

    public int addResourceMaintenance(int resourceId,
                                      LocalDateTime startTime,
                                      LocalDateTime endTime,
                                      String reason) throws SQLException {

        return addMaintenance(null, resourceId, startTime, endTime, reason);
    }


    //get period by...
    private List<MaintenancePeriod> getMaintenanceByTarget(String column,
                                                           int targetId)
            throws SQLException {

        List<MaintenancePeriod> periods = new ArrayList<>();

        String sql = """
                SELECT * FROM maintenance_periods
                WHERE %s = ?
                ORDER BY start_time
                """.formatted(column);

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, targetId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    periods.add(mapMaintenance(result));
                }
            }
        }

        return periods;
    }

    public MaintenancePeriod getMaintenanceById(int maintenanceId)
            throws SQLException {

        String sql = """
                SELECT * FROM maintenance_periods
                WHERE maintenance_id = ?
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, maintenanceId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapMaintenance(result);
                }
            }
        }

        return null;
    }

    public List<MaintenancePeriod> getAllMaintenance() throws SQLException {

        List<MaintenancePeriod> periods = new ArrayList<>();

        String sql = """
                SELECT * FROM maintenance_periods
                ORDER BY start_time
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                periods.add(mapMaintenance(result));
            }
        }

        return periods;
    }

    public List<MaintenancePeriod> getMaintenanceByBuilding(int buildingId)
            throws SQLException {

        return getMaintenanceByTarget("building_id", buildingId);
    }

    public List<MaintenancePeriod> getMaintenanceByResource(int resourceId)
            throws SQLException {

        return getMaintenanceByTarget("resource_id", resourceId);
    }


    public boolean updateMaintenance(int maintenanceId,
                                     LocalDateTime startTime,
                                     LocalDateTime endTime,
                                     String reason) throws SQLException {

        String sql = """
                UPDATE maintenance_periods
                SET start_time = ?, end_time = ?, reason = ?
                WHERE maintenance_id = ?
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, startTime.toString());
            statement.setString(2, endTime.toString());
            statement.setString(3, reason);
            statement.setInt(4, maintenanceId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean cancelMaintenance(int maintenanceId) throws SQLException {

        String sql = """
                DELETE FROM maintenance_periods
                WHERE maintenance_id = ?
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, maintenanceId);

            return statement.executeUpdate() > 0;
        }
    }


    //check whether for maintenance overlap
    public boolean hasBuildingMaintenanceOverlap(int buildingId,
                                                 LocalDateTime startTime,
                                                 LocalDateTime endTime)
            throws SQLException {

        return hasOverlap("building_id", buildingId, startTime, endTime);
    }

    public boolean hasResourceMaintenanceOverlap(int resourceId,
                                                 LocalDateTime startTime,
                                                 LocalDateTime endTime)
            throws SQLException {

        return hasOverlap("resource_id", resourceId, startTime, endTime);
    }

    private boolean hasOverlap(String column, int targetId,
                               LocalDateTime startTime,
                               LocalDateTime endTime) throws SQLException {

        String sql = """
                SELECT COUNT(*) FROM maintenance_periods
                WHERE %s = ?
                  AND start_time < ?
                  AND end_time > ?
                """.formatted(column);

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, targetId);
            statement.setString(2, endTime.toString());
            statement.setString(3, startTime.toString());

            try (ResultSet result = statement.executeQuery()) {
                return result.next() && result.getInt(1) > 0;
            }
        }
    }


    private MaintenancePeriod mapMaintenance(ResultSet result)
            throws SQLException {

        int buildingValue = result.getInt("building_id");
        Integer buildingId = result.wasNull() ? null : buildingValue;

        int resourceValue = result.getInt("resource_id");
        Integer resourceId = result.wasNull() ? null : resourceValue;

        return new MaintenancePeriod(
                result.getInt("maintenance_id"),
                buildingId,
                resourceId,
                LocalDateTime.parse(result.getString("start_time")),
                LocalDateTime.parse(result.getString("end_time")),
                result.getString("reason")
        );
    }
}
