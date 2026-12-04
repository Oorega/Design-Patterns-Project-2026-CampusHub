package com.campushub.presentation.viewmodel;

import java.time.LocalDateTime;

public record NotificationItem(
        String id,
        String title,
        String message,
        NotificationCategory category,
        LocalDateTime time,
        boolean read) {

    public NotificationItem withRead(boolean newRead) {
        return new NotificationItem(id, title, message, category, time, newRead);
    }
}
