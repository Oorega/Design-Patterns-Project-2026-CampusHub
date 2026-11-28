package com.campushub.presentation.demo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

/**
 * Deterministic <b>fake</b> availability used only so the Search, Catalog and Resource Details screens have
 * something to show. It is NOT conflict checking: the Reservations module (Member 4) replaces this with real
 * availability queries (existing reservations, operating hours, maintenance, policies).
 */
public final class SimulatedAvailability {

    private SimulatedAvailability() {
    }

    /** State of a single one-hour slot starting at {@code hour}. */
    public static SlotAvailability slot(ResourceItem resource, LocalDate date, int hour) {
        if (resource.status() == ResourceStatus.MAINTENANCE
                || (resource.hasMaintenancePlanned()
                && !date.isBefore(resource.maintenanceFrom()) && !date.isAfter(resource.maintenanceTo()))) {
            return SlotAvailability.MAINTENANCE;
        }
        if (hour < resource.opensAt().getHour() || hour >= resource.closesAt().getHour()) {
            return SlotAvailability.CLOSED;
        }
        int bucket = Math.floorMod(Objects.hash(resource.id(), date.toEpochDay(), hour), 7);
        return bucket < 2 ? SlotAvailability.BOOKED : SlotAvailability.AVAILABLE;
    }

    /** Worst state across the hours of the requested window. */
    public static SlotAvailability window(ResourceItem resource, LocalDate date, LocalTime start, LocalTime end) {
        SlotAvailability result = SlotAvailability.AVAILABLE;
        int lastHour = end.getMinute() == 0 ? end.getHour() : end.getHour() + 1;
        for (int h = start.getHour(); h < lastHour; h++) {
            SlotAvailability s = slot(resource, date, h);
            if (s == SlotAvailability.MAINTENANCE) {
                return s;
            }
            if (s == SlotAvailability.CLOSED) {
                result = SlotAvailability.CLOSED;
            } else if (s == SlotAvailability.BOOKED && result == SlotAvailability.AVAILABLE) {
                result = SlotAvailability.BOOKED;
            }
        }
        return result;
    }
}
