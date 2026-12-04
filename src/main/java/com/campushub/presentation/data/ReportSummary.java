package com.campushub.presentation.data;

import com.campushub.presentation.viewmodel.ReservationItem;
import com.campushub.presentation.viewmodel.ReservationStatus;
import com.campushub.presentation.viewmodel.ResourceItem;
import com.campushub.presentation.viewmodel.ResourceType;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ArrayList;
import java.util.stream.Collectors;

/** Utilization figures computed from real reservations (nothing is simulated). */
public record ReportSummary(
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
        Map<String, Integer> statusBreakdown,
        Map<String, Integer> noShowsByCategory,
        Map<String, Integer> frequentCancellers) {

    public static final List<String> RANGES = List.of("Last 7 days", "Last 30 days", "This semester");

    public static int days(String range) {
        return switch (range) {
            case "Last 7 days" -> 7;
            case "This semester" -> 120;
            default -> 30;
        };
    }

    public static ReportSummary compute(String range, List<ResourceItem> resources, List<ReservationItem> all,
                                        LocalDate today) {
        int days = days(range);
        LocalDate from = today.minusDays(days - 1L);
        List<ReservationItem> inRange = all.stream()
                .filter(r -> !r.date().isBefore(from) && !r.date().isAfter(today)).toList();

        int total = inRange.size();
        long cancelled = inRange.stream().filter(r -> r.status() == ReservationStatus.CANCELLED).count();
        long noShows = inRange.stream().filter(ReservationItem::noShow).count();
        double cancelRate = total == 0 ? 0 : round1(100.0 * cancelled / total);
        double noShowRate = total == 0 ? 0 : round1(100.0 * noShows / total);

        Map<String, Integer> byCategory = new LinkedHashMap<>();
        double bookedAll = 0;
        double capacityAll = 0;
        for (ResourceType type : ResourceType.values()) {
            double booked = 0;
            double capacity = 0;
            for (ResourceItem res : resources) {
                if (res.type() != type) {
                    continue;
                }
                capacity += Duration.between(res.opensAt(), res.closesAt()).toMinutes() / 60.0 * days;
            }
            for (ReservationItem r : inRange) {
                if (r.resourceType() == type && countsAsBooked(r)) {
                    booked += Duration.between(r.start(), r.end()).toMinutes() / 60.0;
                }
            }
            bookedAll += booked;
            capacityAll += capacity;
            byCategory.put(type.plural(), capacity == 0 ? 0 : (int) Math.min(100, Math.round(100 * booked / capacity)));
        }
        int utilization = capacityAll == 0 ? 0 : (int) Math.min(100, Math.round(100 * bookedAll / capacityAll));

        List<String> labels = new ArrayList<>();
        List<Integer> made = new ArrayList<>();
        List<Integer> cancels = new ArrayList<>();
        int buckets = days <= 7 ? 7 : days <= 30 ? 5 : 4;
        for (int b = 0; b < buckets; b++) {
            LocalDate bFrom;
            LocalDate bTo;
            if (days <= 7) {
                bFrom = from.plusDays(b);
                bTo = bFrom;
                labels.add(bFrom.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
            } else {
                int size = (int) Math.ceil(days / (double) buckets);
                bFrom = from.plusDays((long) b * size);
                bTo = b == buckets - 1 ? today : bFrom.plusDays(size - 1L);
                labels.add(days <= 30 ? "Week " + (b + 1) : bFrom.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
            }
            final LocalDate lo = bFrom;
            final LocalDate hi = bTo;
            List<ReservationItem> bucket = inRange.stream()
                    .filter(r -> !r.date().isBefore(lo) && !r.date().isAfter(hi)).toList();
            made.add(bucket.size());
            cancels.add((int) bucket.stream().filter(r -> r.status() == ReservationStatus.CANCELLED).count());
        }

        Map<String, Integer> top = inRange.stream().filter(ReportSummary::countsAsBooked)
                .collect(Collectors.groupingBy(ReservationItem::resourceName, Collectors.summingInt(r -> 1)))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()))
                .limit(5)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));

        Map<String, Integer> statuses = new LinkedHashMap<>();
        for (ReservationStatus s : ReservationStatus.values()) {
            int n = (int) inRange.stream().filter(r -> r.status() == s).count();
            if (n > 0) {
                statuses.put(s.label(), n);
            }
        }

        Map<String, Integer> noShowCat = new LinkedHashMap<>();
        for (ResourceType type : ResourceType.values()) {
            noShowCat.put(type.plural(), (int) inRange.stream().filter(r -> r.noShow() && r.resourceType() == type).count());
        }
        Map<String, Integer> cancellers = inRange.stream()
                .filter(r -> r.status() == ReservationStatus.CANCELLED && !r.noShow())
                .collect(Collectors.groupingBy(ReservationItem::requesterName, Collectors.summingInt(r -> 1)))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()))
                .limit(5)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
        return new ReportSummary(range, utilization, total, cancelRate, noShowRate, byCategory, labels, made, cancels,
                top, statuses, noShowCat, cancellers);
    }

    /** The report as CSV text (section, label, value) for export. */
    public String toCsv() {
        StringBuilder sb = new StringBuilder("section,label,value\n");
        sb.append("summary,Range,").append(rangeLabel).append('\n');
        sb.append("summary,Utilization %,").append(utilizationPercent).append('\n');
        sb.append("summary,Total bookings,").append(totalBookings).append('\n');
        sb.append("summary,Cancellation rate %,").append(cancellationRatePercent).append('\n');
        sb.append("summary,No-show rate %,").append(noShowRatePercent).append('\n');
        append(sb, "utilization %", utilizationByCategory);
        append(sb, "top resources", topResources);
        append(sb, "status", statusBreakdown);
        append(sb, "no-shows", noShowsByCategory);
        append(sb, "cancellations by user", frequentCancellers);
        for (int i = 0; i < trendLabels.size(); i++) {
            sb.append("trend reservations,").append(trendLabels.get(i)).append(',').append(trendReservations.get(i)).append('\n');
            sb.append("trend cancellations,").append(trendLabels.get(i)).append(',').append(trendCancellations.get(i)).append('\n');
        }
        return sb.toString();
    }

    private static void append(StringBuilder sb, String section, Map<String, Integer> data) {
        data.forEach((k, v) -> sb.append(section).append(",\"").append(k.replace("\"", "\"\"")).append("\",").append(v).append('\n'));
    }

    private static boolean countsAsBooked(ReservationItem r) {
        return r.status() == ReservationStatus.APPROVED || r.status() == ReservationStatus.CONFIRMED
                || r.status() == ReservationStatus.COMPLETED;
    }

    private static double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }

}
