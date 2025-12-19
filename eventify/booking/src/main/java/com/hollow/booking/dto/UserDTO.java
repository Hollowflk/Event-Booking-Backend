package com.hollow.booking.dto;

import com.hollow.booking.enums.UsersRole;

import java.util.UUID;

public record UserDTO(
        UUID id,
        String username,
        UsersRole usersRole
) {
}
