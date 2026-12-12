package com.campushub.presentation.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class FormatsTest {

    @Test
    void formatsDateCorrectly() {
        assertEquals("Fri, 11 Dec 2026",
                Formats.date(LocalDate.of(2026, 12, 11)));
    }

    @Test
    void formatsTimeCorrectly() {
        assertEquals("09:05", Formats.time(LocalTime.of(9, 5)));
    }

    @Test
    void formatsDateTimeCorrectly() {
        assertEquals("11 Dec, 09:05",
                Formats.dateTime(LocalDateTime.of(2026, 12, 11, 9, 5)));
    }

    @Test
    void formatsDurationInMinutes() {
        assertEquals("45 min",
                Formats.duration(LocalTime.of(9, 0), LocalTime.of(9, 45)));
    }

    @Test
    void formatsDurationInHours() {
        assertEquals("2 h",
                Formats.duration(LocalTime.of(9, 0), LocalTime.of(11, 0)));
    }

    @Test
    void formatsDurationInHoursAndMinutes() {
        assertEquals("2 h 15 min",
                Formats.duration(LocalTime.of(9, 0), LocalTime.of(11, 15)));
    }

    @Test
    void returnsJustNowForCurrentTime() {
        assertEquals("Just now", Formats.ago(LocalDateTime.now()));
    }

    @Test
    void formatsRecentTimeInMinutes() {
        assertEquals("5 min ago",
                Formats.ago(LocalDateTime.now().minusMinutes(5).minusSeconds(10)));
    }

    @Test
    void formatsRecentTimeInHours() {
        assertEquals("3 h ago",
                Formats.ago(LocalDateTime.now().minusHours(3).minusMinutes(2)));
    }

    @Test
    void formatsOneDayAsYesterday() {
        assertEquals("Yesterday",
                Formats.ago(LocalDateTime.now().minusDays(1).minusMinutes(2)));
    }
}