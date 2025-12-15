package com.hollow.booking.services;


import com.hollow.booking.dto.BookingDTO;
import com.hollow.booking.dto.requests.RequestBooking;
import com.hollow.booking.entity.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface BookingService {

    Page<BookingDTO> findAll(Pageable pageable, Integer eventId, boolean unconfirmedOnly);
    BookingDTO findById(int id);
    List<BookingDTO> findBookingByUsername(String username);
    BookingDTO save(RequestBooking request, String username);
    BookingDTO update(Booking updatedBooking);
    void confirm(int id);
    void delete(int id);
}
