package com.hollow.booking.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record EventsDTO(int id, String name, String description,
                        int price, LocalDate date, LocalTime time,
                        String category, LocationDTO locationDTO) {
}
