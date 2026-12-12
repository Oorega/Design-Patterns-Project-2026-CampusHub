
package com.campushub.services;

import com.campushub.database.DatabaseInitializer;
import com.campushub.database.DatabaseConnection;
import com.campushub.database.model.Reservation;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReservationServiceTest {

    @TempDir
    Path tempDir;

    private String previousDatabase;
    private ReservationService service;

    private int userId;
    private int resourceId;

    private LocalDateTime start;
    private LocalDateTime end;

    @BeforeEach
    void setUp() throws SQLException {
        previousDatabase = System.getProperty("campushub.db");

        Path testDatabase = tempDir.resolve("reservation-service-test.db");
        System.setProperty("campushub.db", testDatabase.toAbsolutePath().toString());

        new DatabaseInitializer().initializeDatabase();

        service = new ReservationService();

        userId = insertTestUser();
        resourceId = insertTestResource();

        start = LocalDateTime.of(2026, 12, 20, 10, 0);
        end = LocalDateTime.of(2026, 12, 20, 11, 0);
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
                INSERT INTO users (name, email, password_hash, user_type)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, "Test User");
            statement.setString(2, "test@example.com");
            statement.setString(3, "test-hash");
            statement.setString(4, "STUDENT");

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

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, "Test Room");
            statement.setString(2, "ROOM");

            statement.executeUpdate();

            try (ResultSet result = statement.getGeneratedKeys()) {
                assertTrue(result.next());
                return result.getInt(1);
            }
        }
    }

    private Reservation createReservation(
            LocalDateTime reservationStart,
            LocalDateTime reservationEnd) throws SQLException {

        assertTrue(service.makeReservation(
                userId, resourceId, reservationStart, reservationEnd, "Study"));

        List<Reservation> reservations =
                service.getReservationDAO().getReservationsByResource(resourceId);

        return reservations.stream()
                .filter(r -> r.getStartTime().equals(reservationStart))
                .findFirst()
                .orElseThrow();
    }

    @Test
    void makeReservationCreatesPendingReservation() throws SQLException {
        assertTrue(service.makeReservation(
                userId, resourceId, start, end, "Study"));

        List<Reservation> reservations =
                service.getReservationDAO().getReservationsByResource(resourceId);

        assertEquals(1, reservations.size());
        assertEquals("PENDING", reservations.get(0).getStatus());
        assertEquals("Study", reservations.get(0).getPurpose());
    }

    @Test
    void makeReservationRejectsOverlappingReservation() throws SQLException {
        assertTrue(service.makeReservation(
                userId, resourceId, start, end, "First"));

        assertFalse(service.makeReservation(
                userId, resourceId,
                start.plusMinutes(30),
                end.plusMinutes(30),
                "Second"));

        assertEquals(1,
                service.getReservationDAO()
                        .getReservationsByResource(resourceId).size());
    }

    @Test
    void makeReservationAllowsNonOverlappingReservation() throws SQLException {
        assertTrue(service.makeReservation(
                userId, resourceId, start, end, "First"));

        assertTrue(service.makeReservation(
                userId, resourceId,
                end, end.plusHours(1),
                "Second"));

        assertEquals(2,
                service.getReservationDAO()
                        .getReservationsByResource(resourceId).size());
    }

    @Test
    void modifyReservationUpdatesReservationDetails() throws SQLException {
        Reservation reservation = createReservation(start, end);

        LocalDateTime newStart = start.plusHours(2);
        LocalDateTime newEnd = end.plusHours(2);

        assertTrue(service.modifyReservation(
                reservation, newStart, newEnd, "Updated purpose", resourceId));

        Reservation updated = service.getReservationDAO()
                .getReservationById(reservation.getReservationId());

        assertEquals(newStart, updated.getStartTime());
        assertEquals(newEnd, updated.getEndTime());
        assertEquals("Updated purpose", updated.getPurpose());
    }

    @Test
    void modifyReservationRestoresOriginalTimesWhenConflictExists()
            throws SQLException {

        Reservation first = createReservation(start, end);

        createReservation(
                start.plusHours(2),
                end.plusHours(2));

        LocalDateTime originalStart = first.getStartTime();
        LocalDateTime originalEnd = first.getEndTime();

        assertFalse(service.modifyReservation(
                first,
                start.plusHours(2).plusMinutes(15),
                end.plusHours(2).plusMinutes(15),
                "Conflicting change",
                resourceId));

        assertEquals(originalStart, first.getStartTime());
        assertEquals(originalEnd, first.getEndTime());
    }

    @Test
    void approveReservationChangesStatusToApproved() throws SQLException {
        Reservation reservation = createReservation(start, end);

        assertTrue(service.approveReservation(reservation));

        Reservation updated = service.getReservationDAO()
                .getReservationById(reservation.getReservationId());

        assertEquals("APPROVED", updated.getStatus());
    }

    @Test
    void rejectReservationChangesStatusToRejected() throws SQLException {
        Reservation reservation = createReservation(start, end);

        assertTrue(service.rejectReservation(reservation));

        Reservation updated = service.getReservationDAO()
                .getReservationById(reservation.getReservationId());

        assertEquals("REJECTED", updated.getStatus());
    }

    @Test
    void checkInReservationChangesStatusToCheckedIn() throws SQLException {
        Reservation reservation = createReservation(start, end);

        assertTrue(service.approveReservation(reservation));
        assertTrue(service.checkInReservation(reservation));

        Reservation updated = service.getReservationDAO()
                .getReservationById(reservation.getReservationId());

        assertEquals("CHECKED_IN", updated.getStatus());
    }

    @Test
    void cancelReservationChangesStatusToCancelled() throws SQLException {
        Reservation reservation = createReservation(start, end);

        assertTrue(service.cancelReservation(reservation));

        Reservation updated = service.getReservationDAO()
                .getReservationById(reservation.getReservationId());

        assertEquals("CANCELLED", updated.getStatus());
    }

    @Test
    void setConflictStrategyUsesCustomStrategy() throws SQLException {
        service.setConflictStrategy((reservation, existingReservations) -> true);

        assertFalse(service.makeReservation(
                userId, resourceId, start, end, "Custom strategy test"));

        assertTrue(service.getReservationDAO()
                .getReservationsByResource(resourceId).isEmpty());
    }
}
