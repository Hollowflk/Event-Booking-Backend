package com.hollow.booking.controllers;

import com.hollow.booking.dto.AuthResponse;
import com.hollow.booking.dto.requests.RegisterUserRequest;
import com.hollow.booking.dto.requests.UserLoginRequest;
import com.hollow.booking.enums.UsersRole;
import com.hollow.booking.services.JwtService;
import com.hollow.booking.services.impl.UserServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
@Slf4j
@Tag(name = "Auth Controller", description = "Контроллер по управлению регистрацией и авторизацией.")
public class AuthController {

    private final UserServiceImpl userService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @PostMapping("/login")
    @Operation(summary = "Авторизация пользователя")
    public AuthResponse authenticateUser(@RequestBody UserLoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String jwtToken = jwtService.generateToken(userDetails.getUsername());
        String userRole = userService.getUserRole(authentication);
        return new AuthResponse(jwtToken, userRole);
    }

    @PostMapping("/register")
    @Operation(summary = "Регистрация пользователя.")
    public ResponseEntity<?> register(@RequestBody RegisterUserRequest request) {
        userService.save(request);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
