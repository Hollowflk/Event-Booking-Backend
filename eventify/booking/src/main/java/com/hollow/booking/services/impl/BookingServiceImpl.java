package com.hollow.booking.services.impl;

import com.hollow.booking.dto.BookingDTO;
import com.hollow.booking.dto.requests.RequestBooking;
import com.hollow.booking.entity.Booking;
import com.hollow.booking.entity.Events;
import com.hollow.booking.entity.User;
import com.hollow.booking.exceptions.BookingNotFoundException;
import com.hollow.booking.exceptions.EventsNotFoundException;
import com.hollow.booking.exceptions.ThereAreNotEnoughSeatsToReserve;
import com.hollow.booking.exceptions.UserNotFoundException;
import com.hollow.booking.mapper.BookingMapper;
import com.hollow.booking.repository.BookingRepository;
import com.hollow.booking.repository.EventsRepository;
import com.hollow.booking.repository.UserRepository;
import com.hollow.booking.services.BookingService;
import com.hollow.booking.task.CanselBookingService;
import com.hollow.booking.task.ScheduleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final EventsRepository eventsRepository;
    private final BookingMapper bookingMapper;
    private final ScheduleService scheduleService;
    private final CanselBookingService canselBookingService;

    @Override
    @Transactional(readOnly = true)
    public Page<BookingDTO> findAll(Pageable pageable, Integer eventId, boolean unconfirmedOnly) {
        log.info("Поиск всех броней");
        log.info("EventId: {}", eventId);
        Page<Booking> page;
        if (!unconfirmedOnly) {
            page = (eventId == null)
                    ? bookingRepository.findAll(pageable)
                    : bookingRepository.findAllByEvents_Id(eventId, pageable);
        } else {
            page = (eventId == null)
                    ? bookingRepository.findAllByConfirmStatusFalse(pageable)
                    : bookingRepository.findAllByEvents_IdAndConfirmStatusFalse(eventId, pageable);
        }
        return page.map(bookingMapper::toDTO);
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
        validateEvent(events, requestBooking.ticketCount());

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setEvents(events);
        booking.setBookingPlaces(requestBooking.ticketCount());
        booking.setTimeCreate(LocalDateTime.now());
        booking.setConfirmationTime(LocalDateTime.now().plusDays(7));
        booking.setConfirmStatus(false);
        bookingRepository.save(booking);
        if (user.getSetting().isRemindAboutEvent()) {
            scheduleService.doScheduler(user, booking);
        }
        canselBookingService.canselBookingIfConfirmationTimeEnd(booking);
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
        booking.setConfirmStatus(true);
        bookingRepository.save(booking);
    }

    @Override
    @Transactional
    public void delete(int id) {
        log.info("Удаление брони с id {}", id);
        Booking booking = bookingRepository.findById(id).orElseThrow(() -> new BookingNotFoundException("Бронирование не найдено."));

        int reservedSeats = booking.getBookingPlaces();
        int eventsAvailablePlaces = booking.getEvents().getAvailablePlaces();

        Events events = booking.getEvents();
        events.setAvailablePlaces(eventsAvailablePlaces + reservedSeats);
        if (events.getAvailablePlaces() > 0) {
            events.setAvailable(true);
        }
        eventsRepository.save(events);

        bookingRepository.delete(booking);
    }

    private void validateEvent(Events events, int tickets) {
        if (tickets > events.getAvailablePlaces()) {
            throw new ThereAreNotEnoughSeatsToReserve("Недостаточно свободных мест для записи на это мероприятие.");
        }
        events.setAvailablePlaces(events.getAvailablePlaces() - tickets);
        if (events.getAvailablePlaces() == 0) {
            events.setAvailable(false);
        }
        eventsRepository.save(events);
    }
}
