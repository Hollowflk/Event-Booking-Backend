package com.hollow.booking.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hollow.booking.dto.EventsDTO;
import com.hollow.booking.dto.requests.RequestEvent;
import com.hollow.booking.services.impl.EventsServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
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

    @Test
    @DisplayName("Получение всех мероприятий")
    void getEvents() throws Exception {
        List<EventsDTO> dtoList = List.of(
                new EventsDTO(1, "name", "des", LocalDate.of(2022, 12, 12),
                        LocalTime.of(12, 12), 100, 100, true),
                new EventsDTO(2, "name", "des", LocalDate.of(2022, 12, 12),
                        LocalTime.of(12, 12), 100, 100, true),
                new EventsDTO(3, "name", "des", LocalDate.of(2022, 12, 12),
                        LocalTime.of(12, 12), 100, 100, true),
                new EventsDTO(4, "name", "des", LocalDate.of(2022, 12, 12),
                        LocalTime.of(12, 12), 100, 100, true)
        );

        when(eventsService.findAll()).thenReturn(dtoList);
        mockMvc.perform(get("/api/v1/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$.length()").value(4));
        verify(eventsService, times(1)).findAll();
    }

    @Test
    @DisplayName("Получение id")
    void getEventsById() throws Exception {

        int id = 1;
        EventsDTO dto = new EventsDTO(1, "name", "des", LocalDate.of(2022, 12, 12),
                LocalTime.of(12, 12), 100, 100, true);

        when(eventsService.findById(id)).thenReturn(dto);

        mockMvc.perform(get("/api/v1/events/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
    }

    @Test
    @DisplayName("Создание мероприятия")
    void createEvent() throws Exception {
        RequestEvent requestEvent = new RequestEvent("name", "des", LocalDate.of(2022, 12, 12),
                LocalTime.of(12, 12), 100);

        EventsDTO dto = new EventsDTO(1, "name", "des", LocalDate.of(2022, 12, 12),
                LocalTime.of(12, 12), 100, 100, true);

        when(eventsService.save(requestEvent)).thenReturn(dto);

        mockMvc.perform(post("/api/v1/admin/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestEvent)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("name"));
        verify(eventsService, times(1)).save(any(RequestEvent.class));
    }

    @Test
    void updateEvent() throws Exception {
        int eventId = 1;
        RequestEvent requestEvent = new RequestEvent("update", "des", LocalDate.of(2022, 12, 12),
                LocalTime.of(12, 12), 100);

        EventsDTO dto = new EventsDTO(1, "update", "des", LocalDate.of(2022, 12, 12),
                LocalTime.of(12, 12), 100, 100, true);

        when(eventsService.update(eventId, requestEvent)).thenReturn(dto);

        mockMvc.perform(put("/api/v1/admin/events/{id}", eventId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestEvent)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("update"));

        verify(eventsService, times(1)).update(anyInt(), any(RequestEvent.class));
    }

    @Test
    void deleteEvent() throws Exception {
        mockMvc.perform(delete("/api/v1/admin/events/{id}", 1))
                .andExpect(status().isOk());
        verify(eventsService, times(1)).delete(1);
    }
}