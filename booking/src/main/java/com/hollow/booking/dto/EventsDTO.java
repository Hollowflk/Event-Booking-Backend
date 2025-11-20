package com.hollow.booking.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record EventsDTO(int id, String name, String description,
                       String information, LocalDate date, LocalTime time,
                        int places, int availablePlaces, boolean isAvailable) {
}
