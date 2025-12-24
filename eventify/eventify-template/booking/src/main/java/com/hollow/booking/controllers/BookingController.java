package com.hollow.booking.controllers;

import com.hollow.booking.dto.BookingDTO;
import com.hollow.booking.dto.response.ErrorResponse;
import com.hollow.booking.dto.requests.RequestBooking;
import com.hollow.booking.services.impl.BookingServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Booking Controller", description = "Контроллер по управлению бронированием")
public class BookingController {

    private final BookingServiceImpl bookingService;

    @ApiResponse(responseCode = "200",
            description = "Успех.",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = BookingDTO.class))))
    @GetMapping("/bookings")
    @Operation(summary = "Получение моих бронирований")
    public ResponseEntity<List<BookingDTO>> getBooking(
            @Parameter(description = "Данные пользователя. Достается его логин.")
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.OK).body(bookingService.findBookingByUsername(userDetails.getUsername()));
    }

    @ApiResponse(responseCode = "201",
            description = "Успех.",
            content = @Content(schema = @Schema(implementation = BookingDTO.class)))
    @PostMapping("/bookings")
    @Operation(summary = "Создание бронирования")
    public ResponseEntity<BookingDTO> create(
            @Parameter(description = "Тело запроса для бронирования.", required = true)
            @RequestBody @Validated RequestBooking request,
            @Parameter(description = "Данные пользователя. Достается его логин.")
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.save(request, userDetails.getUsername()));
    }

    @ApiResponse(responseCode = "204",
            description = "Успех.")
    @ApiResponse(responseCode = "404",
            description = "Бронь не найдена.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @DeleteMapping("/bookings/{id}")
    @PreAuthorize("@ownerCheck.isOwner(#id, authentication)")
    @Operation(summary = "Отмена бронирования", description = "Может отменить только владелец брони.")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Id бронирования для удаления.", required = true)
            @PathVariable int id) {
        bookingService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @ApiResponse(responseCode = "200",
            description = "Успех.",
            content = @Content(
                    array = @ArraySchema(schema = @Schema(implementation = BookingDTO.class))
            ))
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/bookings")
    @Operation(summary = "Получение всех броней.", description = "Только для администратора.")
    public Page<BookingDTO> getAllBooking(
            @Parameter(description = "Используется для пагинации.", required = true)
            Pageable pageable,
            @Parameter(description = "id мероприятия. Используется для фильтрации по мероприятию.")
            @RequestParam(value = "eventId", required = false) Integer eventId,
            @Parameter(description = "Используется для того, чтобы найти не подтвержденные бронирования.")
            @RequestParam(value = "unconfirmedOnly", required = false, defaultValue = "false") boolean unconfirmedOnly) {
        return ResponseEntity.status(HttpStatus.OK).body(bookingService.findAll(pageable, eventId, unconfirmedOnly)).getBody();
    }

    @ApiResponse(responseCode = "200", description = "Успех.")
    @ApiResponse(responseCode = "404",
            description = "Бронь не найдена.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/admin/bookings/{id}/confirm")
    @Operation(summary = "Подтверждение брони.", description = "Только для администратора.")
    public ResponseEntity<Void> confirm(
            @Parameter(description = "id бронирования.", required = true)
            @PathVariable int id) {
        bookingService.confirm(id);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @ApiResponse(responseCode = "204", description = "Успех.")
    @ApiResponse(responseCode = "404",
            description = "Не удалось удалить бронь.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/admin/bookings/{id}")
    @Operation(summary = "Удаление бронирования", description = "Только для администратора.")
    public ResponseEntity<Void> deleteForAdmin(
            @Parameter(description = "id бронирования.", required = true)
            @PathVariable int id) {
        bookingService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
