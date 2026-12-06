package com.campushub.waitlist;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NotificationObserver implements ReservationObserver {
    private static NotificationObserver instance;
    private final Map<Integer, List<String>> inbox = new HashMap<>();

    private NotificationObserver() {}

    public static synchronized NotificationObserver getInstance() {
        if (instance == null) instance = new NotificationObserver();
        return instance;
    }

    @Override
    public void onEvent(ReservationEvent event) {
        if (event.getType() == EventType.SLOT_RELEASED) return;
        inbox.computeIfAbsent(event.getUserId(), k -> new ArrayList<>())
             .add(event.getType() + ": " + event.getMessage());
    }

    public List<String> getForUser(int userId) {
        return new ArrayList<>(inbox.getOrDefault(userId, new ArrayList<>()));
    }
}