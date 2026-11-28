package com.campushub.presentation.demo;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Simulated figures for the Utilization Reports screen. The Reporting module (Member 6/4) will compute the
 * real values from reservations; the screen only needs this shape.
 */
public record ReportData(
        String rangeLabel,
        int utilizationPercent,
        int totalBookings,
        double cancellationRatePercent,
        double noShowRatePercent,
        Map<String, Integer> utilizationByCategory,
        List<String> trendLabels,
        List<Integer> trendReservations,
        List<Integer> trendCancellations,
        Map<String, Integer> topResources,
        Map<String, Integer> cancellationReasons,
        Map<String, Integer> noShowsByCategory) {

    public static final List<String> RANGES = List.of("Last 7 days", "Last 30 days", "This semester");

    public static ReportData forRange(String range) {
        return switch (range) {
            case "Last 7 days" -> week();
            case "This semester" -> semester();
            default -> month();
        };
    }

    private static ReportData week() {
        return new ReportData("Last 7 days", 68, 142, 8.5, 4.2,
                map("Study Rooms", 81, "Laboratories", 64, "Meeting Rooms", 58, "Lecture Rooms", 49, "Equipment", 72),
                List.of("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
                List.of(24, 31, 28, 35, 22, 9, 6),
                List.of(2, 3, 1, 4, 2, 0, 1),
                map("Study Room A1", 21, "Computer Lab C3", 18, "Meeting Room M1", 15, "Portable Projector #3", 13, "Lecture Hall L1", 11),
                map("Schedule change", 5, "Found another room", 3, "Illness", 2, "Event cancelled", 2, "Other", 1),
                map("Study Rooms", 3, "Laboratories", 1, "Meeting Rooms", 1, "Lecture Rooms", 0, "Equipment", 1));
    }

    private static ReportData month() {
        return new ReportData("Last 30 days", 72, 618, 9.3, 5.1,
                map("Study Rooms", 84, "Laboratories", 67, "Meeting Rooms", 61, "Lecture Rooms", 52, "Equipment", 76),
                List.of("Week 1", "Week 2", "Week 3", "Week 4", "Week 5"),
                List.of(120, 148, 163, 139, 48),
                List.of(9, 14, 17, 12, 5),
                map("Study Room A1", 88, "Computer Lab C3", 74, "Meeting Room M1", 66, "Portable Projector #3", 59, "Lecture Hall L1", 51),
                map("Schedule change", 22, "Found another room", 14, "Illness", 9, "Event cancelled", 8, "Other", 4),
                map("Study Rooms", 14, "Laboratories", 6, "Meeting Rooms", 5, "Lecture Rooms", 2, "Equipment", 5));
    }

    private static ReportData semester() {
        return new ReportData("This semester", 70, 2764, 10.1, 5.8,
                map("Study Rooms", 82, "Laboratories", 71, "Meeting Rooms", 57, "Lecture Rooms", 55, "Equipment", 74),
                List.of("Sep", "Oct", "Nov", "Dec"),
                List.of(512, 801, 934, 517),
                List.of(41, 79, 96, 63),
                map("Study Room A1", 402, "Computer Lab C3", 355, "Meeting Room M1", 301, "Portable Projector #3", 270, "Lecture Hall L1", 233),
                map("Schedule change", 96, "Found another room", 61, "Illness", 52, "Event cancelled", 40, "Other", 30),
                map("Study Rooms", 61, "Laboratories", 28, "Meeting Rooms", 22, "Lecture Rooms", 11, "Equipment", 38));
    }

    private static Map<String, Integer> map(Object... pairs) {
        Map<String, Integer> result = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            result.put((String) pairs[i], (Integer) pairs[i + 1]);
        }
        return result;
    }
}
