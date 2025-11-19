package com.hollow.booking.services.impl;

import com.hollow.booking.dto.BookingDTO;
import com.hollow.booking.exceptions.BookingNotFoundException;
import com.hollow.booking.entity.Booking;
import com.hollow.booking.mapper.BookingMapper;
import com.hollow.booking.repository.BookingRepository;
import com.hollow.booking.services.BookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService {

    private final BookingRepository repository;
    private final BookingMapper bookingMapper;

    @Override
    @Transactional(readOnly = true)
    public List<BookingDTO> findAll() {
        log.info("Поиск всех броней");
        return repository.findAll().stream()
                .map(bookingMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BookingDTO findById(int id) {
        log.info("Поиск брони по id {}", id);
        return bookingMapper.toDTO(repository.findById(id).orElseThrow(() -> new BookingNotFoundException("Бронь не найдена!")));
    }

    @Override
    @Transactional
    public BookingDTO save(Booking booking) {
        log.info("Сохранение брони");
        return bookingMapper.toDTO(repository.save(booking));
    }

    @Override
    @Transactional
    public BookingDTO update(Booking updatedBooking) {
        log.info("Обновление брони");
        return bookingMapper.toDTO(repository.save(updatedBooking));
    }

    @Override
    @Transactional
    public void delete(int id) {
        log.info("Удаление брони с id {}", id);
        repository.deleteById(id);
    }
}
