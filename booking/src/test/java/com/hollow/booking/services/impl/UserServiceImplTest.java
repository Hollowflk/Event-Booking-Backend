package com.hollow.booking.services.impl;

import com.hollow.booking.dto.UserDTO;
import com.hollow.booking.entity.User;
import com.hollow.booking.enums.UsersRole;
import com.hollow.booking.mapper.UserMapper;
import com.hollow.booking.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class UserServiceImplTest {

    private UserServiceImpl userService;
    private final UserRepository userRepository = Mockito.mock(UserRepository.class);
    private User user;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userRepository, new UserMapper());
        user = new User(0, "user", UsersRole.USER, "user", "user", "user",
                LocalDate.of(2002, 11, 22), "user@mail.com");
    }

    @Test
    @DisplayName("Поиск пользователя по id")
    void findById() {
        int id = 0;
        UserDTO expected = new UserDTO(0, "user", UsersRole.USER, "user", "user", "user",
                LocalDate.of(2002, 11, 22), "user@mail.com");
        when(userRepository.findById(id)).thenReturn(Optional.ofNullable(user));
        assertThat(userService.findById(id)).isEqualTo(expected);
        verify(userRepository, times(1)).findById(id);
    }

    @Test
    void save() {
        userService.save(user);
        verify(userRepository, times(1)).save(user);
    }
}