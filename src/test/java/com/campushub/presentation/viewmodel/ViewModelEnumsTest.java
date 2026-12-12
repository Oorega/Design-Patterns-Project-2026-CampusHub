
package com.campushub.presentation.viewmodel;

import com.campushub.presentation.components.BadgeKind;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ViewModelEnumsTest {

    // ==================== ApprovalState ====================

    @Test
    void approvalStateHasAllExpectedValues() {
        assertEquals(3, ApprovalState.values().length);
    }

    @Test
    void approvalStateLabelsAndKindsAreCorrect() {
        assertEquals("Pending", ApprovalState.PENDING.label());
        assertEquals(BadgeKind.WARNING, ApprovalState.PENDING.kind());

        assertEquals("Approved", ApprovalState.APPROVED.label());
        assertEquals(BadgeKind.SUCCESS, ApprovalState.APPROVED.kind());

        assertEquals("Rejected", ApprovalState.REJECTED.label());
        assertEquals(BadgeKind.DANGER, ApprovalState.REJECTED.kind());
    }

    @Test
    void approvalStateToStringReturnsLabel() {
        assertEquals("Pending", ApprovalState.PENDING.toString());
        assertEquals("Approved", ApprovalState.APPROVED.toString());
        assertEquals("Rejected", ApprovalState.REJECTED.toString());
    }

    // ==================== NotificationCategory ====================

    @Test
    void notificationCategoryHasAllExpectedValues() {
        assertEquals(5, NotificationCategory.values().length);
    }

    @Test
    void notificationCategoryPropertiesAreCorrect() {
        assertEquals("Reservations", NotificationCategory.RESERVATION.label());
        assertEquals("calendar", NotificationCategory.RESERVATION.icon());
        assertEquals(BadgeKind.PRIMARY, NotificationCategory.RESERVATION.kind());

        assertEquals("Approvals", NotificationCategory.APPROVAL.label());
        assertEquals("check-circle", NotificationCategory.APPROVAL.icon());
        assertEquals(BadgeKind.SUCCESS, NotificationCategory.APPROVAL.kind());

        assertEquals("Waitlist", NotificationCategory.WAITLIST.label());
        assertEquals("list", NotificationCategory.WAITLIST.icon());
        assertEquals(BadgeKind.INFO, NotificationCategory.WAITLIST.kind());

        assertEquals("Check-in", NotificationCategory.CHECK_IN.label());
        assertEquals("log-in", NotificationCategory.CHECK_IN.icon());
        assertEquals(BadgeKind.WARNING, NotificationCategory.CHECK_IN.kind());

        assertEquals("System", NotificationCategory.SYSTEM.label());
        assertEquals("bell", NotificationCategory.SYSTEM.icon());
        assertEquals(BadgeKind.NEUTRAL, NotificationCategory.SYSTEM.kind());
    }

    @Test
    void notificationCategoryToStringReturnsLabel() {
        assertEquals("Reservations", NotificationCategory.RESERVATION.toString());
        assertEquals("Approvals", NotificationCategory.APPROVAL.toString());
        assertEquals("Waitlist", NotificationCategory.WAITLIST.toString());
        assertEquals("Check-in", NotificationCategory.CHECK_IN.toString());
        assertEquals("System", NotificationCategory.SYSTEM.toString());
    }

    // ==================== NotificationItem ====================

    private NotificationItem createNotification() {
        return new NotificationItem(
                "N1",
                "Reservation approved",
                "Your reservation was approved",
                NotificationCategory.APPROVAL,
                LocalDateTime.of(2026, 12, 10, 10, 30),
                false
        );
    }

    @Test
    void notificationItemStoresAllValues() {
        NotificationItem item = createNotification();

        assertEquals("N1", item.id());
        assertEquals("Reservation approved", item.title());
        assertEquals("Your reservation was approved", item.message());
        assertEquals(NotificationCategory.APPROVAL, item.category());
        assertEquals(LocalDateTime.of(2026, 12, 10, 10, 30), item.time());
        assertFalse(item.read());
    }

    @Test
    void withReadMarksNotificationAsRead() {
        NotificationItem updated = createNotification().withRead(true);

        assertTrue(updated.read());
    }

    @Test
    void withReadCanMarkNotificationAsUnread() {
        NotificationItem updated = createNotification().withRead(true).withRead(false);

        assertFalse(updated.read());
    }

    @Test
    void withReadPreservesOtherNotificationValues() {
        NotificationItem original = createNotification();
        NotificationItem updated = original.withRead(true);

        assertEquals(original.id(), updated.id());
        assertEquals(original.title(), updated.title());
        assertEquals(original.message(), updated.message());
        assertEquals(original.category(), updated.category());
        assertEquals(original.time(), updated.time());
    }

    @Test
    void withReadReturnsNewNotification() {
        NotificationItem original = createNotification();
        NotificationItem updated = original.withRead(true);

        assertNotSame(original, updated);
        assertFalse(original.read());
        assertTrue(updated.read());
    }

    // ==================== ReservationStatus ====================

    @Test
    void reservationStatusHasAllExpectedValues() {
        assertEquals(7, ReservationStatus.values().length);
    }

    @Test
    void reservationStatusLabelsAndKindsAreCorrect() {
        assertEquals("Pending", ReservationStatus.PENDING.label());
        assertEquals(BadgeKind.WARNING, ReservationStatus.PENDING.kind());

        assertEquals("Approved", ReservationStatus.APPROVED.label());
        assertEquals(BadgeKind.INFO, ReservationStatus.APPROVED.kind());

        assertEquals("Rejected", ReservationStatus.REJECTED.label());
        assertEquals(BadgeKind.DANGER, ReservationStatus.REJECTED.kind());

        assertEquals("Confirmed", ReservationStatus.CONFIRMED.label());
        assertEquals(BadgeKind.PRIMARY, ReservationStatus.CONFIRMED.kind());

        assertEquals("Cancelled", ReservationStatus.CANCELLED.label());
        assertEquals(BadgeKind.DANGER, ReservationStatus.CANCELLED.kind());

        assertEquals("Completed", ReservationStatus.COMPLETED.label());
        assertEquals(BadgeKind.SUCCESS, ReservationStatus.COMPLETED.kind());

        assertEquals("Expired", ReservationStatus.EXPIRED.label());
        assertEquals(BadgeKind.NEUTRAL, ReservationStatus.EXPIRED.kind());
    }

    @Test
    void reservationStatusCalendarStylesAreCorrect() {
        assertEquals("ev-pending", ReservationStatus.PENDING.calendarStyle());
        assertEquals("ev-approved", ReservationStatus.APPROVED.calendarStyle());
        assertEquals("ev-cancelled", ReservationStatus.REJECTED.calendarStyle());
        assertEquals("ev-confirmed", ReservationStatus.CONFIRMED.calendarStyle());
        assertEquals("ev-cancelled", ReservationStatus.CANCELLED.calendarStyle());
        assertEquals("ev-completed", ReservationStatus.COMPLETED.calendarStyle());
        assertEquals("ev-neutral", ReservationStatus.EXPIRED.calendarStyle());
    }

    @Test
    void reservationStatusActiveValuesAreCorrect() {
        assertTrue(ReservationStatus.PENDING.isActive());
        assertTrue(ReservationStatus.APPROVED.isActive());
        assertTrue(ReservationStatus.CONFIRMED.isActive());

        assertFalse(ReservationStatus.REJECTED.isActive());
        assertFalse(ReservationStatus.CANCELLED.isActive());
        assertFalse(ReservationStatus.COMPLETED.isActive());
        assertFalse(ReservationStatus.EXPIRED.isActive());
    }

    @Test
    void reservationStatusToStringReturnsLabel() {
        assertEquals("Pending", ReservationStatus.PENDING.toString());
        assertEquals("Approved", ReservationStatus.APPROVED.toString());
        assertEquals("Rejected", ReservationStatus.REJECTED.toString());
        assertEquals("Confirmed", ReservationStatus.CONFIRMED.toString());
        assertEquals("Cancelled", ReservationStatus.CANCELLED.toString());
        assertEquals("Completed", ReservationStatus.COMPLETED.toString());
        assertEquals("Expired", ReservationStatus.EXPIRED.toString());
    }

    // ==================== ResourceStatus ====================

    @Test
    void resourceStatusHasAllExpectedValues() {
        assertEquals(3, ResourceStatus.values().length);
    }

    @Test
    void resourceStatusLabelsAndKindsAreCorrect() {
        assertEquals("Available", ResourceStatus.AVAILABLE.label());
        assertEquals(BadgeKind.SUCCESS, ResourceStatus.AVAILABLE.kind());

        assertEquals("In use", ResourceStatus.IN_USE.label());
        assertEquals(BadgeKind.WARNING, ResourceStatus.IN_USE.kind());

        assertEquals("Maintenance", ResourceStatus.MAINTENANCE.label());
        assertEquals(BadgeKind.DANGER, ResourceStatus.MAINTENANCE.kind());
    }

    @Test
    void resourceStatusToStringReturnsLabel() {
        assertEquals("Available", ResourceStatus.AVAILABLE.toString());
        assertEquals("In use", ResourceStatus.IN_USE.toString());
        assertEquals("Maintenance", ResourceStatus.MAINTENANCE.toString());
    }

    // ==================== ResourceType ====================

    @Test
    void resourceTypeHasAllExpectedValues() {
        assertEquals(5, ResourceType.values().length);
    }

    @Test
    void resourceTypePropertiesAreCorrect() {
        assertEquals("Study Room", ResourceType.STUDY_ROOM.label());
        assertEquals("Study Rooms", ResourceType.STUDY_ROOM.plural());
        assertEquals("book", ResourceType.STUDY_ROOM.icon());

        assertEquals("Laboratory", ResourceType.LABORATORY.label());
        assertEquals("Laboratories", ResourceType.LABORATORY.plural());
        assertEquals("flask", ResourceType.LABORATORY.icon());

        assertEquals("Meeting Room", ResourceType.MEETING_ROOM.label());
        assertEquals("Meeting Rooms", ResourceType.MEETING_ROOM.plural());
        assertEquals("users", ResourceType.MEETING_ROOM.icon());

        assertEquals("Lecture Room", ResourceType.LECTURE_ROOM.label());
        assertEquals("Lecture Rooms", ResourceType.LECTURE_ROOM.plural());
        assertEquals("building", ResourceType.LECTURE_ROOM.icon());

        assertEquals("Equipment", ResourceType.EQUIPMENT.label());
        assertEquals("Equipment", ResourceType.EQUIPMENT.plural());
        assertEquals("box", ResourceType.EQUIPMENT.icon());
    }

    @Test
    void resourceTypeToStringReturnsLabel() {
        assertEquals("Study Room", ResourceType.STUDY_ROOM.toString());
        assertEquals("Laboratory", ResourceType.LABORATORY.toString());
        assertEquals("Meeting Room", ResourceType.MEETING_ROOM.toString());
        assertEquals("Lecture Room", ResourceType.LECTURE_ROOM.toString());
        assertEquals("Equipment", ResourceType.EQUIPMENT.toString());
    }

    // ==================== SlotAvailability ====================

    @Test
    void slotAvailabilityHasAllExpectedValues() {
        assertEquals(4, SlotAvailability.values().length);
    }

    @Test
    void slotAvailabilityLabelsAndKindsAreCorrect() {
        assertEquals("Available", SlotAvailability.AVAILABLE.label());
        assertEquals(BadgeKind.SUCCESS, SlotAvailability.AVAILABLE.kind());

        assertEquals("Fully booked", SlotAvailability.BOOKED.label());
        assertEquals(BadgeKind.WARNING, SlotAvailability.BOOKED.kind());

        assertEquals("Maintenance", SlotAvailability.MAINTENANCE.label());
        assertEquals(BadgeKind.DANGER, SlotAvailability.MAINTENANCE.kind());

        assertEquals("Closed", SlotAvailability.CLOSED.label());
        assertEquals(BadgeKind.NEUTRAL, SlotAvailability.CLOSED.kind());
    }

    // ==================== UserStatus ====================

    @Test
    void userStatusHasAllExpectedValues() {
        assertEquals(2, UserStatus.values().length);
    }

    @Test
    void userStatusLabelsAndKindsAreCorrect() {
        assertEquals("Active", UserStatus.ACTIVE.label());
        assertEquals(BadgeKind.SUCCESS, UserStatus.ACTIVE.kind());

        assertEquals("Inactive", UserStatus.INACTIVE.label());
        assertEquals(BadgeKind.NEUTRAL, UserStatus.INACTIVE.kind());
    }

    @Test
    void userStatusToStringReturnsLabel() {
        assertEquals("Active", UserStatus.ACTIVE.toString());
        assertEquals("Inactive", UserStatus.INACTIVE.toString());
    }
}
