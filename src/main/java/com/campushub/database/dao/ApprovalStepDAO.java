
package com.campushub.database.dao;

import com.campushub.database.DatabaseConnection;
import com.campushub.database.model.ApprovalStep;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ApprovalStepDAO {

    public int addApprovalStep(int approvalId, int stepOrder,
                               Integer approverId) throws SQLException {

        String sql = """
                INSERT INTO approval_steps
                (approval_id, step_order, approver_id, status)
                VALUES (?, ?, ?, 'PENDING')
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, approvalId);
            statement.setInt(2, stepOrder);

            if (approverId != null) {
                statement.setInt(3, approverId);
            } else {
                statement.setNull(3, Types.INTEGER);
            }

            statement.executeUpdate();

            try (ResultSet result = statement.getGeneratedKeys()) {
                if (result.next()) {
                    return result.getInt(1);
                }
            }
        }

        return -1;
    }


    //get step by...
    public ApprovalStep getStepById(int stepId) throws SQLException {

        String sql = "SELECT * FROM approval_steps WHERE step_id = ?";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, stepId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapStep(result);
                }
            }
        }

        return null;
    }

    public List<ApprovalStep> getStepsByApproval(int approvalId)
            throws SQLException {

        List<ApprovalStep> steps = new ArrayList<>();

        String sql = """
                SELECT * FROM approval_steps
                WHERE approval_id = ?
                ORDER BY step_order
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, approvalId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    steps.add(mapStep(result));
                }
            }
        }

        return steps;
    }

    public List<ApprovalStep> getStepsByApprover(int approverId)
            throws SQLException {

        List<ApprovalStep> steps = new ArrayList<>();

        String sql = """
                SELECT * FROM approval_steps
                WHERE approver_id = ?
                ORDER BY approval_id, step_order
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, approverId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    steps.add(mapStep(result));
                }
            }
        }

        return steps;
    }

    public ApprovalStep getCurrentPendingStep(int approvalId)
            throws SQLException {

        String sql = """
                SELECT * FROM approval_steps
                WHERE approval_id = ?
                  AND status = 'PENDING'
                ORDER BY step_order
                LIMIT 1
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, approvalId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapStep(result);
                }
            }
        }

        return null;
    }


    public boolean assignApprover(int stepId, int approverId)
            throws SQLException {

        String sql = """
                UPDATE approval_steps
                SET approver_id = ?
                WHERE step_id = ? AND status = 'PENDING'
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, approverId);
            statement.setInt(2, stepId);

            return statement.executeUpdate() > 0;
        }
    }

    //update status methods
    public boolean updateStepStatus(int stepId, String status)
            throws SQLException {

        String sql = """
                UPDATE approval_steps
                SET status = ?, decision_time = ?
                WHERE step_id = ? AND status = 'PENDING'
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setString(2, LocalDateTime.now().toString());
            statement.setInt(3, stepId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean approveStep(int stepId) throws SQLException {
        return updateStepStatus(stepId, "APPROVED");
    }

    public boolean rejectStep(int stepId) throws SQLException {
        return updateStepStatus(stepId, "REJECTED");
    }


    private ApprovalStep mapStep(ResultSet result) throws SQLException {

        int approverValue = result.getInt("approver_id");
        Integer approverId = result.wasNull() ? null : approverValue;

        String decision = result.getString("decision_time");

        return new ApprovalStep(
                result.getInt("step_id"),
                result.getInt("approval_id"),
                result.getInt("step_order"),
                approverId,
                result.getString("status"),
                decision != null ? LocalDateTime.parse(decision) : null
        );
    }
}
