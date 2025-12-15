package com.hollow.booking.dto;

public record AuthResponse(
        String token,
        String role) {
}
