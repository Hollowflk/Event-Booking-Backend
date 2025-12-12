package com.hollow.booking.dto;

import java.util.UUID;

public record NotificationSettingDTO(
        UUID id,
        UUID userId,
        boolean notifyNewEvents,
        boolean notifyUpcoming,
        int notifyBeforeHours
) {

}
