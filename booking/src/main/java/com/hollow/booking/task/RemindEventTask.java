package com.hollow.booking.task;

import com.hollow.booking.dto.EventsDTO;
import com.hollow.booking.services.EventsService;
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
    private final EventsService eventsService;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        int eventId = jobExecutionContext.getMergedJobDataMap().getInt("eventId");
        EventsDTO eventsDTO = eventsService.findById(eventId);
        String to = jobExecutionContext.getMergedJobDataMap().getString("to");
        String subject = "Уведомление о предстоящем мероприятии";
        String message = String.format("У вас запланировано мероприятие%s ", eventsDTO);
        log.info("Отправка уведомлений о предстоящем мероприятии");
        emailNotification.send(to, subject, message);
    }
}
