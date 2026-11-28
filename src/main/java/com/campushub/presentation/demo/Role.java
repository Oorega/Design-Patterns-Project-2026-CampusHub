package com.campushub.presentation.demo;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.Badged;

/** Demonstration roles (PROJECT_CONTEXT.md §3.1). UI-only; the Accounts module owns the real roles. */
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
