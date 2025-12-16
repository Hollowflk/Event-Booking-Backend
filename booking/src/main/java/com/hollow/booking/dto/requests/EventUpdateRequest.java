package com.hollow.booking.dto.requests;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

public record EventUpdateRequest(

        @NotEmpty(message = "Строка не может быть пуста")
        String title,

        @NotEmpty(message = "Строка не может быть пуста")
        String description,

        @NotNull(message = "Строка не может быть пуста")
        OffsetDateTime dateTime,

        @Min(value = 1)
        int totalTickets
) {
}
