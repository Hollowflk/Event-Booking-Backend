package com.hollow.booking.dto;

import com.hollow.booking.enums.UsersRole;

import java.time.LocalDate;

public record UserDTO(
        int id,
        String username,
        UsersRole usersRole,
        String firstName,
        String lastName,
        String patronymic,
        LocalDate birthday,
        String email
) {
}
