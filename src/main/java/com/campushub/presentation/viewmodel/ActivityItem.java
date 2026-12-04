package com.campushub.presentation.viewmodel;

import com.campushub.presentation.components.BadgeKind;

import java.time.LocalDateTime;

public record ActivityItem(String text, LocalDateTime time, String icon, BadgeKind tone) {
}
