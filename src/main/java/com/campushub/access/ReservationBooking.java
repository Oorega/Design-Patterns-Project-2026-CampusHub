package com.campushub.access;

import com.campushub.database.model.User;
import java.time.LocalDateTime;

public interface ReservationBooking {
    boolean book(User user, int resourceId, LocalDateTime start, LocalDateTime end, String purpose);
}
