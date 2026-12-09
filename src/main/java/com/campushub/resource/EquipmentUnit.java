package com.campushub.resource;

import com.campushub.reservation.strategies.ConflictCheckStrategy;
import com.campushub.reservation.strategies.StandardConflictStrategy;

public class EquipmentUnit extends BookableResource {

    public EquipmentUnit(String name) {
        super(name);
    }

    @Override
    public String getTypeName() {
        return "Equipment";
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
