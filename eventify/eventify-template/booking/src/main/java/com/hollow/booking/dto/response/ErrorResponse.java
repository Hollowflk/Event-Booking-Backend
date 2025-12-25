package com.hollow.booking.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Обычный ответ с ошибкой")
public class ErrorResponse {

    @Schema(description = "Код ошибки", example = "401")
    private String error;

    @Schema(description = "Описание ошибки", example = "Вы не авторизованы.")
    private String message;
}
