
package com.campushub.presentation.viewmodel;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ViewModelLogicTest {

    private ApprovalItem createApproval() {
        return new ApprovalItem(
                "A1", "R1", "Sara", "U1", Role.STUDENT, "sara@example.com",
                "Study Room 1", ResourceType.STUDY_ROOM, "Building A",
                LocalDate.of(2026, 12, 15),
                LocalTime.of(10, 0), LocalTime.of(12, 0),
                "Study", 3, false, true, 1, 2, "Manager Review",
                ApprovalState.values()[0],
                LocalDateTime.of(2026, 12, 11, 9, 0),
                List.of("Submitted")
        );
    }

    private ReservationItem createReservation() {
        return new ReservationItem(
                "R1", "U1", "Sara", "RES1", "Study Room 1",
                ResourceType.STUDY_ROOM,
                LocalDate.now().plusDays(1),
                LocalTime.of(10, 0), LocalTime.of(12, 0),
                "Study", 3, "Bring laptop",
                ReservationStatus.values()[0],
                null, false, null
        );
    }

    private UserItem createUser() {
        return new UserItem(
                "U1", "2024001", "Sara Mohsen",
                "sara@example.com", "01000000000",
                Role.STUDENT, UserStatus.values()[0],
                List.of(
                        new TrainingRecord("Lab Safety", true, "Valid"),
                        new TrainingRecord("First Aid", false, "Expired")
                )
        );
    }

    // ApprovalItem tests

    @Test
    void approvalTimeRangeFormatsStartAndEnd() {
        assertEquals("10:00 – 12:00", createApproval().timeRange());
    }

    @Test
    void approvalStageLabelContainsStageInformation() {
        assertTrue(createApproval().stageLabel().startsWith("Stage 1 of 2"));
        assertTrue(createApproval().stageLabel().endsWith("Manager Review"));
    }

    @Test
    void withDecisionChangesStateAndAddsHistory() {
        ApprovalItem original = createApproval();

        assertTrue(ApprovalState.values().length > 1,
                "ApprovalState should contain more than one value");

        ApprovalState newState = ApprovalState.values()[1];

        ApprovalItem updated = original.withDecision(newState, "Approved by manager");

        assertEquals(newState, updated.state());
        assertEquals(List.of("Submitted", "Approved by manager"), updated.history());
        assertEquals(ApprovalState.values()[0], original.state());
        assertEquals("A1", updated.id());
        assertNotSame(original, updated);
    }

    @Test
    void withDecisionDoesNotChangeOriginalHistory() {
        ApprovalItem original = createApproval();

        original.withDecision(ApprovalState.values()[0], "Decision made");

        assertEquals(List.of("Submitted"), original.history());
    }

    @Test
    void withDecisionReturnsUnmodifiableHistory() {
        ApprovalItem updated = createApproval()
                .withDecision(ApprovalState.values()[0], "Reviewed");

        assertThrows(UnsupportedOperationException.class,
                () -> updated.history().add("Another entry"));
    }

    // ReservationItem tests

    @Test
    void reservationTimeRangeFormatsStartAndEnd() {
        assertEquals("10:00 – 12:00", createReservation().timeRange());
    }

    @Test
    void reservationIsCheckedInOnlyWhenCheckInTimeExists() {
        ReservationItem reservation = createReservation();

        assertFalse(reservation.isCheckedIn());
        assertTrue(reservation.withCheckIn(LocalTime.of(10, 5)).isCheckedIn());
    }

    @Test
    void reservationIsPastWhenDateIsBeforeToday() {
        ReservationItem past = createReservation()
                .withSchedule(LocalDate.now().minusDays(1),
                        LocalTime.of(10, 0), LocalTime.of(12, 0), "Past");

        ReservationItem today = createReservation()
                .withSchedule(LocalDate.now(),
                        LocalTime.of(10, 0), LocalTime.of(12, 0), "Today");

        assertTrue(past.isPast());
        assertFalse(today.isPast());
    }

    @Test
    void withStatusChangesOnlyStatus() {
        ReservationItem original = createReservation();

        ReservationStatus newStatus = ReservationStatus.values().length > 1
                ? ReservationStatus.values()[1]
                : ReservationStatus.values()[0];

        ReservationItem updated = original.withStatus(newStatus);

        assertEquals(newStatus, updated.status());
        assertEquals(original.id(), updated.id());
        assertEquals(original.purpose(), updated.purpose());
        assertEquals(original.approverNote(), updated.approverNote());
    }

    @Test
    void withStatusAndNoteChangesStatusAndApproverNote() {
        ReservationItem updated = createReservation()
                .withStatus(ReservationStatus.values()[0], "Reviewed");

        assertEquals("Reviewed", updated.approverNote());
    }

    @Test
    void withCheckInSetsTimeAndClearsNoShow() {
        ReservationItem updated = createReservation()
                .withCheckIn(LocalTime.of(10, 5));

        assertEquals(LocalTime.of(10, 5), updated.checkInTime());
        assertFalse(updated.noShow());
    }

    @Test
    void withNoShowSetsExpiredAndClearsCheckIn() {
        ReservationItem updated = createReservation()
                .withCheckIn(LocalTime.of(10, 5))
                .withNoShow();

        assertEquals(ReservationStatus.EXPIRED, updated.status());
        assertNull(updated.checkInTime());
        assertTrue(updated.noShow());
    }

    @Test
    void withScheduleChangesScheduleAndPurpose() {
        LocalDate newDate = LocalDate.now().plusDays(5);
        LocalTime newStart = LocalTime.of(14, 0);
        LocalTime newEnd = LocalTime.of(16, 0);

        ReservationItem updated = createReservation()
                .withSchedule(newDate, newStart, newEnd, "Group project");

        assertEquals(newDate, updated.date());
        assertEquals(newStart, updated.start());
        assertEquals(newEnd, updated.end());
        assertEquals("Group project", updated.purpose());
    }

    // UserItem tests

    @Test
    void initialsUsesFirstAndLastName() {
        assertEquals("SM", createUser().initials());
    }

    @Test
    void initialsRemovesDoctorPrefix() {
        UserItem doctor = new UserItem(
                "U2", "2024002", "Dr. Ahmed Ali",
                "ahmed@example.com", "01000000001",
                Role.FACULTY, UserStatus.values()[0], List.of()
        );

        assertEquals("AA", doctor.initials());
    }

    @Test
    void initialsForSingleNameUsesOneLetter() {
        UserItem user = new UserItem(
                "U3", "2024003", "Mona",
                "mona@example.com", "01000000002",
                Role.STUDENT, UserStatus.values()[0], List.of()
        );

        assertEquals("M", user.initials());
    }

    @Test
    void hasValidTrainingChecksNameIgnoringCase() {
        UserItem user = createUser();

        assertTrue(user.hasValidTraining("lab safety"));
        assertFalse(user.hasValidTraining("first aid"));
        assertFalse(user.hasValidTraining("Fire Safety"));
    }

    @Test
    void withStatusChangesOnlyUserStatus() {
        UserItem original = createUser();

        UserStatus newStatus = UserStatus.values().length > 1
                ? UserStatus.values()[1]
                : UserStatus.values()[0];

        UserItem updated = original.withStatus(newStatus);

        assertEquals(newStatus, updated.status());
        assertEquals(original.name(), updated.name());
        assertEquals(original.email(), updated.email());
        assertEquals(original.trainings(), updated.trainings());
    }

    @Test
    void withProfileChangesNameEmailAndPhone() {
        UserItem updated = createUser()
                .withProfile("Sara Ali", "new@example.com", "01111111111");

        assertEquals("Sara Ali", updated.name());
        assertEquals("new@example.com", updated.email());
        assertEquals("01111111111", updated.phone());
        assertEquals("U1", updated.id());
        assertEquals(Role.STUDENT, updated.role());
    }

    // WaitlistItem tests

    @Test
    void waitlistSlotLabelContainsDateAndTime() {
        WaitlistItem item = createWaitlistItem();

        String expected = com.campushub.presentation.util.Formats.date(item.date())
                + " " + "\u00B7" + " "
                + com.campushub.presentation.util.Formats.range(item.start(), item.end());

        assertEquals(expected, item.slotLabel());
    }

    @Test
    void withJoinedIncreasesQueueAndSetsPosition() {
        WaitlistItem original = createWaitlistItem();

        WaitlistItem updated = original.withJoined(true);

        assertTrue(updated.joined());
        assertEquals(original.queueSize() + 1, updated.queueSize());
        assertEquals(updated.queueSize(), updated.position());
    }

    @Test
    void withJoinedFalseDecreasesQueueAndResetsPosition() {
        WaitlistItem original = createWaitlistItem();

        WaitlistItem updated = original.withJoined(false);

        assertFalse(updated.joined());
        assertEquals(2, updated.queueSize());
        assertEquals(0, updated.position());
    }

    @Test
    void withJoinedDoesNotMakeQueueNegative() {
        WaitlistItem emptyQueue = new WaitlistItem(
                "W2", "RES1", "Study Room 1", ResourceType.STUDY_ROOM,
                LocalDate.now(), LocalTime.of(10, 0), LocalTime.of(12, 0),
                true, 1, 0, false
        );

        WaitlistItem updated = emptyQueue.withJoined(false);

        assertEquals(0, updated.queueSize());
        assertEquals(0, updated.position());
    }

    @Test
    void withJoinedKeepsSlotAvailableOnlyWhenJoining() {
        WaitlistItem original = createWaitlistItem();

        assertTrue(original.withJoined(true).slotAvailable());
        assertFalse(original.withJoined(false).slotAvailable());
    }

    @Test
    void withSlotAvailableChangesOnlyAvailability() {
        WaitlistItem original = createWaitlistItem();

        WaitlistItem updated = original.withSlotAvailable(true);

        assertTrue(updated.slotAvailable());
        assertEquals(original.joined(), updated.joined());
        assertEquals(original.position(), updated.position());
        assertEquals(original.queueSize(), updated.queueSize());
    }

    private WaitlistItem createWaitlistItem() {
        return new WaitlistItem(
                "W1", "RES1", "Study Room 1", ResourceType.STUDY_ROOM,
                LocalDate.of(2026, 12, 15),
                LocalTime.of(10, 0), LocalTime.of(12, 0),
                true, 3, 3, true
        );
    }

    // Role tests

    @Test
    void roleLabelsAreCorrect() {
        assertEquals("Student", Role.STUDENT.label());
        assertEquals("Teaching Assistant", Role.TEACHING_ASSISTANT.label());
        assertEquals("Faculty", Role.FACULTY.label());
        assertEquals("Staff", Role.STAFF.label());
        assertEquals("Administrator", Role.ADMINISTRATOR.label());
    }

    @Test
    void roleMaximumBookingHoursAreCorrect() {
        assertEquals(2, Role.STUDENT.maxHours());
        assertEquals(3, Role.TEACHING_ASSISTANT.maxHours());
        assertEquals(6, Role.FACULTY.maxHours());
        assertEquals(4, Role.STAFF.maxHours());
        assertEquals(0, Role.ADMINISTRATOR.maxHours());
    }

    @Test
    void roleMaximumActiveBookingsAreCorrect() {
        assertEquals(3, Role.STUDENT.maxActive());
        assertEquals(5, Role.TEACHING_ASSISTANT.maxActive());
        assertEquals(10, Role.FACULTY.maxActive());
        assertEquals(8, Role.STAFF.maxActive());
        assertEquals(0, Role.ADMINISTRATOR.maxActive());
    }

    @Test
    void onlyStaffAndAdministratorAreManagers() {
        assertFalse(Role.STUDENT.isManager());
        assertFalse(Role.TEACHING_ASSISTANT.isManager());
        assertFalse(Role.FACULTY.isManager());
        assertTrue(Role.STAFF.isManager());
        assertTrue(Role.ADMINISTRATOR.isManager());
    }

    @Test
    void onlyAdministratorIsAdmin() {
        for (Role role : Role.values()) {
            assertEquals(role == Role.ADMINISTRATOR, role.isAdmin());
        }
    }

    @Test
    void roleToStringReturnsLabel() {
        for (Role role : Role.values()) {
            assertEquals(role.label(), role.toString());
        }
    }

    @Test
    void everyRoleHasBookingLimitDescription() {
        for (Role role : Role.values()) {
            assertNotNull(role.bookingLimit());
            assertFalse(role.bookingLimit().isBlank());
        }
    }

    @Test
    void roleBadgeKindsAreCorrect() {
        assertEquals(com.campushub.presentation.components.BadgeKind.NEUTRAL,
                Role.STUDENT.kind());
        assertEquals(com.campushub.presentation.components.BadgeKind.NEUTRAL,
                Role.TEACHING_ASSISTANT.kind());
        assertEquals(com.campushub.presentation.components.BadgeKind.SUCCESS,
                Role.FACULTY.kind());
        assertEquals(com.campushub.presentation.components.BadgeKind.INFO,
                Role.STAFF.kind());
        assertEquals(com.campushub.presentation.components.BadgeKind.PRIMARY,
                Role.ADMINISTRATOR.kind());
    }
}
