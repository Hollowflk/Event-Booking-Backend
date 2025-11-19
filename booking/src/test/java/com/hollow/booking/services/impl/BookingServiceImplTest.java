package com.hollow.booking.services.impl;

import com.hollow.booking.dto.BookingDTO;
import com.hollow.booking.exceptions.BookingNotFoundException;
import com.hollow.booking.entity.Booking;
import com.hollow.booking.entity.Events;
import com.hollow.booking.entity.Location;
import com.hollow.booking.entity.User;
import com.hollow.booking.enums.UsersRole;
import com.hollow.booking.mapper.BookingMapper;
import com.hollow.booking.repository.BookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class BookingServiceImplTest {

    private final BookingRepository repository = Mockito.mock(BookingRepository.class);
    private BookingServiceImpl bookingService;
    private User user;
    private Events events;

    @BeforeEach
    void setUp() {
        BookingMapper bookingMapper = new BookingMapper();
        bookingService = new BookingServiceImpl(repository, bookingMapper);
        Location location = new Location("locationAddress", "locationName");

        user = new User(0,"userOne", UsersRole.USER,
                "UserFirstName", "UserlastName", "UserPatronymic",
                LocalDate.of(2000, 12, 12), "user@mail.com");
        user.setId(1);

        events = new Events("EventsName", "EventsDescription", 122,
                LocalDate.now(), LocalTime.of(12, 12, 12), "Rock", location);
        events.setId(1);

    }

    @Test
    @DisplayName("Поиск всех броней")
    void findAllBooking() {
        List<BookingDTO> expected = List.of(
                new BookingDTO(0, 0, 0),
                new BookingDTO(0, 0, 0));

        when(repository.findAll()).thenReturn(List.of(
                new Booking(
                        new User(0, "user1", UsersRole.USER, "FUser", "LUser", "PaUser",
                                LocalDate.of(2021, 1, 21), "user@mail"),
                        new Events("eventsName1", "eDiscription", 1200,
                                LocalDate.of(2025, 11, 11), LocalTime.of(13, 13), "Museum",
                                new Location("locA1", "locNameA"))),
                new Booking(
                        new User(1, "user2", UsersRole.USER, "FUser", "LUser", "PaUser",
                                LocalDate.of(2021, 1, 21), "user@mail"),
                        new Events("eventsName2", "eDiscription", 1200,
                                LocalDate.of(2025, 11, 11), LocalTime.of(13, 13), "Museum",
                                new Location("locA2", "locNameA")))
                ));

        assertThat(bookingService.findAll()).isEqualTo(expected);
        verify(repository, times(1)).findAll();
    }

    @Test
    @DisplayName("Создание брони")
    void createBooking() {
        Booking booking = new Booking(user, events);
        BookingDTO expectedDTO = new BookingDTO(0, 1, 1);

        when(repository.save(Mockito.any())).thenReturn(new Booking(user, events));
        assertThat(expectedDTO).isEqualTo(bookingService.save(booking));
        verify(repository, times(1)).save(booking);
    }

    @Test
    @DisplayName("Поиск брони по id")
    void findBookingById() {
        int id = 0;
        BookingDTO expected = new BookingDTO(0, 1, 1);
        Booking booking = new Booking(user, events);
        when(repository.findById(id)).thenReturn(Optional.of(booking));
        assertThat(expected).isEqualTo(bookingService.findById(id));

    }

    @Test
    @DisplayName("Если бронь не найдена, вернуть BookingNotFoundException")
    void ifBookingNotFound_thenReturnBookingNotFoundException() {
        int id = 10;
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThrows(BookingNotFoundException.class, () -> bookingService.findById(id));
        verify(repository).findById(id);
    }

    @Test
    @DisplayName("Обновление брони")
    void updateBooking() {
        BookingDTO expected = new BookingDTO(0, 1, 1);
        Booking booking = new Booking(user, events);

        when(repository.save(any())).thenReturn(booking);

        assertThat(expected).isEqualTo(bookingService.update(booking));
    }

    @Test
    @DisplayName("Удаление брони")
    void deleteBooking() {
        bookingService.delete(1);
        verify(repository).deleteById(1);
    }
}