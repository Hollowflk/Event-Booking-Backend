package com.hollow.booking.dto.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Тело запроса на обновление настроек.")
public record RequestUpdateNotificationSetting(

        @Schema(description = "Уведомлять о новых мероприятиях ?", example = "false")
        @NotNull(message = "Поле не должно быть пустым")
        Boolean notifyNewEvents,

        @Schema(description = "Уведомлять за определенное время до мероприятия.", example = "true")
        @NotNull(message = "Поле не должно быть пустым")
        Boolean notifyUpcoming,

        @Schema(description = "Указывается время за которое нужно уведомить до начала мероприятия.", example = "3")
        @Min(value = 1, message = "Значение не должно быть меньше одного")
        @Max(value = 24, message = "Значение не должно быть больше 24")
        Integer notifyBeforeHours
) {

}
