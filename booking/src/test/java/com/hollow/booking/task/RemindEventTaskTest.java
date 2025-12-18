package com.hollow.booking.task;

import com.hollow.booking.dto.EventsDTO;
import com.hollow.booking.services.EventsService;
import com.hollow.booking.services.impl.EmailNotification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RemindEventTaskTest {

    private RemindEventTask remindEventTask;

    @Mock
    private EmailNotification emailNotification;

    @Mock
    private EventsService eventsService;

    @Mock
    private JobExecutionContext context;

    private EventsDTO eventsDTO;

    @BeforeEach
    void setUp() {
        remindEventTask = new RemindEventTask(emailNotification, eventsService);
        eventsDTO = EventsDTO.builder()
                .id(1)
                .title("Some title")
                .description("Some description")
                .dateTime(LocalDateTime.now())
                .totalTickets(100)
                .availableTickets(100)
                .isAvailable(true)
                .build();
    }

    @Test
    void execute() throws JobExecutionException {
        int eventID = eventsDTO.id();
        JobDataMap jobDataMap = new JobDataMap();
        jobDataMap.put("eventId", eventID);
        jobDataMap.put("to", "userTest@mail.com");
        jobDataMap.put("subject", eventsDTO.title());
        jobDataMap.put("message", "У вас запланировано мероприятие");

        when(context.getMergedJobDataMap()).thenReturn(jobDataMap);
        when(eventsService.findById(eventID)).thenReturn(eventsDTO);
        remindEventTask.execute(context);
        verify(emailNotification, times(1)).send(anyString(), anyString(), anyString());
    }
}