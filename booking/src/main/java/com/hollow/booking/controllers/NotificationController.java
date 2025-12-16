package com.hollow.booking.controllers;

import com.hollow.booking.dto.NotificationSettingDTO;
import com.hollow.booking.dto.requests.RequestUpdateNotificationSetting;
import com.hollow.booking.services.impl.UserServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "Notification Controller", description = "Контроллер по управлению уведомлениями")
@RequiredArgsConstructor
public class NotificationController {

    private final UserServiceImpl userService;

    @GetMapping("/user/notifications")
    @Operation(summary = "Получить настройки")
    public ResponseEntity<NotificationSettingDTO> getNotificationSetting(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.OK).body(userService.getSetting(userDetails.getUsername()));
    }

    @PutMapping("/user/notifications")
    @Operation(summary = "Обновляет настройки пользователя")
    public ResponseEntity<NotificationSettingDTO> updateNotificationSetting(
            @RequestBody @Validated RequestUpdateNotificationSetting request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.OK).body(userService.updateSetting(userDetails.getUsername(), request));
    }

    @DeleteMapping("/user/notifications")
    @Operation(summary = "Сброс настроек")
    public ResponseEntity<Void> resetSetting(@AuthenticationPrincipal UserDetails userDetails) {
        userService.resetSetting(userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
