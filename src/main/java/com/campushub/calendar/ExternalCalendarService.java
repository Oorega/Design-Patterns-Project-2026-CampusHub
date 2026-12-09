package com.campushub.calendar;

public class ExternalCalendarService {

    public void addEntry(String title, long startEpochSeconds, int durationMinutes) {
        System.out.println("External calender: added \"" + title + "\" at " + startEpochSeconds + " (epoch s) for " + durationMinutes + " min");
    }
}
