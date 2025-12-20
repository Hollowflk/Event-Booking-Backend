package com.hollow.booking.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "DTO класса notificationSetting")
public record NotificationSettingDTO(

        @Schema(description = "Id настроек.", example = "6f3a953d-8093-44ab-ba75-96e731c7b301")
        UUID id,

        @Schema(description = "Id пользователя которому принадлежат настройки.", example = "3dc78f7c-97ed-440e-bacb-a574c5b9722f")
        UUID userId,

        @Schema(description = "Уведомлять о новых мероприятиях ?", example = "false")
        boolean notifyNewEvents,

        @Schema(description = "Уведомлять за определенное количество времени до начала мероприятия.", example = "true")
        boolean notifyUpcoming,

        @Schema(description = "Указывается время за которое нужно уведомить до начала мероприятия.", example = "3")
        Integer notifyBeforeHours
) {

}
