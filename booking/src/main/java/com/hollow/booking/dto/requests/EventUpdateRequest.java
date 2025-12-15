package com.hollow.booking.dto.requests;

import java.time.OffsetDateTime;

public record EventUpdateRequest(
        String title,
        String description,
        OffsetDateTime dateTime,
        int totalTickets
) {
}
