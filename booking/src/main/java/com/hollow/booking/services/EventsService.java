package com.hollow.booking.services;

import com.hollow.booking.dto.EventsDTO;
import com.hollow.booking.entity.Events;

import java.util.List;

public interface EventsService {

    EventsDTO findById(int id);
    List<EventsDTO> findAll();
    EventsDTO update(Events updatedEvents);
    void delete(int id);
    EventsDTO save(Events events);
}
