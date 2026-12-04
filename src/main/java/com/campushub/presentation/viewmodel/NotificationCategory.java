package com.campushub.presentation.viewmodel;

import com.campushub.presentation.components.BadgeKind;

public enum NotificationCategory {
    RESERVATION("Reservations", "calendar", BadgeKind.PRIMARY),
    APPROVAL("Approvals", "check-circle", BadgeKind.SUCCESS),
    WAITLIST("Waitlist", "list", BadgeKind.INFO),
    CHECK_IN("Check-in", "log-in", BadgeKind.WARNING),
    SYSTEM("System", "bell", BadgeKind.NEUTRAL);

    private final String label;
    private final String icon;
    private final BadgeKind kind;

    NotificationCategory(String label, String icon, BadgeKind kind) {
        this.label = label;
        this.icon = icon;
        this.kind = kind;
    }

    public String label() {
        return label;
    }

    public String icon() {
        return icon;
    }

    public BadgeKind kind() {
        return kind;
    }

    @Override
    public String toString() {
        return label;
    }
}
