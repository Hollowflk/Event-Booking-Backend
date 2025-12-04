package com.hollow.booking.dto;

import java.util.UUID;

public record NotificationSettingDTO(
        UUID id,
        UUID userId,
        boolean notificationAboutNewEvent,
        boolean remindAboutEvent,
        int remindHour
) {

}
