package com.hollow.booking.dto.requests;

import java.time.LocalDateTime;

public record EventCreateRequest(
        String title,
        String description,
        LocalDateTime dateTime,
        int totalTickets
) {
}
