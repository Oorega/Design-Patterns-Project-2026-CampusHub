package com.campushub.waitlist;

import com.campushub.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class NotificationObserver implements ReservationObserver {

    @Override
    public void onEvent(ReservationEvent event) {
        String title = titleOf(event.getType());
        if (title == null) return;

        String sql = "INSERT INTO notifications (user_id,title,message,category,created_at) VALUES (?,?,?,?,?)";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, event.getUserId());
            statement.setString(2, title);
            statement.setString(3, event.getMessage());
            statement.setString(4, categoryOf(event.getType()));
            statement.setString(5, LocalDateTime.now().withNano(0).toString());
            statement.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Notification failed: " + e.getMessage());
        }
    }

    private static String titleOf(EventType type) {
        return switch (type) {
            case APPROVED -> "Reservation approved";
            case REJECTED -> "Reservation rejected";
            case RESERVATION_CANCELLED -> "Reservation cancelled";
            case NO_SHOW -> "No-show recorded";
            case WAITLIST_OFFER -> "A waitlisted slot is available";
            default -> null;
        };
    }

    private static String categoryOf(EventType type) {
        return switch (type) {
            case APPROVED, REJECTED -> "APPROVAL";
            case RESERVATION_CANCELLED -> "RESERVATION";
            case NO_SHOW -> "CHECK_IN";
            default -> "WAITLIST";
        };
    }
}