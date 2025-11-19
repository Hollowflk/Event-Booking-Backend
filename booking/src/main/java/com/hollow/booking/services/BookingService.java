package com.hollow.booking.services;


import com.hollow.booking.dto.BookingDTO;
import com.hollow.booking.entity.Booking;

import java.util.List;

public interface BookingService {

    List<BookingDTO> findAll();
    BookingDTO findById(int id);
    BookingDTO save(Booking booking);
    BookingDTO update(Booking updatedBooking);
    void delete(int id);
}
