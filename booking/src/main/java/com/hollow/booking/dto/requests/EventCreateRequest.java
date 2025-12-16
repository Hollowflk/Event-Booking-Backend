package com.hollow.booking.dto.requests;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record EventCreateRequest(

        @NotEmpty(message = "Строка не может быть пуста")
        String title,

        @NotEmpty(message = "Строка не может быть пуста")
        String description,

        @NotNull(message = "Строка не может быть пуста")
        LocalDateTime dateTime,

        @Min(value = 1)
        int totalTickets
) {
}
