package com.campushub.booking;

import java.time.LocalDateTime;

public class ReservationDirector {

    private ReservationBuilder builder;

    public void setBuilder(ReservationBuilder builder) {
        this.builder = builder;
    }

    public ReservationRequest getRequest() {
        return builder.getRequest();
    }

    public void constructRequest(int userId, int resourceId, LocalDateTime start) {
        builder.createNewRequest(userId, resourceId, start);
        builder.buildDuration();
        builder.buildPurpose();
        builder.buildApprovals();
    }
}
