
package com.campushub.waitlist;

import com.campushub.database.DatabaseConnection;
import com.campushub.database.DatabaseInitializer;
import com.campushub.database.SchemaExtensions;
import com.campushub.database.dao.CheckInDAO;
import com.campushub.database.dao.ReservationDAO;
import com.campushub.database.dao.ReservationResourceDAO;
import com.campushub.database.model.Reservation;
import com.campushub.services.ReservationService;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class CheckInServiceTest {

    @TempDir
    Path tempDir;

    private String previousDatabase;

    private CheckInService checkInService;
    private ReservationService reservationService;

    private final CheckInDAO checkInDAO = new CheckInDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final ReservationResourceDAO reservationResourceDAO =
            new ReservationResourceDAO();

    private final ReservationEventPublisher publisher =
            ReservationEventPublisher.getInstance();

    private final List<ReservationEvent> receivedEvents = new ArrayList<>();

    private final ReservationObserver testObserver = receivedEvents::add;

    private final int userId = 1;
    private final int resourceId = 1;

    @BeforeEach
    void setUp() throws SQLException {
        previousDatabase = System.getProperty("campushub.db");

        Path testDatabase = tempDir.resolve("checkin-test.db");
        System.setProperty("campushub.db",
                testDatabase.toAbsolutePath().toString());

        new DatabaseInitializer().initializeDatabase();
        SchemaExtensions.apply();

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     """
                     INSERT INTO users
                     (user_id, name, email, password_hash, user_type, account_status)
                     VALUES (?, ?, ?, ?, ?, ?)
                     """)) {

            statement.setInt(1, userId);
            statement.setString(2, "Check In Test User");
            statement.setString(3, "checkin@test.com");
            statement.setString(4, "test-hash");
            statement.setString(5, "STUDENT");
            statement.setString(6, "ACTIVE");
            statement.executeUpdate();
        }

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     """
                     INSERT INTO resources
                     (resource_id, name, resource_type, building_id)
                     VALUES (?, ?, ?, NULL)
                     """)) {

            statement.setInt(1, resourceId);
            statement.setString(2, "Test Room");
            statement.setString(3, "ROOM");
            statement.executeUpdate();
        }

        reservationService = new ReservationService();
        checkInService = new CheckInService(reservationService);

        receivedEvents.clear();
        publisher.subscribe(testObserver);
    }

    @AfterEach
    void tearDown() {
        publisher.unsubscribe(testObserver);

        if (previousDatabase == null) {
            System.clearProperty("campushub.db");
        } else {
            System.setProperty("campushub.db", previousDatabase);
        }
    }

    private Reservation createReservation(
            LocalDateTime start,
            String status
    ) throws SQLException {

        int id = reservationDAO.addReservation(
                userId,
                start,
                start.plusHours(1),
                "Check-in test",
                status
        );

        assertTrue(id > 0);

        reservationResourceDAO.addResourceToReservation(id, resourceId);

        return new Reservation(
                id,
                userId,
                start,
                start.plusHours(1),
                "Check-in test",
                status
        );
    }

    private String getReservationStatus(int reservationId)
            throws SQLException {

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT status FROM reservations WHERE reservation_id = ?")) {

            statement.setInt(1, reservationId);

            try (ResultSet result = statement.executeQuery()) {
                assertTrue(result.next());
                return result.getString("status");
            }
        }
    }

    @Test
    void checkInRejectsNonApprovedReservation() throws SQLException {
        Reservation reservation = createReservation(
                LocalDateTime.now().minusMinutes(1),
                "PENDING"
        );

        assertFalse(checkInService.checkIn(reservation));
        assertNull(checkInDAO.getCheckInByReservation(
                reservation.getReservationId()));
    }

    @Test
    void checkInRejectsReservationTooEarly() throws SQLException {
        Reservation reservation = createReservation(
                LocalDateTime.now().plusMinutes(30),
                "APPROVED"
        );

        assertFalse(checkInService.checkIn(reservation));
        assertNull(checkInDAO.getCheckInByReservation(
                reservation.getReservationId()));
    }

    @Test
    void checkInRejectsReservationAfterGracePeriod() throws SQLException {
        Reservation reservation = createReservation(
                LocalDateTime.now().minusMinutes(30),
                "APPROVED"
        );

        assertFalse(checkInService.checkIn(reservation));
        assertNull(checkInDAO.getCheckInByReservation(
                reservation.getReservationId()));
    }

    @Test
    void checkInSucceedsWithinAllowedTime() throws SQLException {
        Reservation reservation = createReservation(
                LocalDateTime.now().minusMinutes(1),
                "APPROVED"
        );

        assertTrue(checkInService.checkIn(reservation));

        assertEquals("CHECKED_IN", reservation.getStatus());

        assertEquals("CHECKED_IN",
                checkInDAO.getCheckInByReservation(
                        reservation.getReservationId()
                ).getAttendanceStatus());

        assertEquals("CHECKED_IN",
                getReservationStatus(reservation.getReservationId()));
    }

    @Test
    void checkInCannotBePerformedTwice() throws SQLException {
        Reservation reservation = createReservation(
                LocalDateTime.now().minusMinutes(1),
                "APPROVED"
        );

        assertTrue(checkInService.checkIn(reservation));
        assertFalse(checkInService.checkIn(reservation));

        assertEquals("CHECKED_IN",
                checkInDAO.getCheckInByReservation(
                        reservation.getReservationId()
                ).getAttendanceStatus());
    }

    @Test
    void processNoShowRejectsNonApprovedReservation() throws SQLException {
        Reservation reservation = createReservation(
                LocalDateTime.now().minusMinutes(30),
                "PENDING"
        );

        assertFalse(checkInService.processNoShow(reservation));
        assertNull(checkInDAO.getCheckInByReservation(
                reservation.getReservationId()));
    }

    @Test
    void processNoShowRejectsReservationBeforeGracePeriod()
            throws SQLException {

        Reservation reservation = createReservation(
                LocalDateTime.now().minusMinutes(1),
                "APPROVED"
        );

        assertFalse(checkInService.processNoShow(reservation));
        assertNull(checkInDAO.getCheckInByReservation(
                reservation.getReservationId()));
    }

    @Test
    void processNoShowMarksAttendanceAndCancelsReservation()
            throws SQLException {

        Reservation reservation = createReservation(
                LocalDateTime.now().minusMinutes(30),
                "APPROVED"
        );

        assertTrue(checkInService.processNoShow(reservation));

        assertEquals("CANCELLED", reservation.getStatus());

        assertEquals("NO_SHOW",
                checkInDAO.getCheckInByReservation(
                        reservation.getReservationId()
                ).getAttendanceStatus());

        assertEquals("CANCELLED",
                getReservationStatus(reservation.getReservationId()));

        assertEquals(2, receivedEvents.size());

        assertEquals(EventType.NO_SHOW,
                receivedEvents.get(0).getType());

        assertEquals(EventType.SLOT_RELEASED,
                receivedEvents.get(1).getType());
    }

    @Test
    void processNoShowsReturnsNumberOfProcessedReservations()
            throws SQLException {

        Reservation noShow = createReservation(
                LocalDateTime.now().minusMinutes(30),
                "APPROVED"
        );

        Reservation pending = createReservation(
                LocalDateTime.now().minusMinutes(30),
                "PENDING"
        );

        Reservation notLateEnough = createReservation(
                LocalDateTime.now().minusMinutes(1),
                "APPROVED"
        );

        int count = checkInService.processNoShows(
                List.of(noShow, pending, notLateEnough)
        );

        assertEquals(1, count);
        assertEquals("CANCELLED", noShow.getStatus());
        assertEquals("PENDING", pending.getStatus());
        assertEquals("APPROVED", notLateEnough.getStatus());
    }
}
