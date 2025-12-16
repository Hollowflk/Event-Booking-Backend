package com.hollow.booking.controllers;

import com.hollow.booking.dto.BookingDTO;
import com.hollow.booking.dto.requests.RequestBooking;
import com.hollow.booking.services.impl.BookingServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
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

    @GetMapping("/bookings")
    @Operation(summary = "Получение моих бронирований")
    public ResponseEntity<List<BookingDTO>> getBooking(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.OK).body(bookingService.findBookingByUsername(userDetails.getUsername()));
    }

    @PostMapping("/bookings")
    @Operation(summary = "Создание бронирования")
    public ResponseEntity<BookingDTO> create(@RequestBody @Validated RequestBooking request,
                                             @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.save(request, userDetails.getUsername()));
    }

    @DeleteMapping("/bookings/{id}")
    @PreAuthorize("@ownerCheck.isOwner(#id, authentication)")
    @Operation(summary = "Отмена бронирования", description = "Может отменить только владелец брони.")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        bookingService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/bookings")
    @Operation(summary = "Получение всех броней.", description = "Только для администратора.")
    public Page<BookingDTO> getAllBooking(Pageable pageable,
                                          @RequestParam(value = "eventId", required = false) Integer eventId,
                                          @RequestParam(value = "unconfirmedOnly", required = false, defaultValue = "false") boolean unconfirmedOnly) {
        return ResponseEntity.status(HttpStatus.OK).body(bookingService.findAll(pageable, eventId, unconfirmedOnly)).getBody();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/admin/bookings/{id}/confirm")
    @Operation(summary = "Подтверждение брони.", description = "Только для администратора.")
    public ResponseEntity<Void> confirm(@PathVariable int id) {
        bookingService.confirm(id);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/admin/bookings/{id}")
    @Operation(summary = "Удаление бронирования", description = "Только для администратора.")
    public ResponseEntity<Void> deleteForAdmin(@PathVariable int id) {
        bookingService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
