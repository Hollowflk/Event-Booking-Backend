package com.hollow.booking.controllers;

import com.hollow.booking.dto.EventsDTO;
import com.hollow.booking.dto.requests.EventCreateRequest;
import com.hollow.booking.dto.requests.EventUpdateRequest;
import com.hollow.booking.services.impl.EventsServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Tag(name = "Events Controller", description = "Контролер по управлению мероприятиями")
public class EventsController {

    private final EventsServiceImpl eventsService;

    @GetMapping("/events")
    @Operation(summary = "Получение всех мероприятий")
    public Page<EventsDTO> getEvents(Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK).body(eventsService.findAll(pageable)).getBody();
    }

    @GetMapping("/events/{id}")
    @Operation(summary = "Получение мероприятия по id")
    public ResponseEntity<EventsDTO> getEventsById(@PathVariable int id) {
        return ResponseEntity.status(HttpStatus.OK).body(eventsService.findById(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/events")
    @Operation(summary = "Создает мероприятия", description = "Может создать только администратор")
    public ResponseEntity<EventsDTO> createEvent(@RequestBody @Validated EventCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventsService.save(request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/admin/events/{id}")
    @Operation(summary = "Обновление мероприятия", description = "Может изменять только администратор")
    public ResponseEntity<EventsDTO> updateEvent(@PathVariable int id, @RequestBody @Validated EventUpdateRequest req) {
        return ResponseEntity.status(HttpStatus.OK).body(eventsService.update(id, req));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/admin/events/{id}")
    @Operation(summary = "Удаление мероприятия", description = "Может удалить только администратор")
    public ResponseEntity<HttpStatus> deleteEvent(@PathVariable int id) {
        eventsService.delete(id);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}