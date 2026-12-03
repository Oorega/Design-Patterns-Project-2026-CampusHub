
package com.campushub.database.dao;

import com.campushub.database.DatabaseConnection;
import com.campushub.database.model.ApprovalRequest;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ApprovalRequestDAO {

    public int createApprovalRequest(int reservationId) throws SQLException {

        String sql = """
                INSERT INTO approval_requests (reservation_id, status, created_at)
                VALUES (?, 'PENDING', ?)
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, reservationId);
            statement.setString(2, LocalDateTime.now().toString());

            statement.executeUpdate();

            try (ResultSet result = statement.getGeneratedKeys()) {
                if (result.next()) {
                    return result.getInt(1);
                }
            }
        }

        return -1;
    }


    public ApprovalRequest getApprovalById(int approvalId) throws SQLException {

        String sql = "SELECT * FROM approval_requests WHERE approval_id = ?";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, approvalId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapApproval(result);
                }
            }
        }

        return null;
    }

    public ApprovalRequest getApprovalByReservation(int reservationId)
            throws SQLException {

        String sql = """
                SELECT * FROM approval_requests
                WHERE reservation_id = ?
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reservationId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapApproval(result);
                }
            }
        }

        return null;
    }

    public List<ApprovalRequest> getAllApprovalRequests() throws SQLException {

        List<ApprovalRequest> approvals = new ArrayList<>();

        String sql = """
                SELECT * FROM approval_requests
                ORDER BY created_at DESC
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                approvals.add(mapApproval(result));
            }
        }

        return approvals;
    }

    public List<ApprovalRequest> getPendingApprovals() throws SQLException {

        List<ApprovalRequest> approvals = new ArrayList<>();

        String sql = """
                SELECT * FROM approval_requests
                WHERE status = 'PENDING'
                ORDER BY created_at
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                approvals.add(mapApproval(result));
            }
        }

        return approvals;
    }


    public boolean updateApprovalStatus(int approvalId, String status)
            throws SQLException {

        String sql = """
                UPDATE approval_requests
                SET status = ?
                WHERE approval_id = ?
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setInt(2, approvalId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteApprovalRequest(int approvalId) throws SQLException {

        String sql = "DELETE FROM approval_requests WHERE approval_id = ?";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, approvalId);

            return statement.executeUpdate() > 0;
        }
    }

    private ApprovalRequest mapApproval(ResultSet result) throws SQLException {

        return new ApprovalRequest(
                result.getInt("approval_id"),
                result.getInt("reservation_id"),
                result.getString("status"),
                LocalDateTime.parse(result.getString("created_at"))
        );
    }
}
