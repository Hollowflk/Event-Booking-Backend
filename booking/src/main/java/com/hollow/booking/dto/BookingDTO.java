package com.hollow.booking.dto;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record BookingDTO(
        int id,
        UUID userId,
        EventsDTO event,
        String customerEmail,
        int ticketCount,
        boolean confirmed,
        LocalDateTime createdAt,
        LocalDateTime expiryTime) {
}
