package com.hollow.booking.dto.requests;

public record RequestUpdateNotificationSetting(
        boolean notificationAboutNewEvent,
        boolean remindAboutEvent,
        int remindHour
) {

}
