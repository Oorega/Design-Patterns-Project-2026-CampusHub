package com.campushub.resource;

import com.campushub.reservation.strategies.ConflictCheckStrategy;
import com.campushub.reservation.strategies.StandardConflictStrategy;

public class StudyRoom extends BookableResource {

    public StudyRoom(String name) {
        super(name);
    }

    @Override
    public String getTypeName() {
        return "Study Room";
    }

    @Override
    public ConflictCheckStrategy getConflictStrategy() {
        return new StandardConflictStrategy();
    }

    @Override
    public boolean needsSafetyReview() {
        return false;
    }

    @Override
    public boolean needsAdminApproval() {
        return false;
    }
}
