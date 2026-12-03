
package com.campushub.database.model;

import java.time.LocalDateTime;

public class CheckIn {

    private int checkInId;
    private int reservationId;
    private boolean checkedIn;
    private LocalDateTime checkInTime;
    private String attendanceStatus;

    public CheckIn(int checkInId, int reservationId, boolean checkedIn,
                   LocalDateTime checkInTime, String attendanceStatus) {
        this.checkInId = checkInId;
        this.reservationId = reservationId;
        this.checkedIn = checkedIn;
        this.checkInTime = checkInTime;
        this.attendanceStatus = attendanceStatus;
    }

    public int getCheckInId() {
        return checkInId;
    }

    public int getReservationId() {
        return reservationId;
    }

    public boolean isCheckedIn() {
        return checkedIn;
    }

    public LocalDateTime getCheckInTime() {
        return checkInTime;
    }

    public String getAttendanceStatus() {
        return attendanceStatus;
    }
}
