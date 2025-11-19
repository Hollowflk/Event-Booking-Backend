package com.hollow.booking.services.impl;

import com.hollow.booking.dto.EventsDTO;
import com.hollow.booking.entity.Events;
import com.hollow.booking.exceptions.EventsNotFoundException;
import com.hollow.booking.mapper.EventsMapper;
import com.hollow.booking.repository.EventsRepository;
import com.hollow.booking.services.EventsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventsServiceImpl implements EventsService {

    private final EventsRepository repository;
    private final EventsMapper eventsMapper;

    @Override
    @Transactional(readOnly = true)
    public EventsDTO findById(int id) {
        log.info("Поиск события по id {}", id);
        return eventsMapper.toDTO(repository.findById(id).orElseThrow(() -> new EventsNotFoundException("Событие не найдено!")));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventsDTO> findAll() {
        log.info("Поиск всех событий");
        return repository.findAll().stream()
                .map(eventsMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional
    public EventsDTO update(Events updatedEvents) {
        log.info("Обновление события");
        return eventsMapper.toDTO(repository.save(updatedEvents));
    }

    @Override
    @Transactional
    public void delete(int id) {
        log.info("Удаление события с id {}", id);
        repository.deleteById(id);
    }

    @Override
    @Transactional
    public EventsDTO save(Events events) {
        log.info("Сохранение события");
        repository.save(events);
        return eventsMapper.toDTO(events);
    }
}
