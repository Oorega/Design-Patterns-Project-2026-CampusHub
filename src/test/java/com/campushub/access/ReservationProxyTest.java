
package com.campushub.access;

import com.campushub.database.DatabaseConnection;
import com.campushub.database.model.User;
import com.campushub.services.ReservationService;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ReservationProxyTest extends AccessTestBase {

    private User createUser(int id, String userType, String status) throws SQLException {
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO users (user_id, name, email, university_id, phone_number, password_hash, user_type, account_status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {

            statement.setInt(1, id);
            statement.setString(2, "Test User");
            statement.setString(3, "test" + id + "@example.com");
            statement.setString(4, "UNI" + id);
            statement.setString(5, "01000000000");
            statement.setString(6, "test-hash");
            statement.setString(7, userType);
            statement.setString(8, status);
            statement.executeUpdate();
        }

        return new User(id, "Test User", "test" + id + "@example.com",
                "UNI" + id, "01000000000", "test-hash", userType, status);
    }

    private void setRole(int userId, String role) throws SQLException {
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO user_ext (user_id, role) VALUES (?, ?)")) {
            statement.setInt(1, userId);
            statement.setString(2, role);
            statement.executeUpdate();
        }
    }

    private void createResource(int resourceId) throws SQLException {
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO resources (resource_id, name, resource_type, building_id) " +
                     "VALUES (?, ?, 'ROOM', NULL)")) {

            statement.setInt(1, resourceId);
            statement.setString(2, "Test Room");
            statement.executeUpdate();
        }
    }

    @Test
    void suspendedAccountIsDenied() throws SQLException {
        User user = createUser(1, "STUDENT", "SUSPENDED");
        ReservationProxy proxy = new ReservationProxy(new ReservationService());

        boolean result = proxy.book(user, 1,
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusHours(1),
                "Test");

        assertFalse(result);
        assertEquals("Your account is suspended and cannot make reservations.",
                proxy.getLastMessage());
    }

    @Test
    void pastStartTimeIsDenied() throws SQLException {
        User user = createUser(2, "STUDENT", "ACTIVE");
        ReservationProxy proxy = new ReservationProxy(new ReservationService());

        boolean result = proxy.book(user, 1,
                LocalDateTime.now().minusHours(2),
                LocalDateTime.now().minusHours(1),
                "Test");

        assertFalse(result);
        assertEquals("The start time is in the past.", proxy.getLastMessage());
    }

    @Test
    void studentCannotBookMoreThanTwoHours() throws SQLException {
        User user = createUser(3, "STUDENT", "ACTIVE");
        setRole(3, "STUDENT");
        ReservationProxy proxy = new ReservationProxy(new ReservationService());

        LocalDateTime start = LocalDateTime.now().plusDays(1);
        boolean result = proxy.book(user, 1, start, start.plusHours(3), "Test");

        assertFalse(result);
        assertEquals("Bookings are limited to 2 hours for your account type.",
                proxy.getLastMessage());
    }

    @Test
    void teachingAssistantCannotBookMoreThanThreeHours() throws SQLException {
        User user = createUser(4, "STUDENT", "ACTIVE");
        setRole(4, "TEACHING_ASSISTANT");
        ReservationProxy proxy = new ReservationProxy(new ReservationService());

        LocalDateTime start = LocalDateTime.now().plusDays(1);
        boolean result = proxy.book(user, 1, start, start.plusHours(4), "Test");

        assertFalse(result);
        assertEquals("Bookings are limited to 3 hours for your account type.",
                proxy.getLastMessage());
    }

    @Test
    void staffCannotBookMoreThanFourHours() throws SQLException {
        User user = createUser(5, "STAFF", "ACTIVE");
        setRole(5, "STAFF");
        ReservationProxy proxy = new ReservationProxy(new ReservationService());

        LocalDateTime start = LocalDateTime.now().plusDays(1);
        boolean result = proxy.book(user, 1, start, start.plusHours(5), "Test");

        assertFalse(result);
        assertEquals("Bookings are limited to 4 hours for your account type.",
                proxy.getLastMessage());
    }

    @Test
    void facultyCannotBookMoreThanSixHours() throws SQLException {
        User user = createUser(6, "FACULTY", "ACTIVE");
        setRole(6, "FACULTY");
        ReservationProxy proxy = new ReservationProxy(new ReservationService());

        LocalDateTime start = LocalDateTime.now().plusDays(1);
        boolean result = proxy.book(user, 1, start, start.plusHours(7), "Test");

        assertFalse(result);
        assertEquals("Bookings are limited to 6 hours for your account type.",
                proxy.getLastMessage());
    }

    @Test
    void maxHoursForReturnsExpectedLimits() {
        assertEquals(2, ReservationProxy.maxHoursFor(
                new User(1, "Student", "s@test.com", "U1", "", "", "STUDENT", "ACTIVE")));
        assertEquals(4, ReservationProxy.maxHoursFor(
                new User(2, "Staff", "s@test.com", "U2", "", "", "STAFF", "ACTIVE")));
        assertEquals(6, ReservationProxy.maxHoursFor(
                new User(3, "Faculty", "f@test.com", "U3", "", "", "FACULTY", "ACTIVE")));
        assertEquals(0, ReservationProxy.maxHoursFor(
                new User(4, "Admin", "a@test.com", "U4", "", "", "ADMIN", "ACTIVE")));
    }

    @Test
    void denyUpdatesLastMessage() {
        ReservationProxy proxy = new ReservationProxy(new ReservationService());

        assertFalse(proxy.deny("Test denial"));
        assertEquals("Test denial", proxy.getLastMessage());
    }

    @Test
    void successfulBookingIsAllowed() throws SQLException {
        User user = createUser(10, "STUDENT", "ACTIVE");
        setRole(10, "STUDENT");
        createResource(10);

        ReservationProxy proxy = new ReservationProxy(new ReservationService());

        LocalDateTime start = LocalDateTime.now().plusDays(1);

        boolean result = proxy.book(
                user, 10, start, start.plusHours(1), "Test Booking"
        );

        assertTrue(result);
        assertEquals("Booked.", proxy.getLastMessage());
    }

    @Test
    void overlappingBookingIsRejected() throws SQLException {
        User user = createUser(11, "STUDENT", "ACTIVE");
        setRole(11, "STUDENT");
        createResource(11);

        ReservationProxy proxy = new ReservationProxy(new ReservationService());

        LocalDateTime start = LocalDateTime.now().plusDays(2);

        boolean firstBooking = proxy.book(
                user, 11, start, start.plusHours(1), "First Booking"
        );

        boolean secondBooking = proxy.book(
                user, 11, start, start.plusHours(1), "Second Booking"
        );

        assertTrue(firstBooking);
        assertFalse(secondBooking);
        assertEquals("That time slot is not available", proxy.getLastMessage());
    }
}
