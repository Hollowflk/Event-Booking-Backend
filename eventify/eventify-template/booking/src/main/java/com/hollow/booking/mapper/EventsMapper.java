package com.hollow.booking.mapper;

import com.hollow.booking.dto.EventsDTO;
import com.hollow.booking.entity.Events;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@Slf4j
public class EventsMapper {

    public EventsDTO toDTO(Events events) {
        log.info("Преобразование events -> eventsDTO");
        return EventsDTO.builder()
                .id(events.getId())
                .title(events.getTitle())
                .description(events.getDescription())
                .dateTime(LocalDateTime.of(events.getDate(), events.getTime()))
                .totalTickets(events.getPlaces())
                .availableTickets(events.getAvailablePlaces())
                .isAvailable(events.isAvailable())
                .coverUrl(events.getCoverUrl())
                .build();
    }

    public Events toEntity(EventsDTO dto) {
        log.info("Преобразование eventsDTO -> events");
        return Events.builder()
                .id(dto.id())
                .title(dto.title())
                .description(dto.description())
                .date(dto.dateTime().toLocalDate())
                .time(dto.dateTime().toLocalTime())
                .places(dto.totalTickets())
                .availablePlaces(dto.availableTickets())
                .isAvailable(dto.isAvailable())
                .coverUrl(dto.coverUrl())
                .build();
    }

}
