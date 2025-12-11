package com.hollow.booking.dto.requests;

import java.time.LocalDate;
import java.time.LocalTime;

public record RequestEvent(
        String title,
        String description,
        LocalDate date,
        LocalTime time,
        int places
) {
}
