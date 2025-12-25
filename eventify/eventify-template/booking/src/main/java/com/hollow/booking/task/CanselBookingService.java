package com.hollow.booking.task;

import com.hollow.booking.entity.Booking;
import com.hollow.booking.entity.User;
import com.hollow.booking.exceptions.SchedulerServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class CanselBookingService {

    private final Scheduler scheduler;
    private static final String TRIGGER_NAME = "trigger_";
    private static final String JOB_NAME = "job_";
    private static final String CANSEL_BOOKING_GROUP = "canselBookingGroup";

    private JobDetail getJobDetail(String userId, int bookingId) {
        log.info("Создание jobDetail с id {}", userId);
        return JobBuilder.newJob(CanselBookingTask.class)
                .withIdentity(JOB_NAME + userId, CANSEL_BOOKING_GROUP)
                .usingJobData("bookingId", bookingId)
                .build();
    }

    private Trigger getTrigger(String userId, String cronExpression) {
        log.info("Создание trigger с id {}", userId);
        return TriggerBuilder.newTrigger()
                .withIdentity(TRIGGER_NAME + userId, CANSEL_BOOKING_GROUP)
                .startNow()
                .withSchedule(CronScheduleBuilder.cronSchedule(cronExpression))
                .build();
    }

    public void canselBookingIfConfirmationTimeEnd(Booking booking) {
        LocalDateTime confirmationTime = booking.getConfirmationTime();
        User user = booking.getUser();
        String userId = user.getId().toString();
        int bookingId = booking.getId();
        String cronExpression = createCronExpression(confirmationTime);
        TriggerKey triggerKey = TriggerKey.triggerKey(TRIGGER_NAME + userId, CANSEL_BOOKING_GROUP);
        try {
            if (scheduler.checkExists(triggerKey)) {
                log.info("trigger задачи по отмене бронирования найден.");
                Trigger newTrigger = getTrigger(userId, cronExpression);
                scheduler.rescheduleJob(triggerKey, newTrigger);
            } else {
                log.info("Создание задачи по отмене бронирования.");

                scheduler.scheduleJob(
                        getJobDetail(userId, bookingId),
                        getTrigger(userId, cronExpression)
                );
            }
        } catch (SchedulerException e) {
            throw new SchedulerServiceException("Не удалось создать задачу.", e);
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
}
