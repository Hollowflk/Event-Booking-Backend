package com.hollow.booking.services.impl;

import com.hollow.booking.dto.EventsDTO;
import com.hollow.booking.dto.requests.EventCreateRequest;
import com.hollow.booking.dto.requests.EventUpdateRequest;
import com.hollow.booking.entity.Booking;
import com.hollow.booking.entity.Events;
import com.hollow.booking.exceptions.EventsNotFoundException;
import com.hollow.booking.mapper.EventsMapper;
import com.hollow.booking.repository.BookingRepository;
import com.hollow.booking.repository.EventsRepository;
import com.hollow.booking.repository.UserRepository;
import com.hollow.booking.services.EventsService;
import com.hollow.booking.services.Notification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventsServiceImpl implements EventsService {

    private final EventsRepository eventsRepository;
    private final EventsMapper eventsMapper;
    private final UserRepository userRepository;
    private final Notification notification;
    private final BookingRepository bookingRepository;

    @Override
    @Transactional(readOnly = true)
    public EventsDTO findById(int id) {
        log.info("Поиск события по id {}", id);
        return eventsMapper.toDTO(eventsRepository.findById(id).orElseThrow(() -> new EventsNotFoundException("Мероприятие не найдено")));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EventsDTO> findAll(Pageable pageable) {
        log.info("Поиск всех событий");
        return eventsRepository.findAll(pageable)
                .map(eventsMapper::toDTO);
    }

    @Override
    @Transactional
    public EventsDTO update(int eventId, EventUpdateRequest updatedEvents) {
        log.info("Обновление события");
        Events events = eventsRepository.findById(eventId).orElseThrow(() -> new EventsNotFoundException("Мероприятие не найдено"));
        events.setTitle(updatedEvents.title());
        events.setDescription(updatedEvents.description());
        events.setDate(updatedEvents.dateTime().atZoneSameInstant(ZoneId.of("Europe/Moscow")).toLocalDate());
        events.setTime(updatedEvents.dateTime().atZoneSameInstant(ZoneId.of("Europe/Moscow")).toLocalTime());
        events.setPlaces(updatedEvents.totalTickets());
        if (!updatedEvents.coverUrl().isBlank()) {
            events.setCoverUrl(updatedEvents.coverUrl());
        }

        int bookingCount = bookingRepository.findAllByEvents_Id(eventId)
                .stream().mapToInt(Booking::getBookingPlaces)
                .sum();

        events.setAvailablePlaces(updatedEvents.totalTickets() - bookingCount);
        eventsRepository.save(events);
        return eventsMapper.toDTO(events);
    }

    @Override
    @Transactional
    public void delete(int id) {
        log.info("Удаление события с id {}", id);
        eventsRepository.deleteById(id);
    }

    @Override
    @Transactional
    public EventsDTO save(EventCreateRequest eventsCreateRequest) {
        log.info("Сохранение мероприятия");
        Events events = new Events();
        events.setTitle(eventsCreateRequest.title());
        events.setDescription(eventsCreateRequest.description());
        events.setDate(eventsCreateRequest.dateTime().toLocalDate());
        events.setTime(eventsCreateRequest.dateTime().toLocalTime());
        events.setPlaces(eventsCreateRequest.totalTickets());
        if (!eventsCreateRequest.coverUrl().isBlank()) {
            events.setCoverUrl(eventsCreateRequest.coverUrl());
        }
        events.setAvailablePlaces(eventsCreateRequest.totalTickets());
        events.setAvailable(true);
        eventsRepository.save(events);
        userRepository.findAll()
                .stream()
                .filter(user -> user.getSetting().isNotificationAboutNewEvent())
                .forEach(user -> notification.send(user.getUsername(),
                        "Новое мероприятие!",
                        createMessage(events)));
        return eventsMapper.toDTO(events);
    }

    private String createMessage(Events events) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        LocalDateTime dateTime = LocalDateTime.of(events.getDate(), events.getTime());
        String date = dateTime.format(formatter);
        return String.format("""
                Появилось новое мероприятие. %s.
                Описание: %s
                Дата и время проведения: %s
                Всего доступных мест: %s
                """, events.getTitle(), events.getDescription(), date, events.getPlaces());
    }
}
