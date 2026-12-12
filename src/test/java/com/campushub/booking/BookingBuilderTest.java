
package com.campushub.booking;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class BookingBuilderTest {

    private final LocalDateTime start =
            LocalDateTime.of(2026, 12, 15, 10, 0);

    @Test
    void equipmentLoanBuilder_CreatesCorrectRequest() {
        ReservationDirector director = new ReservationDirector();
        director.setBuilder(new EquipmentLoanBuilder());

        director.constructRequest(1, 10, start);

        ReservationRequest request = director.getRequest();

        assertEquals(1, request.getUserId());
        assertEquals(10, request.getResourceId());
        assertEquals(start, request.getStartTime());
        assertEquals(start.plusHours(1), request.getEndTime());
        assertEquals("Equipment loan", request.getPurpose());
        assertFalse(request.isSafetyReviewNeeded());
        assertFalse(request.isAdminApprovalNeeded());
        assertEquals(1.0, request.getDurationHours());
    }

    @Test
    void labSessionBuilder_CreatesCorrectRequest() {
        ReservationDirector director = new ReservationDirector();
        director.setBuilder(new LabSessionBuilder());

        director.constructRequest(2, 20, start);

        ReservationRequest request = director.getRequest();

        assertEquals(2, request.getUserId());
        assertEquals(20, request.getResourceId());
        assertEquals(start.plusHours(2), request.getEndTime());
        assertEquals("Lab Session", request.getPurpose());
        assertTrue(request.isSafetyReviewNeeded());
        assertTrue(request.isAdminApprovalNeeded());
        assertEquals(2.0, request.getDurationHours());
    }

    @Test
    void studySessionBuilder_CreatesCorrectRequest() {
        ReservationDirector director = new ReservationDirector();
        director.setBuilder(new StudySessionBuilder());

        director.constructRequest(3, 30, start);

        ReservationRequest request = director.getRequest();

        assertEquals(3, request.getUserId());
        assertEquals(30, request.getResourceId());
        assertEquals(start.plusHours(1), request.getEndTime());
        assertEquals("Study Session", request.getPurpose());
        assertFalse(request.isSafetyReviewNeeded());
        assertFalse(request.isAdminApprovalNeeded());
        assertEquals(1.0, request.getDurationHours());
    }

    @Test
    void director_CreatesNewRequestWhenConstructCalledAgain() {
        ReservationDirector director = new ReservationDirector();
        director.setBuilder(new EquipmentLoanBuilder());

        director.constructRequest(1, 10, start);
        ReservationRequest firstRequest = director.getRequest();

        director.constructRequest(2, 20, start.plusDays(1));
        ReservationRequest secondRequest = director.getRequest();

        assertNotSame(firstRequest, secondRequest);
        assertEquals(2, secondRequest.getUserId());
        assertEquals(20, secondRequest.getResourceId());
        assertEquals(start.plusDays(1), secondRequest.getStartTime());
    }
}
