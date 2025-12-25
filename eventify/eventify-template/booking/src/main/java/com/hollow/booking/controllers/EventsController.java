package com.hollow.booking.controllers;

import com.hollow.booking.dto.response.ErrorResponse;
import com.hollow.booking.dto.EventsDTO;
import com.hollow.booking.dto.requests.EventCreateRequest;
import com.hollow.booking.dto.requests.EventUpdateRequest;
import com.hollow.booking.services.impl.EventsServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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

    @ApiResponse(responseCode = "200",
            description = "Успех.",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = EventsDTO.class))))
    @GetMapping("/events")
    @Operation(summary = "Получение всех мероприятий")
    public Page<EventsDTO> getEvents(
            @Parameter(description = "Пагинация.", required = true)
            Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK).body(eventsService.findAll(pageable)).getBody();
    }

    @ApiResponse(responseCode = "200",
            description = "Успех.",
            content = @Content(schema = @Schema(implementation = EventsDTO.class)))
    @ApiResponse(responseCode = "404",
            description = "Не найдено.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/events/{id}")
    @Operation(summary = "Получение мероприятия по id")
    public ResponseEntity<EventsDTO> getEventsById(
            @Parameter(description = "Id мероприятия для поиска.", required = true)
            @PathVariable int id) {
        return ResponseEntity.status(HttpStatus.OK).body(eventsService.findById(id));
    }

    @ApiResponse(responseCode = "201",
            description = "Успех.",
            content = @Content(schema = @Schema(implementation = EventsDTO.class)))
    @ApiResponse(responseCode = "400",
            description = "Не удалось создать мероприятие.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/events")
    @Operation(summary = "Создает мероприятия", description = "Может создать только администратор")
    public ResponseEntity<EventsDTO> createEvent(
            @Parameter(description = "Тело запроса на создание.", required = true)
            @RequestBody @Validated EventCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventsService.save(request));
    }

    @ApiResponse(responseCode = "200",
            description = "Успех.",
            content = @Content(schema = @Schema(implementation = EventsDTO.class)))
    @ApiResponse(responseCode = "400",
            description = "Не удалось обновить мероприятие.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/admin/events/{id}")
    @Operation(summary = "Обновление мероприятия", description = "Может изменять только администратор")
    public ResponseEntity<EventsDTO> updateEvent(
            @Parameter(description = "Id мероприятие которое нужно обновить", required = true)
            @PathVariable int id,
            @Parameter(description = "Тело запроса для обновления мероприятия.", required = true)
            @RequestBody @Validated EventUpdateRequest req) {
        return ResponseEntity.status(HttpStatus.OK).body(eventsService.update(id, req));
    }

    @ApiResponse(responseCode = "204",
            description = "Успех.")
    @ApiResponse(responseCode = "404",
            description = "Не удалось найти мероприятие для удаления.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/admin/events/{id}")
    @Operation(summary = "Удаление мероприятия", description = "Может удалить только администратор")
    public ResponseEntity<HttpStatus> deleteEvent(
            @Parameter(description = "Id мероприятия для удаления", required = true)
            @PathVariable int id) {
        eventsService.delete(id);
        return ResponseEntity.noContent().build();
    }
}