package com.campushub.presentation.viewmodel;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.Badged;

public enum ResourceStatus implements Badged {
    AVAILABLE("Available", BadgeKind.SUCCESS),
    IN_USE("In use", BadgeKind.WARNING),
    MAINTENANCE("Maintenance", BadgeKind.DANGER);

    private final String label;
    private final BadgeKind kind;

    ResourceStatus(String label, BadgeKind kind) {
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

    @Override
    public String toString() {
        return label;
    }
}
