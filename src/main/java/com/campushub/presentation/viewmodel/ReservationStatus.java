package com.campushub.presentation.viewmodel;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.Badged;

/** Reservation lifecycle statuses listed in PROJECT_CONTEXT.md §3.4. */
public enum ReservationStatus implements Badged {
    PENDING("Pending", BadgeKind.WARNING, "ev-pending"),
    APPROVED("Approved", BadgeKind.INFO, "ev-approved"),
    REJECTED("Rejected", BadgeKind.DANGER, "ev-cancelled"),
    CONFIRMED("Confirmed", BadgeKind.PRIMARY, "ev-confirmed"),
    CANCELLED("Cancelled", BadgeKind.DANGER, "ev-cancelled"),
    COMPLETED("Completed", BadgeKind.SUCCESS, "ev-completed"),
    EXPIRED("Expired", BadgeKind.NEUTRAL, "ev-neutral");

    private final String label;
    private final BadgeKind kind;
    private final String calendarStyle;

    ReservationStatus(String label, BadgeKind kind, String calendarStyle) {
        this.label = label;
        this.kind = kind;
        this.calendarStyle = calendarStyle;
    }

    @Override
    public String label() {
        return label;
    }

    @Override
    public BadgeKind kind() {
        return kind;
    }

    public String calendarStyle() {
        return calendarStyle;
    }

    /** Statuses that still hold a slot and can be cancelled. */
    public boolean isActive() {
        return this == PENDING || this == APPROVED || this == CONFIRMED;
    }

    @Override
    public String toString() {
        return label;
    }
}
