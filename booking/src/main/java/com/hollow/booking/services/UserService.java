package com.hollow.booking.services;

import com.hollow.booking.dto.NotificationSettingDTO;
import com.hollow.booking.dto.UserDTO;
import com.hollow.booking.dto.requests.RegisterUserRequest;
import com.hollow.booking.dto.requests.RequestUpdateNotificationSetting;
import com.hollow.booking.entity.User;

import java.util.UUID;

public interface UserService {

    UserDTO findById(UUID id);
    User findByUsername(String username);
    UserDTO save(RegisterUserRequest request);
    NotificationSettingDTO getSetting(String username);
    NotificationSettingDTO updateSetting(String username, RequestUpdateNotificationSetting request);
    void resetSetting(String username);
}