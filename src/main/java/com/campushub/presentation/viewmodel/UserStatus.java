package com.campushub.presentation.viewmodel;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.Badged;

public enum UserStatus implements Badged {
    ACTIVE("Active", BadgeKind.SUCCESS),
    INACTIVE("Inactive", BadgeKind.NEUTRAL);

    private final String label;
    private final BadgeKind kind;

    UserStatus(String label, BadgeKind kind) {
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
