package com.hollow.booking.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hollow.booking.dto.BookingDTO;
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


    @Test
    @DisplayName("Получение бронирования пользователя")
    void getBooking() throws Exception {
        UUID uuid = UUID.randomUUID();
        LocalDateTime timeCreate = LocalDateTime.now();
        LocalDateTime confirmTime = timeCreate.plusDays(7);
        List<BookingDTO> dtoList = List.of(
                new BookingDTO(1, uuid, 1, 1, timeCreate, confirmTime, ConfirmStatus.WAIT_CONFIRM),
                new BookingDTO(2, uuid, 2, 1, timeCreate, confirmTime, ConfirmStatus.WAIT_CONFIRM),
                new BookingDTO(3, uuid, 3, 1, timeCreate, confirmTime, ConfirmStatus.WAIT_CONFIRM)
        );


        when(bookingService.findBookingByUsername("testUser")).thenReturn(dtoList);
        mockMvc.perform(get("/api/v1/bookings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$.length()").value(3));
        verify(bookingService, times(1)).findBookingByUsername("testUser");

    }

    @Test
    @DisplayName("Создание бронирования")
    void create() throws Exception {
        RequestBooking requestBooking = new RequestBooking(1, 1);
        BookingDTO expect = new BookingDTO(1, UUID.randomUUID(), 1, 1, LocalDateTime.of(2025, 11, 27, 10,51),
                LocalDateTime.of(2025, 12, 4, 10,51), ConfirmStatus.WAIT_CONFIRM);

        when(bookingService.save(requestBooking, "testUser")).thenReturn(expect);
        mockMvc.perform(post("/api/v1/bookings")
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
        mockMvc.perform(delete("/api/v1/bookings/{id}", id))
                .andExpect(status().isNoContent());
        verify(bookingService, times(1)).delete(id);
    }

    @Test
    @DisplayName("Получение всех броней")
    void getAllBooking() throws Exception {
        UUID uuid = UUID.randomUUID();
        LocalDateTime timeCreate = LocalDateTime.now();
        LocalDateTime confirmTime = timeCreate.plusDays(7);
        List<BookingDTO> dtoList = List.of(
                new BookingDTO(1, uuid, 1, 1, timeCreate, confirmTime, ConfirmStatus.WAIT_CONFIRM),
                new BookingDTO(2, uuid, 2, 1, timeCreate, confirmTime, ConfirmStatus.WAIT_CONFIRM),
                new BookingDTO(3, uuid, 3, 1, timeCreate, confirmTime, ConfirmStatus.WAIT_CONFIRM)
        );

        when(bookingService.findAll()).thenReturn(dtoList);

        mockMvc.perform(get("/api/v1/admin/bookings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));

        verify(bookingService, times(1)).findAll();

    }

    @Test
    @DisplayName("Проверка подтверждения.")
    void confirm() throws Exception {
        int id = 1;
        mockMvc.perform(put("/api/v1/admin/bookings/{id}/confirm", id))
                .andExpect(status().isOk());
        verify(bookingService, times(1)).confirm(id);
    }

    @Test
    @DisplayName("Удаление бронирования.")
    void deleteForAdmin() throws Exception {
        int id = 1;
        mockMvc.perform(delete("/api/v1/admin/bookings/{id}", id))
                .andExpect(status().isNoContent());
        verify(bookingService, times(1)).delete(id);
    }
}