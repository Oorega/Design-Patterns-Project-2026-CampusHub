
package com.campushub.services;

import com.campushub.database.DatabaseConnection;
import com.campushub.database.DatabaseInitializer;
import com.campushub.database.SchemaExtensions;
import com.campushub.database.dao.WaitlistDAO;
import com.campushub.database.model.User;
import com.campushub.waitlist.ReservationEventPublisher;
import com.campushub.waitlist.WaitlistPromotionObserver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class CampusHubFacadeTest {

    @TempDir
    Path tempDir;

    private String previousDatabase;

    private CampusHubFacade facade;
    private User user;
    private int resourceId;

    @BeforeEach
    void setUp() throws SQLException {
        previousDatabase = System.getProperty("campushub.db");

        Path testDatabase = tempDir.resolve("facade-test.db");
        System.setProperty(
                "campushub.db",
                testDatabase.toAbsolutePath().toString()
        );

        new DatabaseInitializer().initializeDatabase();
        SchemaExtensions.apply();

        int userId = insertTestUser();
        resourceId = insertTestResource();

        user = new User(
                userId,
                "Test User",
                "test@example.com",
                null,
                null,
                "test-hash",
                "STUDENT",
                "ACTIVE"
        );

        facade = new CampusHubFacade();
    }

    @AfterEach
    void tearDown() {
        if (previousDatabase == null) {
            System.clearProperty("campushub.db");
        } else {
            System.setProperty("campushub.db", previousDatabase);
        }
    }

    private int insertTestUser() throws SQLException {
        String sql = """
                INSERT INTO users
                (name, email, password_hash, user_type, account_status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, "Test User");
            statement.setString(2, "test@example.com");
            statement.setString(3, "test-hash");
            statement.setString(4, "STUDENT");
            statement.setString(5, "ACTIVE");

            statement.executeUpdate();

            try (ResultSet result = statement.getGeneratedKeys()) {
                assertTrue(result.next());
                return result.getInt(1);
            }
        }
    }

    private int insertTestResource() throws SQLException {
        String sql = """
                INSERT INTO resources (name, resource_type)
                VALUES (?, ?)
                """;

        int id;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, "Test Study Room");
            statement.setString(2, "ROOM");

            statement.executeUpdate();

            try (ResultSet result = statement.getGeneratedKeys()) {
                assertTrue(result.next());
                id = result.getInt(1);
            }
        }

        String extensionSql = """
                INSERT INTO resource_ext
                (resource_id, category, requires_approval, requires_safety)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(extensionSql)) {

            statement.setInt(1, id);
            statement.setString(2, "STUDY_ROOM");
            statement.setInt(3, 0);
            statement.setInt(4, 0);
            statement.executeUpdate();
        }

        return id;
    }

    @Test
    void bookReturnsResourceNotFoundForInvalidResource() {
        String result = facade.book(
                user,
                9999,
                LocalDateTime.now().plusDays(2),
                null,
                null
        );

        assertEquals("Resource not found.", result);
    }

    @Test
    void bookCreatesApprovedStudyRoomReservation() {
        LocalDateTime start = LocalDateTime.now()
                .plusDays(2)
                .withNano(0);

        String result = facade.book(
                user,
                resourceId,
                start,
                null,
                null
        );

        assertTrue(result.contains("is APPROVED."), result);
    }

    @Test
    void bookStudyRoomUsesFacadeBookingFlow() {
        LocalDateTime start = LocalDateTime.now()
                .plusDays(3)
                .withNano(0);

        String result = facade.bookStudyRoom(user, resourceId, start);

        assertTrue(result.contains("is APPROVED."), result);
    }

    @Test
    void secondOverlappingBookingIsRejected() {
        LocalDateTime start = LocalDateTime.now()
                .plusDays(4)
                .withNano(0);

        String firstResult = facade.book(
                user, resourceId, start, null, null
        );

        String secondResult = facade.book(
                user, resourceId, start, null, null
        );

        assertTrue(firstResult.contains("is APPROVED."), firstResult);
        assertTrue(secondResult.startsWith("Not booked:"), secondResult);
    }

    @Test
    void cancelReservationReturnsNotFoundForInvalidId() {
        assertEquals(
                "Reservation not found.",
                facade.cancelReservation(9999)
        );
    }

    @Test
    void cancelReservationCancelsExistingReservation() throws SQLException {
        LocalDateTime start = LocalDateTime.now()
                .plusDays(2)
                .withNano(0);

        String bookingResult = facade.book(
                user, resourceId, start, null, null
        );

        int reservationId = Integer.parseInt(
                bookingResult.substring(
                        bookingResult.indexOf('#') + 1,
                        bookingResult.indexOf(" is")
                )
        );

        assertTrue(bookingResult.contains("is APPROVED."));

        assertEquals(
                "Reservation #" + reservationId + " cancelled.",
                facade.cancelReservation(reservationId)
        );
    }

    @Test
    void cancellingReservationPromotesNextWaitlistUser()
            throws SQLException {

        LocalDateTime requestedStart = LocalDateTime.now()
                .plusDays(6)
                .withNano(0);

        // Create a reservation through the facade.
        String bookingResult = facade.book(
                user, resourceId, requestedStart, null, null
        );

        assertTrue(bookingResult.contains("is APPROVED."), bookingResult);

        int reservationId = Integer.parseInt(
                bookingResult.substring(
                        bookingResult.indexOf('#') + 1,
                        bookingResult.indexOf(" is")
                )
        );

        // Retrieve the actual reservation time range.
        LocalDateTime startTime;
        LocalDateTime endTime;

        String reservationSql = """
                SELECT start_time, end_time
                FROM reservations
                WHERE reservation_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(reservationSql)) {

            statement.setInt(1, reservationId);

            try (ResultSet result = statement.executeQuery()) {
                assertTrue(result.next());

                startTime = LocalDateTime.parse(
                        result.getString("start_time")
                );

                endTime = LocalDateTime.parse(
                        result.getString("end_time")
                );
            }
        }

        // Create another user to join the waitlist.
        int waitingUserId;

        String userSql = """
                INSERT INTO users
                (name, email, password_hash, user_type, account_status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             userSql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, "Waiting User");
            statement.setString(2, "waiting@example.com");
            statement.setString(3, "test-hash");
            statement.setString(4, "STUDENT");
            statement.setString(5, "ACTIVE");

            statement.executeUpdate();

            try (ResultSet result = statement.getGeneratedKeys()) {
                assertTrue(result.next());
                waitingUserId = result.getInt(1);
            }
        }

        // Add the user to the same time slot.
        WaitlistDAO waitlistDAO = new WaitlistDAO();

        int waitlistId = waitlistDAO.joinWaitlist(
                waitingUserId,
                resourceId,
                startTime,
                endTime
        );

        assertTrue(waitlistId > 0);

        // Register the promotion observer.
        ReservationEventPublisher publisher =
                ReservationEventPublisher.getInstance();

        WaitlistPromotionObserver observer =
                new WaitlistPromotionObserver();

        publisher.subscribe(observer);

        try {
            // Cancel the reservation through the facade.
            assertEquals(
                    "Reservation #" + reservationId + " cancelled.",
                    facade.cancelReservation(reservationId)
            );
        } finally {
            publisher.unsubscribe(observer);
        }

        // Verify that the waiting user received the offer.
        String statusSql = """
                SELECT status
                FROM waitlists
                WHERE waitlist_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(statusSql)) {

            statement.setInt(1, waitlistId);

            try (ResultSet result = statement.executeQuery()) {
                assertTrue(result.next());
                assertEquals("NOTIFIED", result.getString("status"));
            }
        }
    }

    @Test
    void checkInReturnsNotFoundForInvalidId() {
        assertEquals(
                "Reservation not found.",
                facade.checkIn(9999)
        );
    }

    @Test
    void checkInReturnsRefusedForReservationOutsideCheckInWindow() {
        LocalDateTime start = LocalDateTime.now()
                .plusDays(2)
                .withNano(0);

        String bookingResult = facade.book(
                user, resourceId, start, null, null
        );

        int reservationId = Integer.parseInt(
                bookingResult.substring(
                        bookingResult.indexOf('#') + 1,
                        bookingResult.indexOf(" is")
                )
        );

        assertEquals(
                "Check-in refused (not approved, or outside the check-in window).",
                facade.checkIn(reservationId)
        );
    }

    @Test
    void exportToCalendarReturnsNotFoundForInvalidId() {
        assertEquals(
                "Reservation not found.",
                facade.exportToCalendar(9999)
        );
    }

    @Test
    void exportToCalendarExportsExistingReservation() {
        LocalDateTime start = LocalDateTime.now()
                .plusDays(2)
                .withNano(0);

        String bookingResult = facade.book(
                user, resourceId, start, null, null
        );

        int reservationId = Integer.parseInt(
                bookingResult.substring(
                        bookingResult.indexOf('#') + 1,
                        bookingResult.indexOf(" is")
                )
        );

        assertEquals(
                "Exported to calendar.",
                facade.exportToCalendar(reservationId)
        );
    }

    @Test
    void joinWaitlistAddsUserSuccessfully() {
        LocalDateTime start = LocalDateTime.now().plusDays(5);
        LocalDateTime end = start.plusHours(1);

        String result = facade.joinWaitlist(
                user, resourceId, start, end
        );

        assertTrue(
                result.startsWith("Added to the waitlist (entry #"),
                result
        );
    }
}
