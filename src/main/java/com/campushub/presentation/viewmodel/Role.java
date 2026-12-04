package com.campushub.presentation.viewmodel;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.Badged;

/** Application roles (PROJECT_CONTEXT.md §3.1). TEACHING_ASSISTANT is stored in user_ext because users.user_type has no such value. */
public enum Role implements Badged {
    STUDENT("Student", "2 hours / booking · 3 active bookings"),
    TEACHING_ASSISTANT("Teaching Assistant", "3 hours / booking · 5 active bookings"),
    FACULTY("Faculty", "6 hours / booking · 10 active bookings"),
    STAFF("Staff", "4 hours / booking · 8 active bookings"),
    ADMINISTRATOR("Administrator", "No booking limit");

    private final String label;
    private final String bookingLimit;

    Role(String label, String bookingLimit) {
        this.label = label;
        this.bookingLimit = bookingLimit;
    }

    @Override
    public String label() {
        return label;
    }

    @Override
    public BadgeKind kind() {
        return switch (this) {
            case ADMINISTRATOR -> BadgeKind.PRIMARY;
            case STAFF -> BadgeKind.INFO;
            case FACULTY -> BadgeKind.SUCCESS;
            default -> BadgeKind.NEUTRAL;
        };
    }

    /** Longest single booking in hours (0 = unlimited). */
    public int maxHours() {
        return switch (this) {
            case STUDENT -> 2;
            case TEACHING_ASSISTANT -> 3;
            case FACULTY -> 6;
            case STAFF -> 4;
            case ADMINISTRATOR -> 0;
        };
    }

    /** Maximum simultaneous active bookings (0 = unlimited). */
    public int maxActive() {
        return switch (this) {
            case STUDENT -> 3;
            case TEACHING_ASSISTANT -> 5;
            case FACULTY -> 10;
            case STAFF -> 8;
            case ADMINISTRATOR -> 0;
        };
    }

    public String bookingLimit() {
        return bookingLimit;
    }

    /** Staff and administrators handle approvals, check-ins and reports. */
    public boolean isManager() {
        return this == STAFF || this == ADMINISTRATOR;
    }

    public boolean isAdmin() {
        return this == ADMINISTRATOR;
    }

    @Override
    public String toString() {
        return label;
    }
}
