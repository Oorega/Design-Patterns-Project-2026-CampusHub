
package com.campushub.database.dao;

import com.campushub.database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportDAO {

    //reservations within a time range
    public List<Map<String, Object>> getReservationReport(
            String startDate, String endDate) throws SQLException {

        List<Map<String, Object>> report = new ArrayList<>();

        String sql = """
                SELECT r.reservation_id, u.name AS user_name,
                       r.start_time, r.end_time, r.purpose, r.status
                FROM reservations r
                JOIN users u ON r.user_id = u.user_id
                WHERE r.start_time >= ? AND r.start_time < ?
                ORDER BY r.start_time
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, startDate);
            statement.setString(2, endDate);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("reservationId", result.getInt("reservation_id"));
                    row.put("userName", result.getString("user_name"));
                    row.put("startTime", result.getString("start_time"));
                    row.put("endTime", result.getString("end_time"));
                    row.put("purpose", result.getString("purpose"));
                    row.put("status", result.getString("status"));
                    report.add(row);
                }
            }
        }

        return report;
    }

    //aggregate reservations by status and count them
    public Map<String, Integer> getReservationCountsByStatus()
            throws SQLException {

        Map<String, Integer> counts = new LinkedHashMap<>();

        String sql = """
                SELECT status, COUNT(*) AS total
                FROM reservations
                GROUP BY status
                ORDER BY status
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                counts.put(result.getString("status"), result.getInt("total"));
            }
        }

        return counts;
    }

    //reservations per resource
    public List<Map<String, Object>> getResourceUtilization()
            throws SQLException {

        List<Map<String, Object>> report = new ArrayList<>();

        String sql = """
                SELECT res.resource_id, res.name, res.resource_type,
                       COUNT(r.reservation_id) AS reservation_count
                FROM resources res
                LEFT JOIN reservation_resources rr
                    ON res.resource_id = rr.resource_id
                LEFT JOIN reservations r
                    ON rr.reservation_id = r.reservation_id
                    AND r.status NOT IN ('CANCELLED', 'REJECTED')
                GROUP BY res.resource_id, res.name, res.resource_type
                ORDER BY reservation_count DESC
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("resourceId", result.getInt("resource_id"));
                row.put("resourceName", result.getString("name"));
                row.put("resourceType", result.getString("resource_type"));
                row.put("reservationCount", result.getInt("reservation_count"));
                report.add(row);
            }
        }

        return report;
    }

    //cancellations grouped by user
    public List<Map<String, Object>> getFrequentCancellations()
            throws SQLException {

        List<Map<String, Object>> report = new ArrayList<>();

        String sql = """
                SELECT u.user_id, u.name, COUNT(*) AS cancellation_count
                FROM reservations r
                JOIN users u ON r.user_id = u.user_id
                WHERE r.status = 'CANCELLED'
                GROUP BY u.user_id, u.name
                ORDER BY cancellation_count DESC
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("userId", result.getInt("user_id"));
                row.put("userName", result.getString("name"));
                row.put("cancellationCount", result.getInt("cancellation_count"));
                report.add(row);
            }
        }

        return report;
    }

    //reservations per day
    public List<Map<String, Object>> getDailyReservationCounts(
            String startDate, String endDate) throws SQLException {

        List<Map<String, Object>> report = new ArrayList<>();

        String sql = """
                SELECT substr(start_time, 1, 10) AS reservation_date,
                       COUNT(*) AS reservation_count
                FROM reservations
                WHERE start_time >= ? AND start_time < ?
                GROUP BY substr(start_time, 1, 10)
                ORDER BY reservation_date
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, startDate);
            statement.setString(2, endDate);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("date", result.getString("reservation_date"));
                    row.put("reservationCount", result.getInt("reservation_count"));
                    report.add(row);
                }
            }
        }

        return report;
    }
}
