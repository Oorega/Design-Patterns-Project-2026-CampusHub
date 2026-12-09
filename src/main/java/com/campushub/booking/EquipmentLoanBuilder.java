package com.campushub.booking;

public class EquipmentLoanBuilder extends ReservationBuilder {
    @Override
    public void buildDuration() {
        request.setEndTime(request.getStartTime().plusHours(1));
    }

    @Override
    public void buildPurpose() {
        request.setPurpose("Equipment loan");
    }

    @Override
    public void buildApprovals() {
        request.setSafetyReviewNeeded(false);
        request.setAdminApprovalNeeded(false);
    }
}
