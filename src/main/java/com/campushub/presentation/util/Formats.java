package com.campushub.presentation.util;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Shared date/time formatting so every screen shows dates the same way. */
public final class Formats {

    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH);
    public static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);
    public static final DateTimeFormatter LONG_DATE = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH);
    public static final DateTimeFormatter MONTH_YEAR = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);
    public static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH);
    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("d MMM, HH:mm", Locale.ENGLISH);

    private Formats() {
    }

    public static String date(LocalDate d) {
        return d == null ? "–" : DATE.format(d);
    }

    public static String time(LocalTime t) {
        return t == null ? "–" : TIME.format(t);
    }

    public static String range(LocalTime start, LocalTime end) {
        return time(start) + " – " + time(end);
    }

    public static String dateTime(LocalDateTime dt) {
        return dt == null ? "–" : DATE_TIME.format(dt);
    }

    public static String duration(LocalTime start, LocalTime end) {
        long minutes = Duration.between(start, end).toMinutes();
        if (minutes <= 0) {
            return "–";
        }
        long h = minutes / 60;
        long m = minutes % 60;
        if (h == 0) {
            return m + " min";
        }
        return m == 0 ? h + " h" : h + " h " + m + " min";
    }

    /** "5 min ago", "3 h ago", "2 days ago". */
    public static String ago(LocalDateTime when) {
        Duration d = Duration.between(when, LocalDateTime.now());
        long minutes = Math.max(0, d.toMinutes());
        if (minutes < 1) {
            return "Just now";
        }
        if (minutes < 60) {
            return minutes + " min ago";
        }
        if (minutes < 60 * 24) {
            return (minutes / 60) + " h ago";
        }
        long days = minutes / (60 * 24);
        return days == 1 ? "Yesterday" : days + " days ago";
    }
}
