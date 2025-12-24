package com.hollow.booking.dto.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Schema(description = "Запрос на создание мероприятия.")
public record EventCreateRequest(

        @Schema(description = "Название мероприятия.",
                example = "Мастер-класс по React")
        @NotEmpty(message = "Строка не может быть пуста")
        String title,

        @Schema(description = "Описание мероприятия.",
                example = "Практический мастер-класс по созданию современных веб-приложений с использованием React.")
        @NotEmpty(message = "Строка не может быть пуста")
        String description,

        @Schema(description = "Дата и время проведения мероприятия.",
                example = "2025-12-17T10:25")
        @NotNull(message = "Строка не может быть пуста")
        LocalDateTime dateTime,

        @Schema(description = "Всего билетов на мероприятие.",
                example = "100")
        @Min(value = 1)
        int totalTickets,

        @Schema(description = "Обложка мероприятия. Указывается ссылка на картинку.", nullable = true)
        String coverUrl
) {
}
