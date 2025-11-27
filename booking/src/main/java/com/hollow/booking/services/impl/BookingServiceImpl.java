package com.hollow.booking.services.impl;

import com.hollow.booking.dto.BookingDTO;
import com.hollow.booking.dto.requests.RequestBooking;
import com.hollow.booking.entity.Events;
import com.hollow.booking.entity.User;
import com.hollow.booking.enums.ConfirmStatus;
import com.hollow.booking.exceptions.BookingNotFoundException;
import com.hollow.booking.entity.Booking;
import com.hollow.booking.exceptions.EventsNotFoundException;
import com.hollow.booking.exceptions.UserNotFoundException;
import com.hollow.booking.mapper.BookingMapper;
import com.hollow.booking.repository.BookingRepository;
import com.hollow.booking.repository.EventsRepository;
import com.hollow.booking.repository.UserRepository;
import com.hollow.booking.services.BookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final EventsRepository eventsRepository;
    private final BookingMapper bookingMapper;

    @Override
    @Transactional(readOnly = true)
    public List<BookingDTO> findAll() {
        log.info("Поиск всех броней");
        return bookingRepository.findAll().stream()
                .map(bookingMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BookingDTO findById(int id) {
        log.info("Поиск брони по id {}", id);
        return bookingMapper.toDTO(bookingRepository.findById(id).orElseThrow(() -> new BookingNotFoundException("Бронь не найдена!")));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingDTO> findBookingByUsername(String username) {
        log.info("Поиск бронирования по имени пользователя {}", username);
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UserNotFoundException("Пользователь не найден"));
        return user.getBookings().stream()
                .map(bookingMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional
    public BookingDTO save(RequestBooking requestBooking, String username) {
        log.info("Сохранение брони");
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UserNotFoundException("Пользователь не найден"));
        Events events = eventsRepository.findById(requestBooking.eventId()).orElseThrow(() -> new EventsNotFoundException("Мероприятие не найдено."));
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setEvents(events);
        booking.setBookingPlaces(requestBooking.bookingPlaces());
        booking.setTimeCreate(LocalDateTime.now());
        booking.setConfirmationTime(LocalDateTime.now().plusDays(7));
        booking.setConfirmStatus(ConfirmStatus.WAIT_CONFIRM);
        bookingRepository.save(booking);
        return bookingMapper.toDTO(booking);
    }

    @Override
    @Transactional
    public BookingDTO update(Booking updatedBooking) {
        log.info("Обновление брони");
        return bookingMapper.toDTO(bookingRepository.save(updatedBooking));
    }

    @Override
    @Transactional
    public void confirm(int id) {
        log.info("Подтверждение брони {}", id);
        Booking booking = bookingRepository.findById(id).orElseThrow(() -> new BookingNotFoundException("Бронирование не найдено."));
        booking.setConfirmStatus(ConfirmStatus.CONFIRM);
        bookingRepository.save(booking);
    }

    @Override
    @Transactional
    public void delete(int id) {
        log.info("Удаление брони с id {}", id);
        bookingRepository.deleteById(id);
    }
}
