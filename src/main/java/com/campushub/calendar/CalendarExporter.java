package com.campushub.calendar;

import com.campushub.database.model.Reservation;

public interface CalendarExporter {
    void exportReservation(Reservation reservation, String resourceName);
}
