package com.hollow.booking.task;

import com.hollow.booking.entity.Booking;
import com.hollow.booking.entity.Events;
import com.hollow.booking.entity.NotificationSetting;
import com.hollow.booking.entity.User;
import com.hollow.booking.enums.ConfirmStatus;
import com.hollow.booking.enums.UsersRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.quartz.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScheduleServiceTest {

    @Mock
    private Scheduler scheduler;

    @InjectMocks
    private ScheduleService scheduleService;

    @Captor
    ArgumentCaptor<JobDetail> jobDetailArgumentCaptor;

    @Captor
    ArgumentCaptor<Trigger> triggerArgumentCaptor;

    @Test
    @DisplayName("Создание задачи")
    void doScheduler() throws SchedulerException {
        UUID userId = UUID.randomUUID();
        User user = new User(userId, "Test@user.ru", "password", UsersRole.USER);
        NotificationSetting setting = new NotificationSetting(UUID.randomUUID(), user, true, true, 12);
        user.setSetting(setting);
        Events events = new Events(1, "evet", "event", LocalDate.now(), LocalTime.now(), 10, 10, true);
        Booking booking = new Booking(1, user, events, 2, LocalDateTime.now(), LocalDateTime.now().plusDays(7), ConfirmStatus.WAIT_CONFIRM);
        when(scheduler.checkExists(any(TriggerKey.class))).thenReturn(false);
        scheduleService.doScheduler(user, booking);
        verify(scheduler).scheduleJob(jobDetailArgumentCaptor.capture(), triggerArgumentCaptor.capture());

        JobDetail jobDetail = jobDetailArgumentCaptor.getValue();
        assertEquals("job_" + userId, jobDetail.getKey().getName());
        assertEquals("notificationGroup", jobDetail.getKey().getGroup());
        assertEquals("Test@user.ru", jobDetail.getJobDataMap().getString("to"));

        Trigger trigger = triggerArgumentCaptor.getValue();
        assertEquals("trigger_" + userId, trigger.getKey().getName());
    }

    @Test
    @DisplayName("Пересоздание задачи")
    void rescheduleJob() throws SchedulerException {
        UUID userId = UUID.randomUUID();
        User user = new User(userId, "Test@user.ru", "password", UsersRole.USER);
        NotificationSetting setting = new NotificationSetting(UUID.randomUUID(), user, true, true, 12);
        user.setSetting(setting);
        Events events = new Events(1, "evet", "event", LocalDate.now(), LocalTime.now(), 10, 10, true);
        Booking booking = new Booking(1, user, events, 2, LocalDateTime.now(), LocalDateTime.now().plusDays(7), ConfirmStatus.WAIT_CONFIRM);
        TriggerKey triggerKey = TriggerKey.triggerKey("trigger_" + userId, "notificationGroup");
        when(scheduler.checkExists(triggerKey)).thenReturn(true);
        scheduleService.doScheduler(user, booking);
        verify(scheduler).rescheduleJob(eq(triggerKey), any());
    }

    @Test
    @DisplayName("Удаление задачи")
    void canselNotification() throws SchedulerException {
        TriggerKey triggerKey = TriggerKey.triggerKey("trigger_123", "notificationGroup");
        when(scheduler.checkExists(triggerKey)).thenReturn(true);
        scheduleService.canselNotification("123");
        verify(scheduler).deleteJob(new JobKey("job_123", "notificationGroup"));
    }
}