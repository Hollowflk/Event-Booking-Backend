package com.hollow.booking.dto;

import com.hollow.booking.enums.UsersRole;

public record UserDTO(
        int id,
        String username,
        UsersRole usersRole
) {
}
