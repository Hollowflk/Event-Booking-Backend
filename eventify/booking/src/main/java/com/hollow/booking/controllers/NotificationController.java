package com.hollow.booking.controllers;

import com.hollow.booking.dto.response.ErrorResponse;
import com.hollow.booking.dto.NotificationSettingDTO;
import com.hollow.booking.dto.requests.RequestUpdateNotificationSetting;
import com.hollow.booking.services.impl.UserServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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

    @ApiResponse(responseCode = "200",
            description = "Успех.",
            content = @Content(schema = @Schema(implementation = NotificationSettingDTO.class)))
    @ApiResponse(responseCode = "404",
            description = "Не удалось найти настройки.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/user/notifications")
    @Operation(summary = "Получить настройки")
    public ResponseEntity<NotificationSettingDTO> getNotificationSetting(
            @Parameter(description = "Данные пользователя.")
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.OK).body(userService.getSetting(userDetails.getUsername()));
    }

    @ApiResponse(responseCode = "200",
            description = "Успех.",
            content = @Content(schema = @Schema(implementation = NotificationSettingDTO.class)))
    @ApiResponse(responseCode = "404",
            description = "Не удалось найти настройки.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PutMapping("/user/notifications")
    @Operation(summary = "Обновляет настройки пользователя")
    public ResponseEntity<NotificationSettingDTO> updateNotificationSetting(
            @Parameter(description = "Тело запроса для изменения.", required = true)
            @RequestBody @Validated RequestUpdateNotificationSetting request,
            @Parameter(description = "Данные пользователя.")
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.OK).body(userService.updateSetting(userDetails.getUsername(), request));
    }

    @ApiResponse(responseCode = "200", description = "Успех")
    @ApiResponse(responseCode = "404",
            description = "Не удалось найти настройки.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @DeleteMapping("/user/notifications")
    @Operation(summary = "Сброс настроек")
    public ResponseEntity<Void> resetSetting(
            @Parameter(description = "Данные пользователя.")
            @AuthenticationPrincipal UserDetails userDetails) {
        userService.resetSetting(userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
