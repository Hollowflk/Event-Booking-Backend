package com.hollow.booking.mapper;

import com.hollow.booking.dto.BookingDTO;
import com.hollow.booking.entity.Booking;
import com.hollow.booking.entity.Events;
import com.hollow.booking.entity.User;
import com.hollow.booking.repository.EventsRepository;
import com.hollow.booking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class BookingMapper {
    
    public BookingDTO toDTO(Booking booking) {
        log.info("Преобразование booking -> bookingDto");
        return new BookingDTO(booking.getId(), booking.getUser().getId(), booking.getEvents().getId(),
                booking.getBookingPlaces(), booking.getTimeCreate(), booking.getConfirmationTime(), booking.getConfirmStatus());
    }

    public Booking toEntity(BookingDTO dto) {
        log.info("Преобразование bookingDto -> booking");
        User user = new User();
        user.setId(dto.userId());

        Events events = new Events();
        events.setId(dto.eventsId());

        return new Booking(dto.id(), user, events,
                dto.bookingPlaces(), dto.timeCreate(), dto.confirmationTime(), dto.confirmStatus());
    }
}