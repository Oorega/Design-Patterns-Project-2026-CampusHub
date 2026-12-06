package com.campushub.waitlist;

import com.campushub.approval.ApprovalService;
import com.campushub.services.ReservationService;

public class WaitlistModule {

    private static boolean initialized = false;

    public static synchronized WaitlistService init(ReservationService reservationService,
                                                    ApprovalService approvalService) {
        WaitlistService waitlistService = new WaitlistService(reservationService, approvalService);
        if (!initialized) {
            ReservationEventPublisher publisher = ReservationEventPublisher.getInstance();
            publisher.subscribe(NotificationObserver.getInstance());
            publisher.subscribe(new WaitlistPromotionObserver(waitlistService, reservationService.getReservationDAO()));
            initialized = true;
        }
        return waitlistService;
    }
}