package com.hollow.booking.task;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ScheduleService {

    private final Scheduler scheduler;
    private static final String TRIGGER_NAME = "trigger_";
    private static final String JOB_NAME = "job_";
    private static final String NOTIFICATION_GROUP = "notificationGroup";

    public ScheduleService(Scheduler scheduler) {
        this.scheduler = scheduler;
    }

    private JobDetail getJobDetail(String userId, String username) {
        log.info("Создание jobDetail с id {} и именем {}", userId, username);
        return JobBuilder.newJob(RemindEventTask.class)
                .withIdentity(JOB_NAME + userId, NOTIFICATION_GROUP)
                .usingJobData("to", username)
                .build();
    }

    private Trigger getTrigger(String userId, int remindHour) {
        log.info("Создание trigger с id {}", userId);
        return TriggerBuilder.newTrigger()
                .withIdentity(TRIGGER_NAME + userId, NOTIFICATION_GROUP)
                .startNow()
                .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                        .withIntervalInHours(remindHour)
                        .repeatForever())
                .build();
    }

    public void doScheduler(String userId, String username, int remindHour) {
        log.info("Начинается выполняться doScheduler");
        TriggerKey triggerKey = TriggerKey.triggerKey(TRIGGER_NAME + userId, NOTIFICATION_GROUP);
        try {
            if (scheduler.checkExists(triggerKey)) {
                log.info("trigger найден");
                Trigger newTrigger = getTrigger(userId, remindHour);
                scheduler.rescheduleJob(triggerKey, newTrigger);
            } else {
                log.info("Создание задачи");
                scheduler.scheduleJob(getJobDetail(userId, username), getTrigger(userId, remindHour));
            }
        } catch (SchedulerException e) {
            throw new RuntimeException(e);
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
            throw new RuntimeException(e);
        }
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
