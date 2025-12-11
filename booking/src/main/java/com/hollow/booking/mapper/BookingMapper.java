package com.hollow.booking.mapper;

import com.hollow.booking.dto.BookingDTO;
import com.hollow.booking.entity.Booking;
import com.hollow.booking.entity.Events;
import com.hollow.booking.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingMapper {

    private final EventsMapper eventsMapper;
    
    public BookingDTO toDTO(Booking booking) {
        log.info("Преобразование booking -> bookingDto");
        return BookingDTO.builder()
                .id(booking.getId())
                .userId(booking.getUser().getId())
                .event(eventsMapper.toDTO(booking.getEvents()))
                .customerEmail(booking.getUser().getUsername())
                .ticketCount(booking.getBookingPlaces())
                .confirm(booking.getConfirmStatus())
                .createdAt(booking.getTimeCreate())
                .expiryTime(booking.getConfirmationTime())
                .build();
    }

    public Booking toEntity(BookingDTO dto) {
        log.info("Преобразование bookingDto -> booking");
        User user = new User();
        user.setId(dto.userId());

        Events events = eventsMapper.toEntity(dto.event());

        return Booking.builder()
                .id(dto.id())
                .user(user)
                .events(events)
                .bookingPlaces(dto.ticketCount())
                .timeCreate(dto.createdAt())
                .confirmationTime(dto.expiryTime())
                .confirmStatus(dto.confirm())
                .build();
    }
}