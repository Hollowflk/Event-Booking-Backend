package com.hollow.booking.mapper;

import com.hollow.booking.dto.NotificationSettingDTO;
import com.hollow.booking.entity.NotificationSetting;
import com.hollow.booking.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class NotificationMapper {

    public NotificationSettingDTO toDto(NotificationSetting notificationSetting) {
        log.info("Преобразование notificationSetting -> notificationSettingDTO");
        return new NotificationSettingDTO(
                notificationSetting.getId(),
                notificationSetting.getUser().getId(),
                notificationSetting.isNotificationAboutNewEvent(),
                notificationSetting.isRemindAboutEvent(),
                notificationSetting.getRemindHour()
        );
    }

    public NotificationSetting toEntity(NotificationSettingDTO notificationSettingDTO) {
        log.info("Преобразование notificationSettingDTO -> notificationSetting");
        User user = new User();
        user.setId(notificationSettingDTO.id());
        return new NotificationSetting(
                notificationSettingDTO.id(),
                user,
                notificationSettingDTO.notificationAboutNewEvent(),
                notificationSettingDTO.remindAboutEvent(),
                notificationSettingDTO.remindHour()

        );
    }
}
