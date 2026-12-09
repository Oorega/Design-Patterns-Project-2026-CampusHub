package com.campushub.booking;

public class StudySessionBuilder extends ReservationBuilder {
    @Override
    public void buildDuration() {
        request.setEndTime(request.getStartTime().plusHours(1));
    }

    @Override
    public void buildPurpose() {
        request.setPurpose("Study Session");
    }

    @Override
    public void buildApprovals() {
        request.setSafetyReviewNeeded(false);
        request.setAdminApprovalNeeded(false);
    }
}
