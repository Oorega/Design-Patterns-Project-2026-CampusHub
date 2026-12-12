
package com.campushub.waitlist;

import com.campushub.database.DatabaseInitializer;
import com.campushub.database.DatabaseConnection;
import com.campushub.database.SchemaExtensions;
import com.campushub.database.dao.WaitlistDAO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WaitlistServiceTest {

    @TempDir
    Path tempDir;

    private String previousDatabase;
    private final ReservationEventPublisher publisher =
            ReservationEventPublisher.getInstance();

    private final List<ReservationEvent> receivedEvents =
            new ArrayList<>();

    private ReservationObserver testObserver;

    private final WaitlistService waitlistService =
            new WaitlistService();

    private final WaitlistDAO waitlistDAO =
            new WaitlistDAO();

    private LocalDateTime start;
    private LocalDateTime end;

    private static final int RESOURCE_ID = 1;

    @BeforeEach
    void setUp() throws SQLException {
        previousDatabase = System.getProperty("campushub.db");

        Path testDatabase = tempDir.resolve("waitlist-test.db");

        System.setProperty(
                "campushub.db",
                testDatabase.toAbsolutePath().toString()
        );

        new DatabaseInitializer().initializeDatabase();
        SchemaExtensions.apply();

        start = LocalDateTime.now().plusDays(2);
        end = start.plusHours(2);

        createResource();

        testObserver = receivedEvents::add;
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

    @Test
    void offerNextReturnsFalseWhenWaitlistIsEmpty() throws SQLException {
        boolean result = waitlistService.offerNext(
                RESOURCE_ID, start, end
        );

        assertFalse(result);
        assertTrue(receivedEvents.isEmpty());
    }

    @Test
    void offerNextNotifiesFirstEligibleUser() throws SQLException {
        createUser(1);
        createUser(2);

        int firstEntry = addToWaitlist(1);
        int secondEntry = addToWaitlist(2);

        boolean result = waitlistService.offerNext(
                RESOURCE_ID, start, end
        );

        assertTrue(result);

        assertEquals(
                "NOTIFIED",
                getWaitlistStatus(firstEntry)
        );

        assertEquals(
                "WAITING",
                getWaitlistStatus(secondEntry)
        );

        assertEquals(1, receivedEvents.size());

        ReservationEvent event = receivedEvents.get(0);

        assertEquals(EventType.WAITLIST_OFFER, event.getType());
        assertEquals(RESOURCE_ID, event.getResourceId());
        assertEquals(1, event.getUserId());
        assertTrue(event.getMessage().contains("Room A"));
    }

    @Test
    void offerNextSkipsUserWithoutRequiredPrerequisite()
            throws SQLException {

        createUser(1);
        createUser(2);

        int prerequisiteId = createPrerequisite("Safety Training");

        addPrerequisiteToResource(prerequisiteId);

        int firstEntry = addToWaitlist(1);
        int secondEntry = addToWaitlist(2);

        assignPrerequisite(
                2,
                prerequisiteId,
                LocalDate.now().minusDays(5),
                null,
                "COMPLETED"
        );

        boolean result = waitlistService.offerNext(
                RESOURCE_ID, start, end
        );

        assertTrue(result);

        assertEquals("WAITING", getWaitlistStatus(firstEntry));
        assertEquals("NOTIFIED", getWaitlistStatus(secondEntry));

        assertEquals(1, receivedEvents.size());
        assertEquals(2, receivedEvents.get(0).getUserId());
    }

    @Test
    void offerNextSkipsUserWithExpiredPrerequisite()
            throws SQLException {

        createUser(1);
        createUser(2);

        int prerequisiteId = createPrerequisite("Lab Training");

        addPrerequisiteToResource(prerequisiteId);

        int firstEntry = addToWaitlist(1);
        int secondEntry = addToWaitlist(2);

        assignPrerequisite(
                1,
                prerequisiteId,
                LocalDate.now().minusMonths(2),
                LocalDate.now().minusDays(1),
                "COMPLETED"
        );

        assignPrerequisite(
                2,
                prerequisiteId,
                LocalDate.now().minusDays(5),
                LocalDate.now().plusDays(30),
                "COMPLETED"
        );

        boolean result = waitlistService.offerNext(
                RESOURCE_ID, start, end
        );

        assertTrue(result);

        assertEquals("WAITING", getWaitlistStatus(firstEntry));
        assertEquals("NOTIFIED", getWaitlistStatus(secondEntry));

        assertEquals(2, receivedEvents.get(0).getUserId());
    }

    @Test
    void offerNextReturnsFalseWhenUserHasPendingPrerequisite()
            throws SQLException {

        createUser(1);

        int prerequisiteId = createPrerequisite("Equipment Training");

        addPrerequisiteToResource(prerequisiteId);
        addToWaitlist(1);

        assignPrerequisite(
                1,
                prerequisiteId,
                LocalDate.now(),
                null,
                "PENDING"
        );

        boolean result = waitlistService.offerNext(
                RESOURCE_ID, start, end
        );

        assertFalse(result);
        assertTrue(receivedEvents.isEmpty());
    }

    @Test
    void offerNextRequiresAllResourcePrerequisites()
            throws SQLException {

        createUser(1);

        int firstPrerequisite =
                createPrerequisite("First Training");

        int secondPrerequisite =
                createPrerequisite("Second Training");

        addPrerequisiteToResource(firstPrerequisite);
        addPrerequisiteToResource(secondPrerequisite);

        int entryId = addToWaitlist(1);

        // User completed only the first prerequisite.
        assignPrerequisite(
                1,
                firstPrerequisite,
                LocalDate.now(),
                null,
                "COMPLETED"
        );

        boolean result = waitlistService.offerNext(
                RESOURCE_ID, start, end
        );

        assertFalse(result);
        assertEquals("WAITING", getWaitlistStatus(entryId));
        assertTrue(receivedEvents.isEmpty());
    }

    private void createUser(int userId) throws SQLException {
        String sql = """
                INSERT INTO users
                (user_id, name, email, password_hash, user_type, account_status)
                VALUES (?, ?, ?, ?, 'STUDENT', 'ACTIVE')
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setString(2, "Test User " + userId);
            statement.setString(3, "user" + userId + "@test.com");
            statement.setString(4, "test_hash");

            statement.executeUpdate();
        }
    }

    private void createResource() throws SQLException {
        String sql = """
                INSERT INTO resources
                (resource_id, name, resource_type, building_id)
                VALUES (?, 'Room A', 'ROOM', NULL)
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, RESOURCE_ID);
            statement.executeUpdate();
        }
    }

    private int createPrerequisite(String name) throws SQLException {
        String sql = """
                INSERT INTO prerequisites
                (prerequisite_name, description)
                VALUES (?, 'Test prerequisite')
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, PreparedStatement.RETURN_GENERATED_KEYS
             )) {

            statement.setString(1, name);
            statement.executeUpdate();

            try (ResultSet result = statement.getGeneratedKeys()) {
                assertTrue(result.next());
                return result.getInt(1);
            }
        }
    }

    private void addPrerequisiteToResource(int prerequisiteId)
            throws SQLException {

        String sql = """
                INSERT INTO resource_prerequisites
                (resource_id, prerequisite_id)
                VALUES (?, ?)
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, RESOURCE_ID);
            statement.setInt(2, prerequisiteId);
            statement.executeUpdate();
        }
    }

    private void assignPrerequisite(
            int userId,
            int prerequisiteId,
            LocalDate completionDate,
            LocalDate expiryDate,
            String status
    ) throws SQLException {

        String sql = """
                INSERT INTO user_prerequisites
                (user_id, prerequisite_id, completion_date, expiry_date, status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setInt(2, prerequisiteId);
            statement.setString(3, completionDate.toString());

            statement.setString(
                    4,
                    expiryDate == null ? null : expiryDate.toString()
            );

            statement.setString(5, status);
            statement.executeUpdate();
        }
    }

    private int addToWaitlist(int userId) throws SQLException {
        return waitlistDAO.joinWaitlist(
                userId, RESOURCE_ID, start, end
        );
    }

    private String getWaitlistStatus(int waitlistId) throws SQLException {
        String sql = """
                SELECT status FROM waitlists
                WHERE waitlist_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, waitlistId);

            try (ResultSet result = statement.executeQuery()) {
                assertTrue(result.next());
                return result.getString("status");
            }
        }
    }
}
