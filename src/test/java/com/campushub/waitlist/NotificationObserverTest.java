
package com.campushub.waitlist;

import com.campushub.database.DatabaseInitializer;
import com.campushub.database.SchemaExtensions;
import com.campushub.database.DatabaseConnection;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class NotificationObserverTest {

    @TempDir
    Path tempDir;

    private String previousDatabase;
    private NotificationObserver observer;
    private int userId = 1;

    @BeforeEach
    void setUp() throws SQLException {
        previousDatabase = System.getProperty("campushub.db");

        Path testDatabase = tempDir.resolve("notification-test.db");
        System.setProperty("campushub.db", testDatabase.toAbsolutePath().toString());

        new DatabaseInitializer().initializeDatabase();
        SchemaExtensions.apply();

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO users " +
                     "(user_id, name, email, password_hash, user_type, account_status) " +
                     "VALUES (?, ?, ?, ?, ?, ?)")) {

            statement.setInt(1, userId);
            statement.setString(2, "Test User");
            statement.setString(3, "notification@test.com");
            statement.setString(4, "test-hash");
            statement.setString(5, "STUDENT");
            statement.setString(6, "ACTIVE");
            statement.executeUpdate();
        }

        observer = new NotificationObserver();
    }

    @AfterEach
    void restoreDatabaseProperty() {
        if (previousDatabase == null) {
            System.clearProperty("campushub.db");
        } else {
            System.setProperty("campushub.db", previousDatabase);
        }
    }

    private void publish(EventType type, String message) {
        observer.onEvent(new ReservationEvent(
                type, 10, 20, userId, message
        ));
    }

    private int notificationCount() throws SQLException {
        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT COUNT(*) FROM notifications WHERE user_id = ?")) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1);
            }
        }
    }

    private void assertNotification(
            String expectedTitle,
            String expectedCategory,
            String expectedMessage
    ) throws SQLException {

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT title, message, category, created_at " +
                     "FROM notifications WHERE user_id = ?")) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {
                assertTrue(result.next());
                assertEquals(expectedTitle, result.getString("title"));
                assertEquals(expectedMessage, result.getString("message"));
                assertEquals(expectedCategory, result.getString("category"));
                assertNotNull(result.getString("created_at"));
                assertFalse(result.next());
            }
        }
    }

    @Test
    void approvedEventCreatesApprovalNotification() throws SQLException {
        publish(EventType.APPROVED, "Your reservation was approved.");

        assertEquals(1, notificationCount());
        assertNotification(
                "Reservation approved",
                "APPROVAL",
                "Your reservation was approved."
        );
    }

    @Test
    void rejectedEventCreatesApprovalNotification() throws SQLException {
        publish(EventType.REJECTED, "Your reservation was rejected.");

        assertEquals(1, notificationCount());
        assertNotification(
                "Reservation rejected",
                "APPROVAL",
                "Your reservation was rejected."
        );
    }

    @Test
    void cancelledEventCreatesReservationNotification() throws SQLException {
        publish(EventType.RESERVATION_CANCELLED, "Reservation cancelled.");

        assertEquals(1, notificationCount());
        assertNotification(
                "Reservation cancelled",
                "RESERVATION",
                "Reservation cancelled."
        );
    }

    @Test
    void noShowEventCreatesCheckInNotification() throws SQLException {
        publish(EventType.NO_SHOW, "You did not check in.");

        assertEquals(1, notificationCount());
        assertNotification(
                "No-show recorded",
                "CHECK_IN",
                "You did not check in."
        );
    }

    @Test
    void waitlistOfferCreatesWaitlistNotification() throws SQLException {
        publish(EventType.WAITLIST_OFFER, "A slot is available.");

        assertEquals(1, notificationCount());
        assertNotification(
                "A waitlisted slot is available",
                "WAITLIST",
                "A slot is available."
        );
    }

    @Test
    void slotReleasedEventDoesNotCreateNotification() throws SQLException {
        publish(EventType.SLOT_RELEASED, "A slot was released.");

        assertEquals(0, notificationCount());
    }
}
