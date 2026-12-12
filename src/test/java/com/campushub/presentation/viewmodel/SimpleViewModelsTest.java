
package com.campushub.presentation.viewmodel;

import com.campushub.presentation.components.BadgeKind;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class SimpleViewModelsTest {

    // ==================== ActivityItem ====================

    @Test
    void activityItemStoresAllValues() {
        LocalDateTime time = LocalDateTime.of(2026, 12, 11, 10, 30);

        ActivityItem item = new ActivityItem(
                "Reservation approved",
                time,
                "check-circle",
                BadgeKind.SUCCESS
        );

        assertEquals("Reservation approved", item.text());
        assertEquals(time, item.time());
        assertEquals("check-circle", item.icon());
        assertEquals(BadgeKind.SUCCESS, item.tone());
    }

    @Test
    void activityItemSupportsNullValues() {
        ActivityItem item = new ActivityItem(null, null, null, null);

        assertNull(item.text());
        assertNull(item.time());
        assertNull(item.icon());
        assertNull(item.tone());
    }

    // ==================== ReservationDraft ====================

    @Test
    void reservationDraftStoresAllValues() {
        ResourceItem resource = null;

        LocalDate date = LocalDate.of(2026, 12, 15);
        LocalTime start = LocalTime.of(10, 0);
        LocalTime end = LocalTime.of(12, 0);

        ReservationDraft draft = new ReservationDraft(
                resource, date, start, end
        );

        assertNull(draft.resource());
        assertEquals(date, draft.date());
        assertEquals(start, draft.start());
        assertEquals(end, draft.end());
    }

    @Test
    void reservationDraftSupportsNullValues() {
        ReservationDraft draft = new ReservationDraft(
                null, null, null, null
        );

        assertNull(draft.resource());
        assertNull(draft.date());
        assertNull(draft.start());
        assertNull(draft.end());
    }

    // ==================== TrainingRecord ====================

    @Test
    void trainingRecordStoresAllValues() {
        TrainingRecord record = new TrainingRecord(
                "Lab Safety",
                true,
                "Completed successfully"
        );

        assertEquals("Lab Safety", record.name());
        assertTrue(record.valid());
        assertEquals("Completed successfully", record.detail());
    }

    @Test
    void trainingRecordCanRepresentInvalidTraining() {
        TrainingRecord record = new TrainingRecord(
                "First Aid",
                false,
                "Certificate expired"
        );

        assertEquals("First Aid", record.name());
        assertFalse(record.valid());
        assertEquals("Certificate expired", record.detail());
    }

    @Test
    void trainingRecordSupportsNullTextValues() {
        TrainingRecord record = new TrainingRecord(null, true, null);

        assertNull(record.name());
        assertTrue(record.valid());
        assertNull(record.detail());
    }
}
