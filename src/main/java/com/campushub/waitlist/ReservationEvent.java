package com.campushub.waitlist;

public class ReservationEvent {
    private final EventType type;
    private final int reservationId;
    private final int resourceId;
    private final int userId;
    private final String message;

    public ReservationEvent(EventType type, int reservationId, int resourceId, int userId, String message) {
        this.type = type;
        this.reservationId = reservationId;
        this.resourceId = resourceId;
        this.userId = userId;
        this.message = message;
    }

    public EventType getType() { return type; }
    public int getReservationId() { return reservationId; }
    public int getResourceId() { return resourceId; }
    public int getUserId() { return userId; }
    public String getMessage() { return message; }
}