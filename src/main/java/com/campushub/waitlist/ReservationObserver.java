package com.campushub.waitlist;

public interface ReservationObserver {
    void onEvent(ReservationEvent event);
}