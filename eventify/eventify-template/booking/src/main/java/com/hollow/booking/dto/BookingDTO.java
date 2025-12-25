package com.hollow.booking.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@Schema(description = "DTO класса booking")
public record BookingDTO(

        @Schema(description = "id бронирования.",
                example = "1")
        int id,

        @Schema(description = "userId пользователя.",
                example = "3dc78f7c-97ed-440e-bacb-a574c5b9722f")
        UUID userId,

        @Schema(description = "Хранит eventDto, к которому был привязан во время бронирования.",
                exampleClasses = EventsDTO.class)
        EventsDTO event,

        @Schema(description = "Электронная почта пользователя.", example = "user@gmail.com")
        String customerEmail,

        @Schema(description = "Сколько билетов было зарезервировано.", example = "7")
        int ticketCount,

        @Schema(description = "Статус подтверждения.", example = "false")
        boolean confirmed,

        @Schema(description = "Дата создания бронирования.",
                example = "2025-12-17T10:25")
        LocalDateTime createdAt,

        @Schema(description = "Крайний срок подтверждения администратором. Дается неделя на подтверждение.",
                example = "2025-12-24T10:25")
        LocalDateTime expiryTime) {
}
