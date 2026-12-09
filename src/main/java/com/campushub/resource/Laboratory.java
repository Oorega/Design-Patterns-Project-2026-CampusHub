package com.campushub.resource;

import com.campushub.reservation.strategies.ConflictCheckStrategy;
import com.campushub.reservation.strategies.LabBufferConflictStrategy;

public class Laboratory extends BookableResource {

    public Laboratory(String name) {
        super(name);
    }

    @Override
    public String getTypeName() {
        return "Laboratory";
    }

    @Override
    public ConflictCheckStrategy getConflictStrategy() {
        return new LabBufferConflictStrategy();
    }

    @Override
    public boolean needsSafetyReview() {
        return true;
    }

    @Override
    public boolean needsAdminApproval() {
        return true;
    }
}
