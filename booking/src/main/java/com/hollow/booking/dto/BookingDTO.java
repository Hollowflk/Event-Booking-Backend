package com.hollow.booking.dto;

import com.hollow.booking.enums.ConfirmStatus;

import java.time.LocalDateTime;

public record BookingDTO(int id, int userId, int eventsId,
                         int bookingPlaces, LocalDateTime timeCreate, LocalDateTime confirmationTime,
                         ConfirmStatus confirmStatus) {
}
