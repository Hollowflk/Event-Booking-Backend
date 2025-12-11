package com.hollow.booking.dto;

import com.hollow.booking.enums.ConfirmStatus;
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
        ConfirmStatus confirm,
        LocalDateTime createdAt,
        LocalDateTime expiryTime) {
}
