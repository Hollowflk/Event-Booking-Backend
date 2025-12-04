package com.hollow.booking.task;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.quartz.*;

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
        when(scheduler.checkExists(any(TriggerKey.class))).thenReturn(false);
        scheduleService.doScheduler("123", "abc", 2);
        verify(scheduler).scheduleJob(jobDetailArgumentCaptor.capture(), triggerArgumentCaptor.capture());

        JobDetail jobDetail = jobDetailArgumentCaptor.getValue();
        assertEquals("job_123", jobDetail.getKey().getName());
        assertEquals("notificationGroup", jobDetail.getKey().getGroup());
        assertEquals("abc", jobDetail.getJobDataMap().getString("to"));

        Trigger trigger = triggerArgumentCaptor.getValue();
        assertEquals("trigger_123", trigger.getKey().getName());
    }

    @Test
    @DisplayName("Пересоздание задачи")
    void rescheduleJob() throws SchedulerException {
        TriggerKey triggerKey = TriggerKey.triggerKey("trigger_123", "notificationGroup");
        when(scheduler.checkExists(triggerKey)).thenReturn(true);
        scheduleService.doScheduler("123", "abc", 2);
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