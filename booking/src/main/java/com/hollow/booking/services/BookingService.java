package com.hollow.booking.services;


import com.hollow.booking.dto.BookingDTO;
import com.hollow.booking.dto.requests.RequestBooking;
import com.hollow.booking.entity.Booking;

import java.util.List;

public interface BookingService {

    List<BookingDTO> findAll();
    BookingDTO findById(int id);
    List<BookingDTO> findBookingByUsername(String username);
    BookingDTO save(RequestBooking request, String username);
    BookingDTO update(Booking updatedBooking);
    void confirm(int id);
    void delete(int id);
}
