package com.campushub.presentation.viewmodel;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.Badged;

public enum ApprovalState implements Badged {
    PENDING("Pending", BadgeKind.WARNING),
    APPROVED("Approved", BadgeKind.SUCCESS),
    REJECTED("Rejected", BadgeKind.DANGER);

    private final String label;
    private final BadgeKind kind;

    ApprovalState(String label, BadgeKind kind) {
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
