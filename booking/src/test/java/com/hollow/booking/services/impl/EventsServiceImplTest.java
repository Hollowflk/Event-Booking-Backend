package com.hollow.booking.services.impl;

import com.hollow.booking.dto.EventsDTO;
import com.hollow.booking.dto.requests.EventCreateRequest;
import com.hollow.booking.dto.requests.EventUpdateRequest;
import com.hollow.booking.entity.Events;
import com.hollow.booking.mapper.EventsMapper;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class EventsServiceImplTest {

    private final EventsRepository repository = Mockito.mock(EventsRepository.class);
    private final UserRepository userRepository = Mockito.mock(UserRepository.class);
    private final Notification notification = Mockito.mock(Notification.class);
    private EventsServiceImpl eventsService;
    private Events events;

    @BeforeEach
    void setUp() {
        eventsService = new EventsServiceImpl(repository, new EventsMapper(), userRepository, notification);
        events = new Events(0, "name", "description", LocalDate.of(2022, 11, 22),
                LocalTime.of(12, 12), 50, 50, true);
    }

    @Test
    @DisplayName("Поиск события по id")
    void findById() {
        int id = 0;
        EventsDTO expected = new EventsDTO(0, "name", "description", LocalDateTime.of(2022, 11, 22, 12, 12),
                50, 50, true);


        when(repository.findById(id)).thenReturn(Optional.ofNullable(events));
        assertThat(eventsService.findById(id)).isEqualTo(expected);
        verify(repository, times(1)).findById(id);
    }

    @Test
    @DisplayName("Поиск всех событий")
    void findAll() {
        List<EventsDTO> expected = List.of(
                new EventsDTO(0, "name", "description", LocalDateTime.of(2022, 11, 22, 12, 12),
                        50, 50, true),
                new EventsDTO(1, "name", "description", LocalDateTime.of(2022, 11, 22, 12, 12),
                        50, 50, true)
        );

        when(repository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(
                new Events(0, "name", "description", LocalDate.of(2022, 11, 22),
                        LocalTime.of(12, 12), 50, 50, true),
                new Events(1, "name", "description", LocalDate.of(2022, 11, 22),
                        LocalTime.of(12, 12), 50, 50, true)
        )));

        assertThat(eventsService.findAll(Pageable.ofSize(1)).getContent()).isEqualTo(expected);
        verify(repository, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("Обновление события")
    void update() {
        int id = 0;
        EventUpdateRequest request = new EventUpdateRequest("updated", "description",
                OffsetDateTime.of(LocalDateTime.of(2025, 12, 15, 14, 0), ZoneOffset.ofHours(3)), 50);

        System.out.println(request.dateTime());

        EventsDTO expected = new EventsDTO(0, "updated", "description", LocalDateTime.of(2025, 12, 15, 14, 0),
                50, 50, true);

        Events updatedEvent = events;
        updatedEvent.setTitle(request.title());
        updatedEvent.setDate(request.dateTime().toLocalDate());
        updatedEvent.setTime(request.dateTime().toLocalTime());
        System.out.println(updatedEvent.getDate());
        System.out.println(updatedEvent.getTime());

        when(repository.findById(id)).thenReturn(Optional.of(updatedEvent));
        assertThat(eventsService.update(id, request)).isEqualTo(expected);
        verify(repository, times(1)).save(updatedEvent);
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
               LocalDateTime.of(2022, 11, 22, 12, 12), 50);
        when(repository.save(any(Events.class))).thenAnswer(invocationOnMock -> {
            Events argument = invocationOnMock.getArgument(0);
            argument.setId(0);
            return argument;
        });
        eventsService.save(request);
        verify(repository, times(1)).save(any(Events.class));
    }
}