package com.campushub.reservation.strategies;

import com.campushub.database.model.Reservation;
import java.util.List;

public interface ConflictCheckStrategy {
    boolean hasConflict(Reservation newRes, List<Reservation> existingReservations);
}