package com.campushub.reservation.strategies;

import com.campushub.database.model.Reservation;
import java.time.LocalDateTime;
import java.util.List;

public class LabBufferConflictStrategy implements ConflictCheckStrategy {
    private static final int BUFFER_MINUTES = 15;

    @Override
    public boolean hasConflict(Reservation newRes, List<Reservation> existingReservations) {
        LocalDateTime bufferedEnd = newRes.getEndTime().plusMinutes(BUFFER_MINUTES);

        for (Reservation existing : existingReservations) {
            if (existing.getStatus().equals("CANCELLED") || existing.getStatus().equals("REJECTED")) {
                continue;
            }
            if (newRes.getStartTime().isBefore(existing.getEndTime()) && 
                bufferedEnd.isAfter(existing.getStartTime())) {
                return true;
            }
        }
        return false;
    }
}