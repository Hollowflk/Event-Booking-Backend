package com.hollow.booking.mapper;

import com.hollow.booking.dto.EventsDTO;
import com.hollow.booking.dto.LocationDTO;
import com.hollow.booking.entity.Events;
import com.hollow.booking.entity.Location;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class EventsMapper {

    public EventsDTO toDTO(Events events) {
        log.info("Преобразование events -> eventsDTO");
        return new EventsDTO(events.getId(), events.getName(), events.getDescription(),
                events.getPrice(), events.getDate(), events.getTime(), events.getCategory(),
                new LocationDTO(
                        events.getLocation().getId(),
                        events.getLocation().getAddress(),
                        events.getLocation().getName()
                ));
    }

    public Events toEntity(EventsDTO dto) {
        log.info("Преобразование eventsDTO -> events");
        Location location = new Location();
        location.setId(dto.locationDTO().id());

        return new Events(dto.name(), dto.description(), dto.price(),
                dto.date(), dto.time(), dto.category(), location);
    }

}
