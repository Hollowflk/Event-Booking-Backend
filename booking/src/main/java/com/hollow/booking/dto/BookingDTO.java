package com.hollow.booking.dto;

import com.hollow.booking.enums.ConfirmStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record BookingDTO(int id, UUID userId, int eventsId,
                         int bookingPlaces, LocalDateTime timeCreate, LocalDateTime confirmationTime,
                         ConfirmStatus confirmStatus) {
}
