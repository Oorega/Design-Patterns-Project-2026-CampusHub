
package com.campushub.database.model;

public class ReservationResource {

    private int reservationId;
    private int resourceId;

    public ReservationResource(int reservationId, int resourceId) {
        this.reservationId = reservationId;
        this.resourceId = resourceId;
    }

    public int getReservationId() {
        return reservationId;
    }

    public int getResourceId() {
        return resourceId;
    }
}
