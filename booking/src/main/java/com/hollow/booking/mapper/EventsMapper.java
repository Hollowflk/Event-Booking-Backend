package com.hollow.booking.mapper;

import com.hollow.booking.dto.EventsDTO;
import com.hollow.booking.dto.LocationDTO;
import com.hollow.booking.entity.Events;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class EventsMapper {

    public EventsDTO toDTO(Events events) {
        log.info("Преобразование events -> eventsDTO");
        return new EventsDTO(events.getId(), events.getName(), events.getDescription(),
                events.getInformation(), events.getDate(), events.getTime(),
                events.getPlaces(), events.getAvailablePlaces(), events.isAvailable());
    }

    public Events toEntity(EventsDTO dto) {
        log.info("Преобразование eventsDTO -> events");
        return new Events(dto.id(), dto.name(), dto.description(),
                dto.information(), dto.date(), dto.time(),
                dto.places(), dto.availablePlaces(), dto.isAvailable());
    }

}
