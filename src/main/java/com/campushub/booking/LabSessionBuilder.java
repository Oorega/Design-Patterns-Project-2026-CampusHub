package com.campushub.booking;

public class LabSessionBuilder extends ReservationBuilder {
    @Override
    public void buildDuration() {
        request.setEndTime(request.getStartTime().plusHours(2));
    }

    @Override
    public void buildPurpose() {
        request.setPurpose("Lab Session");
    }

    @Override
    public void buildApprovals() {
        request.setSafetyReviewNeeded(true);
        request.setAdminApprovalNeeded(true);
    }
}
