package com.hollow.booking.dto.requests;

public record RegisterUserRequest(
        String email,
        String password
) {
}
