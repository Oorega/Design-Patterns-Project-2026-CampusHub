package com.campushub.presentation.viewmodel;

import com.campushub.presentation.util.Formats;

import java.time.LocalDate;
import java.time.LocalTime;

/** UI-only view model of a waitlist entry for a fully booked slot. */
public record WaitlistItem(
        String id,
        String resourceId,
        String resourceName,
        ResourceType type,
        LocalDate date,
        LocalTime start,
        LocalTime end,
        boolean joined,
        int position,
        int queueSize,
        boolean slotAvailable) {

    public String slotLabel() {
        return Formats.date(date) + " · " + Formats.range(start, end);
    }

    public WaitlistItem withJoined(boolean nowJoined) {
        int newQueue = nowJoined ? queueSize + 1 : Math.max(0, queueSize - 1);
        return new WaitlistItem(id, resourceId, resourceName, type, date, start, end, nowJoined,
                nowJoined ? newQueue : 0, newQueue, nowJoined && slotAvailable);
    }

    public WaitlistItem withSlotAvailable(boolean available) {
        return new WaitlistItem(id, resourceId, resourceName, type, date, start, end, joined, position, queueSize,
                available);
    }
}
