package com.hollow.booking.repository;

import com.hollow.booking.entity.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Integer> {

    Page<Booking> findAllByEvents_Id(Integer eventId, Pageable pageable);
    List<Booking> findAllByEvents_Id(Integer eventId);
    Page<Booking> findAllByConfirmStatusFalse(Pageable pageable);
    Page<Booking> findAllByEvents_IdAndConfirmStatusFalse(Integer eventId, Pageable pageable);
}
