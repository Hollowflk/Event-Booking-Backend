package com.hollow.booking.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hollow.booking.config.TokenFilter;
import com.hollow.booking.dto.BookingDTO;
import com.hollow.booking.dto.EventsDTO;
import com.hollow.booking.dto.requests.RequestBooking;
import com.hollow.booking.enums.ConfirmStatus;
import com.hollow.booking.services.impl.BookingServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookingController.class)
@AutoConfigureMockMvc(addFilters = false)
@WithMockUser(username = "testUser")
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private BookingServiceImpl bookingService;

    @MockitoBean
    private TokenFilter tokenFilter;


    @Test
    @DisplayName("Получение бронирования пользователя")
    void getBooking() throws Exception {
        UUID uuid = UUID.randomUUID();
        LocalDateTime timeCreate = LocalDateTime.now();
        LocalDateTime confirmTime = timeCreate.plusDays(7);
        EventsDTO eventsDTO = EventsDTO.builder()
                .id(1)
                .title("Test Event")
                .description("Test Description")
                .dateTime(LocalDateTime.of(2025, 12, 31, 10, 00))
                .totalTickets(100)
                .availableTickets(98)
                .isAvailable(true)
                .build();
        List<BookingDTO> dtoList = List.of(
                new BookingDTO(1, uuid, eventsDTO, "Test1@user.ru", 2, ConfirmStatus.WAIT_CONFIRM, timeCreate, confirmTime),
                new BookingDTO(2, uuid, eventsDTO, "Test2@user.ru", 5, ConfirmStatus.WAIT_CONFIRM, timeCreate, confirmTime),
                new BookingDTO(3, uuid, eventsDTO, "Test3@user.ru", 7, ConfirmStatus.WAIT_CONFIRM, timeCreate, confirmTime)
        );


        when(bookingService.findBookingByUsername("testUser")).thenReturn(dtoList);
        mockMvc.perform(get("/bookings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$.length()").value(3));
        verify(bookingService, times(1)).findBookingByUsername("testUser");

    }

    @Test
    @DisplayName("Создание бронирования")
    void create() throws Exception {
        RequestBooking requestBooking = new RequestBooking(1, 1);
        EventsDTO eventsDTO = EventsDTO.builder()
                .id(1)
                .title("Test Event")
                .description("Test Description")
                .dateTime(LocalDateTime.of(2025, 12, 31, 10, 00))
                .totalTickets(100)
                .availableTickets(98)
                .isAvailable(true)
                .build();
        BookingDTO expect = new BookingDTO(1, UUID.randomUUID(), eventsDTO, "Test@user.ru", 4, ConfirmStatus.WAIT_CONFIRM, LocalDateTime.of(2025, 11, 27, 10, 51),
                LocalDateTime.of(2025, 12, 4, 10, 51));

        when(bookingService.save(requestBooking, "testUser")).thenReturn(expect);
        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBooking)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
        verify(bookingService, times(1)).save(any(RequestBooking.class), any());
    }

    @Test
    @DisplayName("Отмена брони")
    void deleteBooking() throws Exception {
        int id = 1;
        mockMvc.perform(delete("/bookings/{id}", id))
                .andExpect(status().isNoContent());
        verify(bookingService, times(1)).delete(id);
    }

    @Test
    @DisplayName("Получение всех броней")
    void getAllBooking() throws Exception {
        UUID uuid = UUID.randomUUID();
        LocalDateTime timeCreate = LocalDateTime.now();
        LocalDateTime confirmTime = timeCreate.plusDays(7);
        EventsDTO eventsDTO = EventsDTO.builder()
                .id(1)
                .title("Test Event")
                .description("Test Description")
                .dateTime(LocalDateTime.of(2025, 12, 31, 10, 00))
                .totalTickets(100)
                .availableTickets(98)
                .isAvailable(true)
                .build();
        List<BookingDTO> dtoList = List.of(
                new BookingDTO(1, uuid, eventsDTO, "Test1@user.ru", 2, ConfirmStatus.WAIT_CONFIRM, timeCreate, confirmTime),
                new BookingDTO(2, uuid, eventsDTO, "Test2@user.ru", 5, ConfirmStatus.WAIT_CONFIRM, timeCreate, confirmTime),
                new BookingDTO(3, uuid, eventsDTO, "Test3@user.ru", 7, ConfirmStatus.WAIT_CONFIRM, timeCreate, confirmTime)
        );

        when(bookingService.findAll()).thenReturn(dtoList);

        mockMvc.perform(get("/admin/bookings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));

        verify(bookingService, times(1)).findAll();

    }

    @Test
    @DisplayName("Проверка подтверждения.")
    void confirm() throws Exception {
        int id = 1;
        mockMvc.perform(put("/admin/bookings/{id}/confirm", id))
                .andExpect(status().isOk());
        verify(bookingService, times(1)).confirm(id);
    }

    @Test
    @DisplayName("Удаление бронирования.")
    void deleteForAdmin() throws Exception {
        int id = 1;
        mockMvc.perform(delete("/admin/bookings/{id}", id))
                .andExpect(status().isNoContent());
        verify(bookingService, times(1)).delete(id);
    }
}