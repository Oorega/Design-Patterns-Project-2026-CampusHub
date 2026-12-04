package com.campushub.presentation.viewmodel;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.Badged;

public enum SlotAvailability implements Badged {
    AVAILABLE("Available", BadgeKind.SUCCESS),
    BOOKED("Fully booked", BadgeKind.WARNING),
    MAINTENANCE("Maintenance", BadgeKind.DANGER),
    CLOSED("Closed", BadgeKind.NEUTRAL);

    private final String label;
    private final BadgeKind kind;

    SlotAvailability(String label, BadgeKind kind) {
        this.label = label;
        this.kind = kind;
    }

    @Override
    public String label() {
        return label;
    }

    @Override
    public BadgeKind kind() {
        return kind;
    }
}
