package com.hollow.booking.services.impl;

import com.hollow.booking.dto.BookingDTO;
import com.hollow.booking.dto.EventsDTO;
import com.hollow.booking.dto.requests.RequestBooking;
import com.hollow.booking.entity.NotificationSetting;
import com.hollow.booking.exceptions.BookingNotFoundException;
import com.hollow.booking.entity.Booking;
import com.hollow.booking.entity.Events;
import com.hollow.booking.entity.User;
import com.hollow.booking.enums.UsersRole;
import com.hollow.booking.mapper.BookingMapper;
import com.hollow.booking.mapper.EventsMapper;
import com.hollow.booking.repository.BookingRepository;
import com.hollow.booking.repository.EventsRepository;
import com.hollow.booking.repository.UserRepository;
import com.hollow.booking.task.CanselBookingService;
import com.hollow.booking.task.ScheduleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class BookingServiceImplTest {

    private final BookingRepository repository = Mockito.mock(BookingRepository.class);
    private final UserRepository userRepository = Mockito.mock(UserRepository.class);
    private final EventsRepository eventsRepository = Mockito.mock(EventsRepository.class);
    private final ScheduleService scheduleService = Mockito.mock(ScheduleService.class);
    private final CanselBookingService canselBookingService = Mockito.mock(CanselBookingService.class);
    private BookingServiceImpl bookingService;
    private User user;
    private Events events;
    private EventsDTO eventsDTO;
    private UUID uuid;

    @BeforeEach
    void setUp() {
        uuid = UUID.randomUUID();
        EventsMapper eventsMapper = new EventsMapper();
        BookingMapper bookingMapper = new BookingMapper(eventsMapper);
        bookingService = new BookingServiceImpl(repository, userRepository, eventsRepository, bookingMapper, scheduleService, canselBookingService);
        NotificationSetting setting = new NotificationSetting(UUID.randomUUID(), user, true, true, 12);
        eventsDTO = EventsDTO.builder()
                .id(1)
                .title("name")
                .description("description")
                .dateTime(LocalDateTime.of(2012, 12, 12, 12, 12))
                .totalTickets(100)
                .availableTickets(84)
                .isAvailable(true)
                .coverUrl("")
                .build();
        user = new User(uuid, "Test1@user.ru", "user", UsersRole.USER);
        user.setSetting(setting);
        events = new Events(1, "name", "description", LocalDate.of(2012, 12, 12), LocalTime.of(12, 12),
                100, "", 84, true);

    }

    @Test
    @DisplayName("Поиск всех броней")
    void findAllBooking() {
        Page<BookingDTO> expected = new PageImpl<>(List.of(
                new BookingDTO(0, uuid, eventsDTO, user.getUsername(), 3, true, LocalDateTime.of(2025, 11, 11, 11, 11),
                        LocalDateTime.of(2025, 11, 18, 11, 11)),
                new BookingDTO(1, uuid, eventsDTO, user.getUsername(), 23, true, LocalDateTime.of(2025, 11, 15, 11, 11),
                        LocalDateTime.of(2025, 11, 22, 11, 11))
        ));
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(
                List.of(
                        new Booking(0, user, events, 3, LocalDateTime.of(2025, 11, 11, 11, 11),
                                LocalDateTime.of(2025, 11, 18, 11, 11), true),
                        new Booking(1, user, events, 23, LocalDateTime.of(2025, 11, 15, 11, 11),
                                LocalDateTime.of(2025, 11, 22, 11, 11), true)
                )
        ));

        assertThat(bookingService.findAll(pageable, null, false)).isEqualTo(expected);
        verify(repository, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("Поиск броней по id мероприятия")
    void findBookingsByEventId() {
        Integer eventId = 1;
        Page<BookingDTO> expected = new PageImpl<>(List.of(
                new BookingDTO(0, uuid, eventsDTO, user.getUsername(), 3, false, LocalDateTime.of(2025, 11, 11, 11, 11),
                        LocalDateTime.of(2025, 11, 18, 11, 11)),
                new BookingDTO(1, uuid, eventsDTO, user.getUsername(), 23, false, LocalDateTime.of(2025, 11, 15, 11, 11),
                        LocalDateTime.of(2025, 11, 22, 11, 11)),
                new BookingDTO(2, uuid, eventsDTO, user.getUsername(), 5, false, LocalDateTime.of(2025, 12, 15, 11, 11),
                        LocalDateTime.of(2025, 12, 22, 11, 11))
        ));
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findAllByEvents_Id(anyInt(), any(Pageable.class))).thenReturn(new PageImpl<>(
                List.of(
                        new Booking(0, user, events, 3, LocalDateTime.of(2025, 11, 11, 11, 11),
                                LocalDateTime.of(2025, 11, 18, 11, 11), false),
                        new Booking(1, user, events, 23, LocalDateTime.of(2025, 11, 15, 11, 11),
                                LocalDateTime.of(2025, 11, 22, 11, 11), false),
                        new Booking(2, user, events, 5, LocalDateTime.of(2025, 12, 15, 11, 11),
                                LocalDateTime.of(2025, 12, 22, 11, 11), false)
                )
        ));

        assertThat(bookingService.findAll(pageable, eventId, false)).isEqualTo(expected);
        verify(repository, times(1)).findAllByEvents_Id(eventId, pageable);
    }

    @Test
    @DisplayName("Создание брони")
    void createBooking() {
        EventsDTO expectedEventDto = EventsDTO.builder()
                .id(1)
                .title("name")
                .description("description")
                .dateTime(LocalDateTime.of(2012, 12, 12, 12, 12))
                .totalTickets(100)
                .availableTickets(81)
                .isAvailable(true)
                .coverUrl("")
                .build();

        BookingDTO expectedDTO = new BookingDTO(0, uuid, expectedEventDto, "Test1@user.ru", 3, false,
                LocalDateTime.of(2011, 11, 11, 11, 11),
                LocalDateTime.of(2011, 11, 18, 11, 11));

        RequestBooking requestBooking = new RequestBooking(0, 3);

        when(userRepository.findByUsername("Test1@user.ru")).thenReturn(Optional.ofNullable(user));
        when(eventsRepository.findById(any())).thenReturn(Optional.ofNullable(events));
        when(repository.save(Mockito.any(Booking.class))).thenAnswer(invocationOnMock -> {
            Booking argument = invocationOnMock.getArgument(0);
            argument.setTimeCreate(LocalDateTime.of(2011, 11, 11, 11, 11));
            argument.setConfirmationTime(LocalDateTime.of(2011, 11, 18, 11, 11));
            return argument;
        });

        assertThat(bookingService.save(requestBooking, "Test1@user.ru")).isEqualTo(expectedDTO);
        verify(repository, times(1)).save(any(Booking.class));
    }

    @Test
    @DisplayName("Поиск брони по id")
    void findBookingByUsernameById() {
        int id = 0;
        BookingDTO expected = new BookingDTO(0, uuid, eventsDTO, "Test1@user.ru", 3, false, LocalDateTime.of(2011, 11, 11, 11, 11),
                LocalDateTime.of(2011, 11, 18, 11, 11));
        Booking booking = new Booking(0, user, events, 3, LocalDateTime.of(2011, 11, 11, 11, 11),
                LocalDateTime.of(2011, 11, 18, 11, 11), false);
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
        BookingDTO expected = new BookingDTO(0, uuid, eventsDTO, "Test1@user.ru", 3, false, LocalDateTime.of(2011, 11, 11, 11, 11),
                LocalDateTime.of(2011, 11, 18, 11, 11));
        Booking booking = new Booking(0, user, events, 3, LocalDateTime.of(2011, 11, 11, 11, 11),
                LocalDateTime.of(2011, 11, 18, 11, 11), false);

        when(repository.save(any())).thenReturn(booking);

        assertThat(bookingService.update(booking)).isEqualTo(expected);
    }

    @Test
    @DisplayName("Удаление брони")
    void deleteBooking() {
        Booking booking = new Booking(1, user, events, 3, LocalDateTime.of(2011, 11, 11, 11, 11),
                LocalDateTime.of(2011, 11, 18, 11, 11), true);
        when(repository.findById(1)).thenReturn(Optional.of(booking));
        bookingService.delete(1);
        verify(repository).delete(booking);
    }
}