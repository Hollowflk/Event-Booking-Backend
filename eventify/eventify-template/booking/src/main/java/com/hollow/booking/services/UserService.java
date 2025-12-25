package com.hollow.booking.services;

import com.hollow.booking.dto.NotificationSettingDTO;
import com.hollow.booking.dto.UserDTO;
import com.hollow.booking.dto.requests.RegisterUserRequest;
import com.hollow.booking.dto.requests.RequestUpdateNotificationSetting;
import com.hollow.booking.entity.User;
import org.springframework.security.core.Authentication;

import java.util.UUID;

public interface UserService {

    UserDTO findById(UUID id);
    User findByUsername(String username);
    UserDTO save(RegisterUserRequest request);
    String getUserRole(Authentication authentication);
    NotificationSettingDTO getSetting(String username);
    NotificationSettingDTO updateSetting(String username, RequestUpdateNotificationSetting request);
    void resetSetting(String username);
}