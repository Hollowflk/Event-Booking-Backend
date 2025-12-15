package com.hollow.booking.services;

import com.hollow.booking.dto.EventsDTO;
import com.hollow.booking.dto.requests.EventCreateRequest;
import com.hollow.booking.dto.requests.EventUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EventsService {

    EventsDTO findById(int id);

    Page<EventsDTO> findAll(Pageable pageable);

    EventsDTO update(int eventId, EventUpdateRequest updatedEvents);

    void delete(int id);

    EventsDTO save(EventCreateRequest eventsCreateRequest);
}