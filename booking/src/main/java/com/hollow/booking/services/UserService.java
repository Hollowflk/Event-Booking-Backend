package com.hollow.booking.services;

import com.hollow.booking.dto.UserDTO;
import com.hollow.booking.dto.requests.RegisterUserRequest;
import com.hollow.booking.entity.User;

public interface UserService {

    UserDTO findById(int id);
    UserDTO save(RegisterUserRequest request);
}
