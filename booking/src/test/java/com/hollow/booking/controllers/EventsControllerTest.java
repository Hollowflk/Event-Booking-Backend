package com.hollow.booking.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hollow.booking.dto.EventsDTO;
import com.hollow.booking.dto.requests.RequestEvent;
import com.hollow.booking.services.CustomUserDetailService;
import com.hollow.booking.services.JwtService;
import com.hollow.booking.services.impl.EventsServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EventsController.class)
@AutoConfigureMockMvc(addFilters = false)
@WithMockUser(username = "testUser")
class EventsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private EventsServiceImpl eventsService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailService customUserDetailService;

    @Test
    @DisplayName("Получение всех мероприятий")
    void getEvents() throws Exception {
        Page<EventsDTO> dtoPage = new PageImpl<>(List.of(
                new EventsDTO(1, "name", "des", LocalDateTime.of(2025, 12, 12, 12, 0),
                        100, 100, true),
                new EventsDTO(2, "name", "des", LocalDateTime.of(2025, 12, 14, 12, 0),
                        100, 100, true),
                new EventsDTO(3, "name", "des", LocalDateTime.of(2025, 12, 16, 12, 0)
                        , 100, 100, true),
                new EventsDTO(4, "name", "des", LocalDateTime.of(2025, 12, 18, 12, 0)
                        , 100, 100, true)
        ));

        when(eventsService.findAll(any(Pageable.class))).thenReturn(dtoPage);
        mockMvc.perform(get("/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(4));
        verify(eventsService, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("Получение id")
    void getEventsById() throws Exception {

        int id = 1;
        EventsDTO dto = new EventsDTO(1, "name", "des", LocalDateTime.of(2025, 12, 12, 12, 0),
                100, 100, true);

        when(eventsService.findById(id)).thenReturn(dto);

        mockMvc.perform(get("/events/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
    }

    @Test
    @DisplayName("Создание мероприятия")
    void createEvent() throws Exception {
        RequestEvent requestEvent = new RequestEvent("name", "des", LocalDate.of(2022, 12, 12),
                LocalTime.of(12, 12), 100);

        EventsDTO dto = new EventsDTO(1, "name", "des", LocalDateTime.of(2025, 12, 12, 12, 0),
                100, 100, true);

        when(eventsService.save(requestEvent)).thenReturn(dto);

        mockMvc.perform(post("/admin/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestEvent)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("name"));
        verify(eventsService, times(1)).save(any(RequestEvent.class));
    }

    @Test
    void updateEvent() throws Exception {
        int eventId = 1;
        RequestEvent requestEvent = new RequestEvent("update", "des", LocalDate.of(2022, 12, 12),
                LocalTime.of(12, 12), 100);

        EventsDTO dto = new EventsDTO(1, "update", "des", LocalDateTime.of(2025, 12, 12, 12, 0),
                100, 100, true);

        when(eventsService.update(eventId, requestEvent)).thenReturn(dto);

        mockMvc.perform(put("/admin/events/{id}", eventId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestEvent)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("update"));

        verify(eventsService, times(1)).update(anyInt(), any(RequestEvent.class));
    }

    @Test
    void deleteEvent() throws Exception {
        mockMvc.perform(delete("/admin/events/{id}", 1))
                .andExpect(status().isOk());
        verify(eventsService, times(1)).delete(1);
    }
}