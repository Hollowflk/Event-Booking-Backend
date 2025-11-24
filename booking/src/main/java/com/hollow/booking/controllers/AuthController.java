package com.hollow.booking.controllers;

import com.hollow.booking.dto.requests.RegisterUserRequest;
import com.hollow.booking.dto.requests.UserLoginRequest;
import com.hollow.booking.services.impl.UserServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
@Tag(name = "Auth Controller", description = "Контроллер по управлению регистрацией и авторизацией.")
public class AuthController {

    private final UserServiceImpl userService;
    private final AuthenticationManager authenticationManager;

    @PostMapping("/login")
    @Operation(summary = "Авторизация пользователя")
    public ResponseEntity<?> login(@RequestBody UserLoginRequest request) {
        Authentication authenticationRequest = UsernamePasswordAuthenticationToken.unauthenticated(
                request.username(),
                request.password()
        );
        authenticationManager.authenticate(authenticationRequest);
        return ResponseEntity.status(HttpStatus.OK).build();
    }


    @PostMapping("/register")
    @Operation(summary = "Регистрация пользователя.")
    public ResponseEntity<?> register(@RequestBody RegisterUserRequest request) {
        userService.save(request);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
