package com.campushub.resource;

import com.campushub.reservation.strategies.ConflictCheckStrategy;

public abstract class BookableResource {

    private final String name;

    public BookableResource(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public abstract String getTypeName();

    public abstract ConflictCheckStrategy getConflictStrategy();

    public abstract boolean needsSafetyReview();

    public abstract boolean needsAdminApproval();

    public void describe() {
        System.out.println("Resource ready: " + name + " (" + getTypeName() + ")");
    }
}
