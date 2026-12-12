
package com.campushub.calendar;

import com.campushub.database.model.Reservation;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

class CalendarAdapterTest {

    private static class FakeExternalCalendarService
            extends ExternalCalendarService {

        String capturedTitle;
        long capturedStart;
        int capturedDuration;
        boolean called;

        @Override
        public void addEntry(String title, long startEpochSeconds,
                             int durationMinutes) {
            capturedTitle = title;
            capturedStart = startEpochSeconds;
            capturedDuration = durationMinutes;
            called = true;
        }
    }

    @Test
    void adapterExportsReservationWithCorrectTitle() {
        FakeExternalCalendarService external = new FakeExternalCalendarService();
        CalendarExporter exporter = new CalendarAdapter(external);

        Reservation reservation = new Reservation(
                10, 5,
                LocalDateTime.of(2026, 12, 15, 10, 0),
                LocalDateTime.of(2026, 12, 15, 12, 0),
                "Study session",
                "APPROVED"
        );

        exporter.exportReservation(reservation, "Room A");

        assertTrue(external.called);
        assertEquals("Room A - Study session", external.capturedTitle);
    }

    @Test
    void adapterConvertsStartTimeToEpochSeconds() {
        FakeExternalCalendarService external = new FakeExternalCalendarService();
        CalendarAdapter adapter = new CalendarAdapter(external);

        LocalDateTime start = LocalDateTime.of(2026, 12, 15, 10, 30);
        Reservation reservation = new Reservation(
                11, 5, start, start.plusHours(1),
                "Meeting", "APPROVED"
        );

        adapter.exportReservation(reservation, "Room B");

        long expected = start.atZone(ZoneId.systemDefault()).toEpochSecond();

        assertEquals(expected, external.capturedStart);
    }

    @Test
    void adapterConvertsDurationToMinutes() {
        FakeExternalCalendarService external = new FakeExternalCalendarService();
        CalendarAdapter adapter = new CalendarAdapter(external);

        LocalDateTime start = LocalDateTime.of(2026, 12, 16, 9, 0);
        Reservation reservation = new Reservation(
                12, 5, start, start.plusMinutes(90),
                "Workshop", "APPROVED"
        );

        adapter.exportReservation(reservation, "Lab A");

        assertEquals(90, external.capturedDuration);
    }

    @Test
    void adapterSupportsThirtyMinuteReservation() {
        FakeExternalCalendarService external = new FakeExternalCalendarService();
        CalendarAdapter adapter = new CalendarAdapter(external);

        LocalDateTime start = LocalDateTime.of(2026, 12, 17, 14, 0);
        Reservation reservation = new Reservation(
                13, 5, start, start.plusMinutes(30),
                "Quick meeting", "PENDING"
        );

        adapter.exportReservation(reservation, "Room C");

        assertEquals(30, external.capturedDuration);
        assertEquals("Room C - Quick meeting", external.capturedTitle);
    }

    @Test
    void adapterCanBeUsedThroughCalendarExporterInterface() {
        FakeExternalCalendarService external = new FakeExternalCalendarService();
        CalendarExporter exporter = new CalendarAdapter(external);

        LocalDateTime start = LocalDateTime.of(2026, 12, 18, 11, 0);
        Reservation reservation = new Reservation(
                14, 5, start, start.plusHours(2),
                "Project work", "APPROVED"
        );

        assertDoesNotThrow(() ->
                exporter.exportReservation(reservation, "Study Room"));

        assertTrue(external.called);
    }
}
