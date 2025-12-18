package com.hollow.booking.task;

import com.hollow.booking.entity.Booking;
import com.hollow.booking.entity.Events;
import com.hollow.booking.mapper.BookingMapper;
import com.hollow.booking.services.BookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class CanselBookingTask implements Job {

    private final BookingService bookingService;
    private final BookingMapper bookingMapper;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        int bookingId = context.getMergedJobDataMap().getInt("bookingId");
        Booking booking = bookingMapper.toEntity(bookingService.findById(bookingId));
        Events events = booking.getEvents();
        if (!booking.isConfirmStatus()) {
            log.info("Бронь {} для мероприятия {} на дату {}:{} была отменена.",
                    booking.getId(), events.getTitle(), events.getDate(), events.getTime());
            bookingService.delete(bookingId);
        }
    }
}
