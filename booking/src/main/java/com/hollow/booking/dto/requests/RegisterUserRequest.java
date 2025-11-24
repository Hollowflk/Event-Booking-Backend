package com.hollow.booking.dto.requests;

public record RegisterUserRequest(
        String username,
        String password
) {
}
