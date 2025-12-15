package com.hollow.booking.repository;

import com.hollow.booking.entity.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Integer> {

    Page<Booking> findAllByEvents_Id(Integer eventId, Pageable pageable);
    Page<Booking> findAllByConfirmStatusFalse(Pageable pageable);
    Page<Booking> findAllByEvents_IdAndConfirmStatusFalse(Integer eventId, Pageable pageable);
}
