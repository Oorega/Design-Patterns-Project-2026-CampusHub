package com.campushub.reservation.strategies;

import com.campushub.database.model.Reservation;
import java.util.List;

public class StandardConflictStrategy implements ConflictCheckStrategy {
    @Override
    public boolean hasConflict(Reservation newRes, List<Reservation> existingReservations) {
        for (Reservation existing : existingReservations) {
            if (existing.getStatus().equals("CANCELLED") || existing.getStatus().equals("REJECTED")) {
                continue;
            }
            if (newRes.getStartTime().isBefore(existing.getEndTime()) && 
                newRes.getEndTime().isAfter(existing.getStartTime())) {
                return true; 
            }
        }
        return false;
    }
}