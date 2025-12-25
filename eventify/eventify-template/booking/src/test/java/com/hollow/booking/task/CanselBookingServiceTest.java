package com.hollow.booking.task;

import com.hollow.booking.entity.Booking;
import com.hollow.booking.entity.Events;
import com.hollow.booking.entity.User;
import com.hollow.booking.enums.UsersRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.quartz.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CanselBookingServiceTest {

    private Booking booking;
    private String userId;

    @Mock
    private Scheduler scheduler;

    @Captor
    ArgumentCaptor<JobDetail> jobDetailArgumentCaptor;

    @Captor
    ArgumentCaptor<Trigger> triggerArgumentCaptor;

    private CanselBookingService canselBookingService;

    @BeforeEach
    void setUp() {
        User user = new User(UUID.randomUUID(), "Test@user.ru", "password", UsersRole.USER);
        userId = user.getId().toString();
        Events events = new Events(1, "event", "event", LocalDate.of(2025, 12, 15), LocalTime.of(12, 0), 10, "", 10, true);
        booking = new Booking(1, user, events, 2, LocalDateTime.now(), LocalDateTime.now().plusDays(7), false);
        canselBookingService = new CanselBookingService(scheduler);
    }

    @Test
    @DisplayName("Создание задачи по отмене бронирования.")
    void canselBookingIfConfirmationTimeEnd() throws SchedulerException {
        when(scheduler.checkExists(any(TriggerKey.class))).thenReturn(false);
        canselBookingService.canselBookingIfConfirmationTimeEnd(booking);
        verify(scheduler).scheduleJob(jobDetailArgumentCaptor.capture(), triggerArgumentCaptor.capture());

        JobDetail jobDetail = jobDetailArgumentCaptor.getValue();
        assertEquals("job_" + userId, jobDetail.getKey().getName());
        assertEquals("canselBookingGroup", jobDetail.getKey().getGroup());
        assertEquals(1, jobDetail.getJobDataMap().getInt("bookingId"));

        Trigger trigger = triggerArgumentCaptor.getValue();
        assertEquals("trigger_" + userId, trigger.getKey().getName());
    }
}