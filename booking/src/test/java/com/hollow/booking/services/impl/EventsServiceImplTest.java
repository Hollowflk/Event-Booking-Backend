package com.hollow.booking.services.impl;

import com.hollow.booking.dto.EventsDTO;
import com.hollow.booking.dto.LocationDTO;
import com.hollow.booking.entity.Events;
import com.hollow.booking.mapper.EventsMapper;
import com.hollow.booking.repository.EventsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class EventsServiceImplTest {

    private final EventsRepository repository = Mockito.mock(EventsRepository.class);
    private EventsServiceImpl eventsService;
    private Events events;

    @BeforeEach
    void setUp() {
        eventsService = new EventsServiceImpl(repository, new EventsMapper());
        events = new Events(0, "name", "description", "information", LocalDate.of(2022, 11, 22),
                LocalTime.of(12, 12), 50, 50, true);
    }

    @Test
    @DisplayName("Поиск события по id")
    void findById() {
        int id = 0;
        EventsDTO expected = new EventsDTO(0, "name", "description", "information", LocalDate.of(2022, 11, 22),
                LocalTime.of(12, 12), 50, 50, true);


        when(repository.findById(id)).thenReturn(Optional.ofNullable(events));
        assertThat(eventsService.findById(id)).isEqualTo(expected);
        verify(repository, times(1)).findById(id);
    }

    @Test
    @DisplayName("Поиск всех событий")
    void findAll() {
        List<EventsDTO> expected = List.of(
                new EventsDTO(0, "name", "description", "information", LocalDate.of(2022, 11, 22),
                        LocalTime.of(12, 12), 50, 50, true),
                new EventsDTO(1, "name", "description", "information", LocalDate.of(2022, 11, 22),
                        LocalTime.of(12, 12), 50, 50, true)
        );

        when(repository.findAll()).thenReturn(List.of(
                new Events(0, "name", "description", "information", LocalDate.of(2022, 11, 22),
                        LocalTime.of(12, 12), 50, 50, true),
                new Events(1, "name", "description", "information", LocalDate.of(2022, 11, 22),
                        LocalTime.of(12, 12), 50, 50, true)
        ));

        assertThat(eventsService.findAll()).isEqualTo(expected);
        verify(repository, times(1)).findAll();
    }
    @Test
    @DisplayName("Обновление события")
    void update() {
        EventsDTO expected = new EventsDTO(0, "updated", "description", "information", LocalDate.of(2022, 11, 22),
                LocalTime.of(12, 12), 50, 50, true);
        Events updatedEvents = events;
        updatedEvents.setName("updated");

        when(repository.save(events)).thenReturn(updatedEvents);
        assertThat(eventsService.update(events)).isEqualTo(expected);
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
        eventsService.save(events);
        verify(repository, times(1)).save(events);
    }
}