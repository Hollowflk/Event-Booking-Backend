package com.hollow.booking.services;

import com.hollow.booking.dto.EventsDTO;
import com.hollow.booking.dto.requests.RequestEvent;
import com.hollow.booking.entity.Events;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface EventsService {

    EventsDTO findById(int id);

    Page<EventsDTO> findAll(Pageable pageable);

    EventsDTO update(int eventId, RequestEvent updatedEvents);

    void delete(int id);

    EventsDTO save(RequestEvent requestEvents);
}