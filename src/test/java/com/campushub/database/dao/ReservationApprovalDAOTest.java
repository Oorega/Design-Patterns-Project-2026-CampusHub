
package com.campushub.database.dao;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class ReservationApprovalDAOTest extends DatabaseTestBase {

    @Test
    void testReservationAndApprovalDAOs() throws SQLException {

        UserDAO userDAO = new UserDAO();
        BuildingDAO buildingDAO = new BuildingDAO();
        RoomDAO roomDAO = new RoomDAO();

        ReservationDAO reservationDAO = new ReservationDAO();
        ReservationResourceDAO reservationResourceDAO =
                new ReservationResourceDAO();

        ApprovalRequestDAO approvalDAO = new ApprovalRequestDAO();
        ApprovalStepDAO approvalStepDAO = new ApprovalStepDAO();

        String suffix = String.valueOf(System.currentTimeMillis());

        int userId = -1;
        int buildingId = -1;
        int roomId = -1;
        int reservationId = -1;
        int secondReservationId = -1;
        int approvalId = -1;

        try {
            // Create test user
            userId = userDAO.addUser(
                    "Test User",
                    "reservation_" + suffix + "@example.com",
                    "RES_" + suffix,
                    "01000000000",
                    "test_hash",
                    "STUDENT"
            );

            // Create test building and room
            buildingId = buildingDAO.addBuilding(
                    "Reservation Building " + suffix,
                    "Test Location",
                    "University",
                    LocalTime.of(8, 0),
                    LocalTime.of(20, 0)
            );

            roomId = roomDAO.addRoom(
                    "Reservation Room " + suffix,
                    buildingId,
                    "STUDY_ROOM",
                    2,
                    20,
                    "Test room",
                    true
            );

            assertTrue(userId > 0);
            assertTrue(buildingId > 0);
            assertTrue(roomId > 0);

            // Create two reservations with overlapping times
            LocalDateTime start =
                    LocalDateTime.of(2031, 5, 10, 10, 0);
            LocalDateTime end =
                    LocalDateTime.of(2031, 5, 10, 12, 0);

            reservationId = reservationDAO.addReservation(
                    userId,
                    start,
                    end,
                    "First test reservation",
                    "PENDING"
            );

            secondReservationId = reservationDAO.addReservation(
                    userId,
                    start.plusMinutes(30),
                    end.plusMinutes(30),
                    "Second test reservation",
                    "APPROVED"
            );

            assertTrue(reservationId > 0);
            assertTrue(secondReservationId > 0);

            // Test reservation retrieval
            assertNotNull(
                    reservationDAO.getReservationById(reservationId)
            );

            assertEquals(
                    2,
                    reservationDAO.getReservationsByUser(userId).size()
            );

            assertFalse(reservationDAO.getAllReservations().isEmpty());

            assertFalse(
                    reservationDAO.getReservationsByStatus("PENDING")
                            .isEmpty()
            );

            // Test reservation-resource relationships
            assertTrue(
                    reservationResourceDAO.addResourceToReservation(
                            reservationId, roomId
                    )
            );

            assertTrue(
                    reservationResourceDAO.addResourceToReservation(
                            secondReservationId, roomId
                    )
            );

            assertEquals(
                    1,
                    reservationResourceDAO
                            .getResourcesByReservation(reservationId).size()
            );

            assertTrue(
                    reservationResourceDAO
                            .getReservationIdsByResource(roomId)
                            .contains(reservationId)
            );

            assertTrue(
                    reservationDAO.getReservationsByResource(roomId).size()
                            >= 2
            );

            // Test overlapping reservation detection
            assertTrue(
                    reservationDAO.hasOverlappingReservation(
                            roomId,
                            start.plusMinutes(15),
                            end
                    )
            );

            assertFalse(
                    reservationDAO.hasOverlappingReservation(
                            roomId,
                            end.plusHours(1),
                            end.plusHours(2)
                    )
            );

            // Test reservation updates
            assertTrue(
                    reservationDAO.updateReservation(
                            reservationId,
                            start.plusHours(1),
                            end.plusHours(1),
                            "Updated reservation purpose"
                    )
            );

            assertTrue(
                    reservationDAO.updateReservationStatus(
                            reservationId, "PENDING"
                    )
            );

            // Create approval request
            approvalId =
                    approvalDAO.createApprovalRequest(reservationId);

            assertTrue(approvalId > 0);

            // Store the ID in an effectively final variable for lambdas
            int testApprovalId = approvalId;

            assertNotNull(approvalDAO.getApprovalById(approvalId));

            assertNotNull(
                    approvalDAO.getApprovalByReservation(reservationId)
            );

            assertTrue(
                    approvalDAO.getAllApprovalRequests().stream()
                            .anyMatch(a ->
                                    a.getApprovalId() == testApprovalId)
            );

            assertTrue(
                    approvalDAO.getPendingApprovals().stream()
                            .anyMatch(a ->
                                    a.getApprovalId() == testApprovalId)
            );

            // Create approval steps
            int firstStepId = approvalStepDAO.addApprovalStep(
                    approvalId, 1, userId
            );

            int secondStepId = approvalStepDAO.addApprovalStep(
                    approvalId, 2, null
            );

            assertTrue(firstStepId > 0);
            assertTrue(secondStepId > 0);

            assertNotNull(approvalStepDAO.getStepById(firstStepId));

            assertEquals(
                    2,
                    approvalStepDAO.getStepsByApproval(approvalId).size()
            );

            assertEquals(
                    firstStepId,
                    approvalStepDAO.getCurrentPendingStep(approvalId)
                            .getStepId()
            );

            assertTrue(
                    approvalStepDAO.getStepsByApprover(userId).stream()
                            .anyMatch(s -> s.getStepId() == firstStepId)
            );

            // Approve the first step
            assertTrue(approvalStepDAO.approveStep(firstStepId));

            assertEquals(
                    secondStepId,
                    approvalStepDAO.getCurrentPendingStep(approvalId)
                            .getStepId()
            );

            // Assign an approver to the second step and approve it
            assertTrue(
                    approvalStepDAO.assignApprover(secondStepId, userId)
            );

            assertTrue(approvalStepDAO.approveStep(secondStepId));

            assertNull(
                    approvalStepDAO.getCurrentPendingStep(approvalId)
            );

            // Update the overall approval request
            assertTrue(
                    approvalDAO.updateApprovalStatus(
                            approvalId, "APPROVED"
                    )
            );

            assertEquals(
                    "APPROVED",
                    approvalDAO.getApprovalById(approvalId).getStatus()
            );

            // Test cancellation and overlap detection again
            assertTrue(reservationDAO.cancelReservation(reservationId));

            // The second reservation still overlaps
            assertTrue(
                    reservationDAO.hasOverlappingReservation(
                            roomId, start, end
                    )
            );

            assertTrue(
                    reservationDAO.cancelReservation(secondReservationId)
            );

            // Neither reservation should now count as an overlap
            assertFalse(
                    reservationDAO.hasOverlappingReservation(
                            roomId, start, end
                    )
            );

            // Test removing a resource from a reservation
            assertTrue(
                    reservationResourceDAO.removeResourceFromReservation(
                            reservationId, roomId
                    )
            );

        } finally {
            // Clean up test data
            if (approvalId > 0) {
                approvalDAO.deleteApprovalRequest(approvalId);
            }

            if (reservationId > 0 && roomId > 0) {
                reservationResourceDAO.removeResourceFromReservation(
                        reservationId, roomId
                );
            }

            if (secondReservationId > 0 && roomId > 0) {
                reservationResourceDAO.removeResourceFromReservation(
                        secondReservationId, roomId
                );
            }

            if (reservationId > 0) {
                reservationDAO.deleteReservation(reservationId);
            }

            if (secondReservationId > 0) {
                reservationDAO.deleteReservation(secondReservationId);
            }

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
}
