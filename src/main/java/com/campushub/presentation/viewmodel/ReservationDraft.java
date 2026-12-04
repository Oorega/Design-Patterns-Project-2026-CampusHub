package com.campushub.presentation.viewmodel;

import java.time.LocalDate;
import java.time.LocalTime;

/** Pre-filled values handed from Search/Catalog/Waitlist to the Create Reservation screen. */
public record ReservationDraft(ResourceItem resource, LocalDate date, LocalTime start, LocalTime end) {
}
