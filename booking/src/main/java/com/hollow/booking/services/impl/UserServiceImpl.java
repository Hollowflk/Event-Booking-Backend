package com.hollow.booking.services.impl;

import com.hollow.booking.dto.UserDTO;
import com.hollow.booking.dto.requests.RegisterUserRequest;
import com.hollow.booking.entity.User;
import com.hollow.booking.enums.UsersRole;
import com.hollow.booking.exceptions.UserNotFoundException;
import com.hollow.booking.mapper.UserMapper;
import com.hollow.booking.repository.UserRepository;
import com.hollow.booking.services.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public UserDTO findById(int id) {
        log.info("Поиск пользователя по id {}", id);
        return userMapper.toDto(userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("Пользователь не найден")));
    }

    @Override
    @Transactional
    public UserDTO save(RegisterUserRequest request) {
        log.info("Сохраннение пользователя.");
        if (request.username() == null || request.username().isBlank())
            throw new IllegalArgumentException("Введите имя пользователя.");
        if (request.password() == null || request.password().isBlank())
            throw new IllegalArgumentException("Введите пароль.");

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(UsersRole.USER);
        userRepository.save(user);
        return userMapper.toDto(user);
    }
}
