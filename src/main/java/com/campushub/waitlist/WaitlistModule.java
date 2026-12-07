package com.campushub.waitlist;

public class WaitlistModule {

    private static boolean initialized = false;

    public static synchronized void init() {
        if (initialized) return;
        ReservationEventPublisher publisher = ReservationEventPublisher.getInstance();
        publisher.subscribe(new NotificationObserver());
        publisher.subscribe(new WaitlistPromotionObserver());
        initialized = true;
    }
}