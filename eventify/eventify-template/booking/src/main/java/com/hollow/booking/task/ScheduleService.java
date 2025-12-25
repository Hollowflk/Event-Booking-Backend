package com.hollow.booking.task;

import com.hollow.booking.entity.Booking;
import com.hollow.booking.entity.Events;
import com.hollow.booking.entity.User;
import com.hollow.booking.exceptions.SchedulerServiceException;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ScheduleService {

    private final Scheduler scheduler;
    private static final String TRIGGER_NAME = "trigger_";
    private static final String JOB_NAME = "job_";
    private static final String NOTIFICATION_GROUP = "notificationGroup";


    private JobDetail getJobDetail(String userId, String username, int eventId) {
        log.info("Создание jobDetail с id {} и именем {}", userId, username);
        return JobBuilder.newJob(RemindEventTask.class)
                .withIdentity(JOB_NAME + userId, NOTIFICATION_GROUP)
                .usingJobData("to", username)
                .usingJobData("event", eventId)
                .build();
    }

    private Trigger getTrigger(String userId, String cronExpression) {
        log.info("Создание trigger с id {}", userId);
        return TriggerBuilder.newTrigger()
                .withIdentity(TRIGGER_NAME + userId, NOTIFICATION_GROUP)
                .startNow()
                .withSchedule(CronScheduleBuilder.cronSchedule(cronExpression))
                .build();
    }

    public void doScheduler(User user, Booking booking) {
        int remindHour = user.getSetting().getRemindHour();
        Events events = booking.getEvents();
        log.info("Начинается выполняться doScheduler");
        LocalDateTime dateTime = LocalDateTime.of(events.getDate(), events.getTime());
        LocalDateTime rememberTime = dateTime.minusHours(remindHour);
        log.info("Время напоминания: {}", rememberTime);
        String cronExpression = createCronExpression(rememberTime);
        TriggerKey triggerKey = TriggerKey.triggerKey(TRIGGER_NAME + user.getId(), NOTIFICATION_GROUP);
        try {
            if (scheduler.checkExists(triggerKey)) {
                log.info("trigger задачи по созданию уведомлений найден.");
                Trigger newTrigger = getTrigger(user.getId().toString(), cronExpression);
                scheduler.rescheduleJob(triggerKey, newTrigger);
            } else {
                log.info("Создание задачи");
                scheduler.scheduleJob(
                        getJobDetail(user.getId().toString(), user.getUsername(), events.getId()),
                        getTrigger(user.getId().toString(), cronExpression)
                );
            }
        } catch (SchedulerException e) {
            throw new SchedulerServiceException("Не удалось создать задачу.", e);
        }
    }

    public void doSchedulerAll(User user) {
        List<Booking> bookingList = user.getBookings();
        if (!bookingList.isEmpty()) {
            bookingList.forEach(booking -> doScheduler(user, booking));
        }
    }

    public void canselNotification(String userId) {
        try {
            TriggerKey triggerKey = TriggerKey.triggerKey(TRIGGER_NAME + userId, NOTIFICATION_GROUP);
            if (scheduler.checkExists(triggerKey)) {
                log.info("Отключение уведомлений.");
                scheduler.deleteJob(new JobKey(JOB_NAME + userId, NOTIFICATION_GROUP));
            }
        } catch (SchedulerException e) {
            throw new SchedulerServiceException("Не удалось отключить уведомление.", e);
        }
    }

    private String createCronExpression(LocalDateTime dateTime) {
        String cronExpression = String.format("0 %d %d %d %d ? %d",
                dateTime.getMinute(),
                dateTime.getHour(),
                dateTime.getDayOfMonth(),
                dateTime.getMonth().getValue(),
                dateTime.getYear());
        log.info("CronExpression: {}", cronExpression);
        return cronExpression;
    }


    @PostConstruct
    public void init() {
        try {
            scheduler.start();
            log.info("ScheduleService запущен");
        } catch (SchedulerException e) {
            throw new RuntimeException(e);
        }
    }

    @PreDestroy
    public void preDestroy() {
        try {
            scheduler.shutdown();
            log.info("ScheduleService остановлен");
        } catch (SchedulerException e) {
            throw new RuntimeException(e);
        }

    }
}
