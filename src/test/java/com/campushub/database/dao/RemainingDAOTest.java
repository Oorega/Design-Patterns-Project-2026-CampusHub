
package com.campushub.database.dao;

import com.campushub.database.DatabaseConnection;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RemainingDAOTest extends DatabaseTestBase {

    @Test
    void testRemainingDAOs() throws SQLException {

        UserDAO userDAO = new UserDAO();
        BuildingDAO buildingDAO = new BuildingDAO();
        RoomDAO roomDAO = new RoomDAO();
        ReservationDAO reservationDAO = new ReservationDAO();

        WaitlistDAO waitlistDAO = new WaitlistDAO();
        CheckInDAO checkInDAO = new CheckInDAO();
        ReportDAO reportDAO = new ReportDAO();

        PrerequisiteDAO prerequisiteDAO = new PrerequisiteDAO();
        UserPrerequisiteDAO userPrerequisiteDAO =
                new UserPrerequisiteDAO();

        ReservationResourceDAO reservationResourceDAO =
                new ReservationResourceDAO();

        String suffix = String.valueOf(System.currentTimeMillis());

        int userId = -1;
        int buildingId = -1;
        int roomId = -1;
        int prerequisiteId = -1;

        int firstReservationId = -1;
        int secondReservationId = -1;
        int thirdReservationId = -1;

        int firstWaitlistId = -1;
        int secondWaitlistId = -1;

        int firstCheckInId = -1;
        int secondCheckInId = -1;

        try {
            // Create test user
            userId = userDAO.addUser(
                    "Test User",
                    "remaining_" + suffix + "@example.com",
                    "REM_" + suffix,
                    "01000000000",
                    "test_hash",
                    "STUDENT"
            );

            // Create test building and room
            buildingId = buildingDAO.addBuilding(
                    "Remaining Building " + suffix,
                    "Test Location",
                    "University",
                    LocalTime.of(8, 0),
                    LocalTime.of(20, 0)
            );

            roomId = roomDAO.addRoom(
                    "Remaining Room " + suffix,
                    buildingId,
                    "STUDY_ROOM",
                    1,
                    15,
                    "Test room",
                    true
            );

            assertTrue(userId > 0);
            assertTrue(buildingId > 0);
            assertTrue(roomId > 0);


            // -----------------------------------------
            // PrerequisiteDAO and UserPrerequisiteDAO
            prerequisiteId = prerequisiteDAO.addPrerequisite(
                    "Test Training " + suffix,
                    "Test prerequisite description"
            );

            assertTrue(prerequisiteId > 0);

            assertNotNull(
                    prerequisiteDAO.getPrerequisiteById(prerequisiteId)
            );

            assertNotNull(
                    prerequisiteDAO.getPrerequisiteByName(
                            "Test Training " + suffix
                    )
            );

            assertFalse(prerequisiteDAO.getAllPrerequisites().isEmpty());

            // Assign a completed prerequisite to the user
            assertTrue(
                    userPrerequisiteDAO.assignPrerequisite(
                            userId,
                            prerequisiteId,
                            LocalDate.now(),
                            LocalDate.now().plusYears(1),
                            "COMPLETED"
                    )
            );

            assertTrue(
                    userPrerequisiteDAO.hasValidPrerequisite(
                            userId, prerequisiteId
                    )
            );

            assertEquals(
                    1,
                    userPrerequisiteDAO.getPrerequisitesByUser(userId).size()
            );

            assertEquals(
                    1,
                    userPrerequisiteDAO
                            .getUsersByPrerequisite(prerequisiteId).size()
            );

            // Update the user's prerequisite
            assertTrue(
                    userPrerequisiteDAO.updateUserPrerequisite(
                            userId,
                            prerequisiteId,
                            LocalDate.now(),
                            LocalDate.now().plusYears(1),
                            "PENDING"
                    )
            );

            assertFalse(
                    userPrerequisiteDAO.hasValidPrerequisite(
                            userId, prerequisiteId
                    )
            );

            // Restore completed status
            assertTrue(
                    userPrerequisiteDAO.updateUserPrerequisite(
                            userId,
                            prerequisiteId,
                            LocalDate.now(),
                            LocalDate.now().plusYears(1),
                            "COMPLETED"
                    )
            );

            assertTrue(
                    prerequisiteDAO.updatePrerequisite(
                            prerequisiteId,
                            "Updated Training " + suffix,
                            "Updated description"
                    )
            );

            // -----------------------------------------
            // Create reservations
            LocalDateTime start =
                    LocalDateTime.of(2031, 6, 15, 10, 0);

            LocalDateTime end =
                    LocalDateTime.of(2031, 6, 15, 12, 0);

            firstReservationId = reservationDAO.addReservation(
                    userId,
                    start,
                    end,
                    "Check-in test reservation",
                    "APPROVED"
            );

            secondReservationId = reservationDAO.addReservation(
                    userId,
                    start.plusDays(1),
                    end.plusDays(1),
                    "No-show test reservation",
                    "APPROVED"
            );

            thirdReservationId = reservationDAO.addReservation(
                    userId,
                    start.plusDays(2),
                    end.plusDays(2),
                    "Cancellation test reservation",
                    "CANCELLED"
            );

            assertTrue(firstReservationId > 0);
            assertTrue(secondReservationId > 0);
            assertTrue(thirdReservationId > 0);

            // Associate reservations with the test room
            assertTrue(
                    reservationResourceDAO.addResourceToReservation(
                            firstReservationId, roomId
                    )
            );

            assertTrue(
                    reservationResourceDAO.addResourceToReservation(
                            secondReservationId, roomId
                    )
            );

            assertTrue(
                    reservationResourceDAO.addResourceToReservation(
                            thirdReservationId, roomId
                    )
            );

            // -----------------------------------------
            // WaitlistDAO
            firstWaitlistId = waitlistDAO.joinWaitlist(
                    userId, roomId, start, end
            );

            secondWaitlistId = waitlistDAO.joinWaitlist(
                    userId, roomId, start, end
            );

            assertTrue(firstWaitlistId > 0);
            assertTrue(secondWaitlistId > 0);

            assertNotNull(
                    waitlistDAO.getWaitlistEntryById(firstWaitlistId)
            );

            assertTrue(
                    waitlistDAO.getWaitlistByResource(roomId).size() >= 2
            );

            assertTrue(
                    waitlistDAO.getWaitlistByUser(userId).size() >= 2
            );

            assertEquals(
                    2,
                    waitlistDAO.getWaitlistByResourceAndTime(
                            roomId, start, end
                    ).size()
            );

            assertNotNull(
                    waitlistDAO.getNextWaitingUser(roomId, start, end)
            );

            // Update the first entry's status
            assertTrue(
                    waitlistDAO.updateWaitlistStatus(
                            firstWaitlistId, "NOTIFIED"
                    )
            );

            // Cancel the second entry
            assertTrue(
                    waitlistDAO.cancelWaitlistEntry(secondWaitlistId)
            );

            // No entries should remain in WAITING status
            assertTrue(
                    waitlistDAO.getWaitlistByResourceAndTime(
                            roomId, start, end
                    ).isEmpty()
            );

            // -----------------------------------------
            // CheckInDAO
            firstCheckInId =
                    checkInDAO.createCheckInRecord(firstReservationId);

            secondCheckInId =
                    checkInDAO.createCheckInRecord(secondReservationId);

            assertTrue(firstCheckInId > 0);
            assertTrue(secondCheckInId > 0);

            assertNotNull(checkInDAO.getCheckInById(firstCheckInId));

            assertNotNull(
                    checkInDAO.getCheckInByReservation(firstReservationId)
            );

            assertTrue(
                    checkInDAO.getCheckInsByStatus("PENDING").size() >= 2
            );

            assertTrue(checkInDAO.checkIn(firstReservationId));

            assertNotNull(
                    checkInDAO.getCheckInByReservation(firstReservationId)
            );

            assertTrue(
                    checkInDAO.getCheckInsByStatus("CHECKED_IN").size() >= 1
            );

            assertTrue(checkInDAO.markNoShow(secondReservationId));

            assertTrue(
                    checkInDAO.getCheckInsByStatus("NO_SHOW").size() >= 1
            );

            assertFalse(checkInDAO.checkIn(firstReservationId));
            assertFalse(checkInDAO.markNoShow(secondReservationId));

            assertFalse(checkInDAO.getAllCheckIns().isEmpty());

            // -----------------------------------------
            // ReportDAO
            String reportStart = "2031-06-15T00:00:00";
            String reportEnd = "2031-06-18T00:00:00";

            List<Map<String, Object>> reservationReport =
                    reportDAO.getReservationReport(
                            reportStart, reportEnd
                    );

            Map<String, Integer> statusCounts =
                    reportDAO.getReservationCountsByStatus();

            List<Map<String, Object>> utilization =
                    reportDAO.getResourceUtilization();

            List<Map<String, Object>> cancellations =
                    reportDAO.getFrequentCancellations();

            List<Map<String, Object>> dailyCounts =
                    reportDAO.getDailyReservationCounts(
                            reportStart, reportEnd
                    );

            // Make final copies of IDs for use inside lambdas
            int testReservationId = firstReservationId;
            int testRoomId = roomId;
            int testUserId = userId;

            // Reservation report
            assertTrue(
                    reservationReport.stream().anyMatch(
                            row -> row.get("reservationId")
                                    .equals(testReservationId)
                    )
            );

            // Reservation counts by status
            assertTrue(statusCounts.containsKey("APPROVED"));
            assertTrue(statusCounts.containsKey("CANCELLED"));

            // Resource utilization
            assertTrue(
                    utilization.stream().anyMatch(
                            row -> row.get("resourceId")
                                    .equals(testRoomId)
                    )
            );

            // Frequent cancellations
            assertTrue(
                    cancellations.stream().anyMatch(
                            row -> row.get("userId")
                                    .equals(testUserId)
                    )
            );

            // Daily reservation counts
            assertTrue(
                    dailyCounts.stream().anyMatch(
                            row -> row.get("date").equals("2031-06-15")
                    )
            );

        } finally {

            // Remove waitlist records
            deleteTestRecord(
                    "waitlists", "waitlist_id", firstWaitlistId
            );

            deleteTestRecord(
                    "waitlists", "waitlist_id", secondWaitlistId
            );

            // Remove check-in records
            deleteTestRecord(
                    "check_ins", "check_in_id", firstCheckInId
            );

            deleteTestRecord(
                    "check_ins", "check_in_id", secondCheckInId
            );

            // Remove user prerequisite relationship
            if (userId > 0 && prerequisiteId > 0) {
                userPrerequisiteDAO.removePrerequisite(
                        userId, prerequisiteId
                );
            }

            // Remove reservation-resource relationships
            if (roomId > 0) {

                if (firstReservationId > 0) {
                    reservationResourceDAO.removeResourceFromReservation(
                            firstReservationId, roomId
                    );
                }

                if (secondReservationId > 0) {
                    reservationResourceDAO.removeResourceFromReservation(
                            secondReservationId, roomId
                    );
                }

                if (thirdReservationId > 0) {
                    reservationResourceDAO.removeResourceFromReservation(
                            thirdReservationId, roomId
                    );
                }
            }

            // Delete reservations
            if (firstReservationId > 0) {
                reservationDAO.deleteReservation(firstReservationId);
            }

            if (secondReservationId > 0) {
                reservationDAO.deleteReservation(secondReservationId);
            }

            if (thirdReservationId > 0) {
                reservationDAO.deleteReservation(thirdReservationId);
            }

            // Delete prerequisite
            if (prerequisiteId > 0) {
                prerequisiteDAO.deletePrerequisite(prerequisiteId);
            }

            // Delete room, building and user
            if (roomId > 0) {
                roomDAO.deleteRoom(roomId);
            }

            if (buildingId > 0) {
                buildingDAO.deleteBuilding(buildingId);
            }

            if (userId > 0) {
                userDAO.deleteUser(userId);
            }
        }
    }

    // Delete records from tables whose DAOs do not currently provide deletion methods.
    private void deleteTestRecord(
            String tableName, String idColumn, int id
    ) throws SQLException {

        if (id <= 0) {
            return;
        }

        String sql = "DELETE FROM " + tableName
                + " WHERE " + idColumn + " = ?";

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }
}
