package com.campushub.presentation.components;

/** Anything that can be shown as a {@link StatusBadge} (statuses, roles, availability ...). */
public interface Badged {
    String label();

    BadgeKind kind();
}
