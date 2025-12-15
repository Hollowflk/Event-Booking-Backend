package com.hollow.booking.services.impl;

import com.hollow.booking.dto.UserDTO;
import com.hollow.booking.dto.requests.RegisterUserRequest;
import com.hollow.booking.entity.User;
import com.hollow.booking.enums.UsersRole;
import com.hollow.booking.mapper.NotificationMapper;
import com.hollow.booking.mapper.UserMapper;
import com.hollow.booking.repository.NotificationRepository;
import com.hollow.booking.repository.UserRepository;
import com.hollow.booking.task.ScheduleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.quartz.SchedulerException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class UserServiceImplTest {

    private UserServiceImpl userService;
    private final UserRepository userRepository = Mockito.mock(UserRepository.class);
    private final PasswordEncoder passwordEncoder = Mockito.mock(PasswordEncoder.class);
    private final NotificationRepository notificationRepository = Mockito.mock(NotificationRepository.class);
    private final ScheduleService scheduleService = Mockito.mock(ScheduleService.class);
    private User user;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        userService = new UserServiceImpl(userRepository, passwordEncoder, new UserMapper(), notificationRepository, new NotificationMapper(), scheduleService);
        user = new User(userId, "user", "password", UsersRole.USER);
    }

    @Test
    @DisplayName("Поиск пользователя по id")
    void findById() {
        UUID id = UUID.randomUUID();
        UserDTO expected = new UserDTO(userId, "user", UsersRole.USER);
        when(userRepository.findById(id)).thenReturn(Optional.ofNullable(user));
        assertThat(userService.findById(id)).isEqualTo(expected);
        verify(userRepository, times(1)).findById(id);
    }

    @Test
    @DisplayName("Сохранение пользователя")
    void save() {
        RegisterUserRequest request = new RegisterUserRequest("username", "password");
        userService.save(request);
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Получение роли пользователя")
    void getUserRole() {
        Authentication authentication = Mockito.mock(Authentication.class);
        List<GrantedAuthority> authorityList = List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
        when(authentication.getAuthorities()).thenReturn((Collection) authorityList);
        assertThat(userService.getUserRole(authentication)).isEqualTo("ADMIN");
    }
}