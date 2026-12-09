package com.campushub.calendar;

import com.campushub.database.model.Reservation;
import java.time.Duration;
import java.time.ZoneId;

public class CalendarAdapter implements CalendarExporter {

    private final ExternalCalendarService externalCalender;

    public CalendarAdapter(ExternalCalendarService externalCalender) {
        this.externalCalender = externalCalender;
    }

    @Override
    public void exportReservation(Reservation reservation, String resourceName) {
        System.out.println("Converting reservation #" + reservation.getReservationId() + " to an external calender entry");
        long start = reservation.getStartTime().atZone(ZoneId.systemDefault()).toEpochSecond();
        int minutes = (int) Duration.between(reservation.getStartTime(), reservation.getEndTime()).toMinutes();
        externalCalender.addEntry(resourceName + " - " + reservation.getPurpose(), start, minutes);
    }
}
