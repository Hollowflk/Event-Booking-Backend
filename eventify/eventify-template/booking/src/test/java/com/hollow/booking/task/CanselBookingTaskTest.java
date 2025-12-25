package com.hollow.booking.task;

import com.hollow.booking.dto.BookingDTO;
import com.hollow.booking.entity.Events;
import com.hollow.booking.entity.User;
import com.hollow.booking.enums.UsersRole;
import com.hollow.booking.mapper.BookingMapper;
import com.hollow.booking.mapper.EventsMapper;
import com.hollow.booking.services.BookingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CanselBookingTaskTest {

    private CanselBookingTask canselBookingTask;

    @Mock
    private JobExecutionContext context;

    @Mock
    private BookingService bookingService;

    private BookingDTO expectedDTO;

    @BeforeEach
    void setUp() {
        User user = new User(UUID.randomUUID(), "Test@user.ru", "password", UsersRole.USER);
        EventsMapper eventsMapper = new EventsMapper();
        BookingMapper bookingMapper = new BookingMapper(eventsMapper);
        Events events = new Events(1, "event", "event", LocalDate.of(2025, 12, 15), LocalTime.of(12, 0), 10, "", 10, true);
        expectedDTO = BookingDTO.builder()
                .id(1)
                .userId(user.getId())
                .event(eventsMapper.toDTO(events))
                .customerEmail(user.getUsername())
                .ticketCount(1)
                .confirmed(false)
                .createdAt(LocalDateTime.now())
                .expiryTime(LocalDateTime.now().plusDays(7))
                .build();
        canselBookingTask = new CanselBookingTask(bookingService, bookingMapper);
    }

    @Test
    @DisplayName("Проверка выполнения задачи")
    void execute() throws JobExecutionException {
        int bookingId = expectedDTO.id();
        JobDataMap jobDataMap = new JobDataMap();
        jobDataMap.put("bookingId", 1);
        when(context.getMergedJobDataMap()).thenReturn(jobDataMap);
        when(bookingService.findById(bookingId)).thenReturn(expectedDTO);
        canselBookingTask.execute(context);
        verify(bookingService, times(1)).delete(bookingId);
    }
}