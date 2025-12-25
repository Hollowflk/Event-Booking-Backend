package com.hollow.booking.security;

import com.hollow.booking.entity.Booking;
import com.hollow.booking.exceptions.BookingNotFoundException;
import com.hollow.booking.exceptions.UserIsNotOwnerBookingException;
import com.hollow.booking.exceptions.UserNotFoundException;
import com.hollow.booking.repository.BookingRepository;
import com.hollow.booking.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component("ownerCheck")
@Slf4j
public class BookingOwnerCheck {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookingRepository bookingRepository;

    public boolean isOwner(int bookingId, Authentication authentication) {
        UUID userId = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UserNotFoundException("Пользователь не найден."))
                .getId();
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Бронь не найдена."));

        boolean result = booking.getUser().getId().equals(userId);
        if (!result) {
            throw new UserIsNotOwnerBookingException("Пользователь не является владельцем бронирования.");
        }
        log.info("Проверка владельца брони: {}", result);
        return result;
    }
}
