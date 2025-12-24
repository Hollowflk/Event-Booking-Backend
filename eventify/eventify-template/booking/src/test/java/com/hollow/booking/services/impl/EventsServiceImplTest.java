package com.hollow.booking.services.impl;

import com.hollow.booking.dto.EventsDTO;
import com.hollow.booking.dto.requests.EventCreateRequest;
import com.hollow.booking.dto.requests.EventUpdateRequest;
import com.hollow.booking.entity.Booking;
import com.hollow.booking.entity.Events;
import com.hollow.booking.entity.NotificationSetting;
import com.hollow.booking.entity.User;
import com.hollow.booking.enums.UsersRole;
import com.hollow.booking.mapper.EventsMapper;
import com.hollow.booking.repository.BookingRepository;
import com.hollow.booking.repository.EventsRepository;
import com.hollow.booking.repository.UserRepository;
import com.hollow.booking.services.Notification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.*;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class EventsServiceImplTest {

    private final EventsRepository repository = Mockito.mock(EventsRepository.class);
    private final UserRepository userRepository = Mockito.mock(UserRepository.class);
    private final Notification notification = Mockito.mock(Notification.class);
    private final BookingRepository bookingRepository = Mockito.mock(BookingRepository.class);
    private EventsServiceImpl eventsService;
    private Events events;
    private User user;
    private UUID uuid;

    @BeforeEach
    void setUp() {
        uuid = UUID.randomUUID();
        user = new User(uuid, "Test1@user.ru", "user", UsersRole.USER);
        NotificationSetting setting = new NotificationSetting(UUID.randomUUID(), user, true, true, 12);
        user.setSetting(setting);
        eventsService = new EventsServiceImpl(repository, new EventsMapper(), userRepository, notification, bookingRepository);
        events = new Events(0, "name", "description", LocalDate.of(2022, 11, 22),
                LocalTime.of(12, 12), 50,"", 50, true);
    }

    @Test
    @DisplayName("Поиск события по id")
    void findById() {
        int id = 0;
        EventsDTO expected = new EventsDTO(0, "name", "description", LocalDateTime.of(2022, 11, 22, 12, 12),
                50, 50, true, "");


        when(repository.findById(id)).thenReturn(Optional.ofNullable(events));
        assertThat(eventsService.findById(id)).isEqualTo(expected);
        verify(repository, times(1)).findById(id);
    }

    @Test
    @DisplayName("Поиск всех событий")
    void findAll() {
        List<EventsDTO> expected = List.of(
                new EventsDTO(0, "name", "description", LocalDateTime.of(2022, 11, 22, 12, 12),
                        50, 50, true, ""),
                new EventsDTO(1, "name", "description", LocalDateTime.of(2022, 11, 22, 12, 12),
                        50, 50, true, "")
        );

        when(repository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(
                new Events(0, "name", "description", LocalDate.of(2022, 11, 22),
                        LocalTime.of(12, 12), 50, "", 50, true),
                new Events(1, "name", "description", LocalDate.of(2022, 11, 22),
                        LocalTime.of(12, 12), 50, "", 50, true)
        )));

        assertThat(eventsService.findAll(Pageable.ofSize(1)).getContent()).isEqualTo(expected);
        verify(repository, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("Обновление события")
    void update() {
        int id = 0;
        EventUpdateRequest request = new EventUpdateRequest("updated", "description",
                OffsetDateTime.of(LocalDateTime.of(2025, 12, 15, 14, 0), ZoneOffset.ofHours(3)), 30, "");

        EventsDTO expected = new EventsDTO(0, "updated", "description", LocalDateTime.of(2025, 12, 15, 14, 0),
                30, 10, true, "");

        when(repository.findById(id)).thenReturn(Optional.of(events));
        when(bookingRepository.findAllByEvents_Id(id)).thenReturn(List.of(
                new Booking(0, user, events, 9, LocalDateTime.of(2025, 11, 11, 11, 11),
                        LocalDateTime.of(2025, 11, 18, 11, 11), false),
                new Booking(1, user, events, 1, LocalDateTime.of(2025, 11, 15, 11, 11),
                        LocalDateTime.of(2025, 11, 22, 11, 11), false),
                new Booking(2, user, events, 10, LocalDateTime.of(2025, 12, 15, 11, 11),
                        LocalDateTime.of(2025, 12, 22, 11, 11), false)
        ));
        assertThat(eventsService.update(id, request)).isEqualTo(expected);
        verify(repository, times(1)).save(events);
    }

    @Test
    @DisplayName("Удаление события")
    void delete() {
        int id = 1;
        eventsService.delete(id);
        verify(repository, times(1)).deleteById(id);
    }

    @Test
    @DisplayName("Сохранение события")
    void save() {
        EventCreateRequest request = new EventCreateRequest("name", "description",
                LocalDateTime.of(2022, 11, 22, 12, 12), 50, "");
        when(repository.save(any(Events.class))).thenAnswer(invocationOnMock -> {
            Events argument = invocationOnMock.getArgument(0);
            argument.setId(0);
            return argument;
        });
        eventsService.save(request);
        verify(repository, times(1)).save(any(Events.class));
    }
}