package com.hollow.booking.dto.requests;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RequestUpdateNotificationSetting(

        @NotNull(message = "Поле не должно быть пустым")
        Boolean notifyNewEvents,

        @NotNull(message = "Поле не должно быть пустым")
        Boolean notifyUpcoming,

        @Min(value = 1, message = "Значение не должно быть меньше одного")
        int notifyBeforeHours
) {

}
