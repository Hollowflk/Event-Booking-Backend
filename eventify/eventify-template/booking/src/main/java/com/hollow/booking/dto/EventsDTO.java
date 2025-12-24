package com.hollow.booking.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
@Schema(description = "DTO класса event")
public record EventsDTO(

        @Schema(description = "id мероприятия.", example = "1")
        int id,

        @Schema(description = "Название мероприятия.",
                example = "Мастер-класс по React")
        String title,

        @Schema(description = "Описание мероприятия.",
                example = "Практический мастер-класс по созданию современных веб-приложений с использованием React.")
        String description,

        @Schema(description = "Время проведения мероприятия.",
                example = "2025-12-17T10:25")
        LocalDateTime dateTime,

        @Schema(description = "Всего билетов для бронирования", example = "100")
        int totalTickets,

        @Schema(description = "Доступные билеты для бронирования.", example = "87")
        int availableTickets,

        @Schema(description = "Мероприятие доступно ?.", example = "true")
        boolean isAvailable,

        @Schema(description = "Обложка мероприятия.", nullable = true)
        String coverUrl) {
}
