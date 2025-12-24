package com.hollow.booking.dto.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

@Schema(description = "Запрос на обновление мероприятия.")
public record EventUpdateRequest(

        @Schema(description = "Обновленное название мероприятия.",
                example = "Мастер-класс по React")
        @NotEmpty(message = "Строка не может быть пуста")
        String title,

        @Schema(description = "Обновленное описание мероприятия.",
                example = "Практический мастер-класс по созданию современных веб-приложений с использованием React.")
        @NotEmpty(message = "Строка не может быть пуста")
        String description,

        @Schema(description = "Обновленное дата и время мероприятия.",
                example = "2025-12-17T10:25")
        @NotNull(message = "Строка не может быть пуста")
        OffsetDateTime dateTime,

        @Schema(description = "Обновленное количество билетов на мероприятие.",
                example = "30")
        @Min(value = 1)
        int totalTickets,

        @Schema(description = "Обложка мероприятия. Указывается ссылка на картинку.", nullable = true)
        String coverUrl
) {
}
