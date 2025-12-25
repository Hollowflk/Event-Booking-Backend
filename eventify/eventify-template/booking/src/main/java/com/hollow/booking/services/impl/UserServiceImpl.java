package com.hollow.booking.services.impl;

import com.hollow.booking.dto.NotificationSettingDTO;
import com.hollow.booking.dto.UserDTO;
import com.hollow.booking.dto.requests.RegisterUserRequest;
import com.hollow.booking.dto.requests.RequestUpdateNotificationSetting;
import com.hollow.booking.entity.NotificationSetting;
import com.hollow.booking.entity.User;
import com.hollow.booking.enums.UsersRole;
import com.hollow.booking.exceptions.UserNotFoundException;
import com.hollow.booking.mapper.NotificationMapper;
import com.hollow.booking.mapper.UserMapper;
import com.hollow.booking.repository.NotificationRepository;
import com.hollow.booking.repository.UserRepository;
import com.hollow.booking.services.UserService;
import com.hollow.booking.task.ScheduleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;
    private final ScheduleService scheduleService;

    @Override
    @Transactional(readOnly = true)
    public UserDTO findById(UUID id) {
        log.info("Поиск пользователя по id {}", id);
        return userMapper.toDto(userRepository.findById(id).orElseThrow(() ->
                new UserNotFoundException("Пользователь не найден")));
    }

    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElseThrow(() ->
                new UserNotFoundException("Пользователь не найден"));
    }

    @Override
    @Transactional
    public UserDTO save(RegisterUserRequest request) {
        log.info("Сохранение пользователя.");
        if (request.email() == null || request.email().isBlank())
            throw new IllegalArgumentException("Введите имя почту.");
        if (request.password() == null || request.password().isBlank())
            throw new IllegalArgumentException("Введите пароль.");

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(UsersRole.USER);

        NotificationSetting notificationSetting = new NotificationSetting();
        notificationSetting.setUser(user);
        notificationSetting.setId(UUID.randomUUID());
        notificationSetting.setNotificationAboutNewEvent(false);
        notificationSetting.setRemindAboutEvent(false);
        notificationSetting.setRemindHour(1);

        user.setSetting(notificationSetting);

        userRepository.save(user);
        notificationRepository.save(notificationSetting);

        return userMapper.toDto(user);
    }

    @Override
    public String getUserRole(Authentication authentication) {
        List<GrantedAuthority> authorities = (List<GrantedAuthority>) authentication.getAuthorities();
        String userRole = authorities.getFirst().getAuthority().substring(5);
        log.info("РОЛЬ:{}", userRole);
        return userRole;
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationSettingDTO getSetting(String username) {
        log.info("Получение настроек пользователя");
        User user = findUser(username);
        return notificationMapper.toDto(user.getSetting());
    }

    @Override
    @Transactional
    public NotificationSettingDTO updateSetting(String username, RequestUpdateNotificationSetting request) {
        log.info("Обновление настроек пользователя");
        User user = findUser(username);
        NotificationSetting setting = user.getSetting();
        setting.setNotificationAboutNewEvent(request.notifyNewEvents());
        setting.setRemindAboutEvent(request.notifyUpcoming());
        setting.setRemindHour(request.notifyBeforeHours());
        if (request.notifyUpcoming()) {
            scheduleService.doSchedulerAll(user);
        } else {
            scheduleService.canselNotification(user.getId().toString());
        }
        user.setSetting(setting);
        userRepository.save(user);
        return notificationMapper.toDto(setting);
    }

    @Override
    @Transactional
    public void resetSetting(String username) {
        User user = findUser(username);
        user.getSetting().setNotificationAboutNewEvent(false);
        user.getSetting().setRemindAboutEvent(false);
        user.getSetting().setRemindHour(1);
        scheduleService.canselNotification(user.getId().toString());
        userRepository.save(user);
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("Пользователь не найден!"));
    }
}
