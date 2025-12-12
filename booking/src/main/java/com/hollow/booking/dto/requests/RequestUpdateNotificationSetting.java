package com.hollow.booking.dto.requests;

public record RequestUpdateNotificationSetting(
        boolean notifyNewEvents,
        boolean notifyUpcoming,
        int notifyBeforeHours
) {

}
