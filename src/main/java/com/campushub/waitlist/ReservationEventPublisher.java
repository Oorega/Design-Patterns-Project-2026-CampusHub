package com.campushub.waitlist;

import java.util.ArrayList;
import java.util.List;

public class ReservationEventPublisher {
    private static ReservationEventPublisher instance;
    private final List<ReservationObserver> observers = new ArrayList<>();

    private ReservationEventPublisher() {}

    public static synchronized ReservationEventPublisher getInstance() {
        if (instance == null) instance = new ReservationEventPublisher();
        return instance;
    }

    public void subscribe(ReservationObserver observer) {
        observers.add(observer);
    }

    public void unsubscribe(ReservationObserver observer) {
        observers.remove(observer);
    }

    public void publish(ReservationEvent event) {
        for (ReservationObserver o : new ArrayList<>(observers)) {
            o.onEvent(event);
        }
    }
}