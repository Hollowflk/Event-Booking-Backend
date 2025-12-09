package com.hollow.booking.dto.requests;

public record UserLoginRequest(
        String email,
        String password) {
}
