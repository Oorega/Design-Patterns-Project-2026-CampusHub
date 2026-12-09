package com.campushub.booking;

import java.time.LocalDateTime;

public abstract class ReservationBuilder {

    protected ReservationRequest request;

    public ReservationRequest getRequest() {
        return request;
    }

    public void createNewRequest(int userId, int resourceId, LocalDateTime start) {
        request = new ReservationRequest();
        request.setUserId(userId);
        request.setResourceId(resourceId);
        request.setStartTime(start);
    }

    public abstract void buildDuration();
    public abstract void buildPurpose();
    public abstract void buildApprovals();
}
