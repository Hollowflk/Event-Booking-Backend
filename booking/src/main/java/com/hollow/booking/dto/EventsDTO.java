package com.hollow.booking.dto;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record EventsDTO(
        int id,
        String title,
        String description,
        LocalDateTime dateTime,
        int totalTickets,
        int availableTickets,
        boolean isAvailable) {
}
