package com.hollow.booking.mapper;

import com.hollow.booking.dto.UserDTO;
import com.hollow.booking.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class UserMapper {

    public UserDTO toDto(User user) {
        log.info("Преобразование user -> userDto");
        return new UserDTO(
                user.getId(),
                user.getUsername(),
                user.getRole()
        );
    }

    public User toEntity(UserDTO userDTO) {
        log.info("Преобразование userDto -> user");
        return new User(
                userDTO.id(),
                userDTO.username(),
                userDTO.usersRole()
        );
    }
}
