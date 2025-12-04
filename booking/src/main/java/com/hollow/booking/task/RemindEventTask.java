package com.hollow.booking.task;

import com.hollow.booking.services.impl.EmailNotification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class RemindEventTask implements Job {

    private final EmailNotification emailNotification;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        log.info("Отправка уведомлений о предостоящем мероприятии");
        String to = jobExecutionContext.getMergedJobDataMap().getString("to");
        String subject = "Уведомление о предстоящем мероприятии";
        String message = String.format("У вас запланировано мероприятие%s ", "event");
        emailNotification.send(to, subject, message);
    }
}
