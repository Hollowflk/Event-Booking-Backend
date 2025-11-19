package com.hollow.booking.services.impl;

import com.hollow.booking.dto.UserDTO;
import com.hollow.booking.entity.User;
import com.hollow.booking.exceptions.UserNotFoundException;
import com.hollow.booking.mapper.UserMapper;
import com.hollow.booking.repository.UserRepository;
import com.hollow.booking.services.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository repository;
    private final UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public UserDTO findById(int id) {
        log.info("Поиск пользователя по id {}", id);
        return userMapper.toDto(repository.findById(id).orElseThrow(() -> new UserNotFoundException("Пользователь не найден")));
    }

    @Override
    @Transactional
    public UserDTO save(User user) {
        log.info("Сохраннение пользователя.");
        repository.save(user);
        return userMapper.toDto(user);
    }
}
