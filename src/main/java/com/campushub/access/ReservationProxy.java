package com.campushub.access;

import com.campushub.database.DatabaseConnection;
import com.campushub.database.model.User;
import com.campushub.services.ReservationService;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;

public class ReservationProxy implements ReservationBooking {

    private final ReservationBooking realBooking;
    private String lastMessage = "";

    public ReservationProxy(ReservationService reservationService) {
        this.realBooking = new RealReservationBooking(reservationService);
    }

    @Override
    public boolean book(User user, int resourceId, LocalDateTime start, LocalDateTime end, String purpose) {
        if ("SUSPENDED".equals(user.getAccountStatus())) {
            return deny("Your account is suspended and cannot make reservations.");
        }

        if (start.isBefore(LocalDateTime.now())) {
            return deny("The start time is in the past.");
        }

        double hours = Duration.between(start, end).toMinutes() / 60.0;
        int limit = maxHoursFor(user);
        if (limit > 0 && hours > limit) {
            return deny("Bookings are limited to " + limit + " hours for your account type.");
        }

        boolean booked = realBooking.book(user, resourceId, start, end, purpose);
        lastMessage = booked ? "Booked." : "That time slot is not available";
        return booked;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    /**
     * Longest single booking in hours (0 = unlimited). A teaching assistant is stored as a STUDENT in
     * users.user_type, so the finer role is read from user_ext first.
     */
    public static int maxHoursFor(User user) {
        String role = roleOf(user);
        switch (role) {
            case "TEACHING_ASSISTANT": return 3;
            case "STUDENT": return 2;
            case "STAFF": return 4;
            case "FACULTY": return 6;
            default: return 0;
        }
    }

    private static String roleOf(User user) {
        String sql = "SELECT role FROM user_ext WHERE user_id = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, user.getUserId());
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) return result.getString(1);
            }
        } catch (SQLException e) {
            System.err.println("Could not read the user role: " + e.getMessage());
        }
        return user.getUserType();
    }

    public boolean deny(String message) {
        lastMessage = message;
        System.out.println("Access denied: " + message);
        return false;
    }
}


