package com.hollow.booking.dto.requests;


import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record RequestBooking(

        @Min(value = 1, message = "Id не может быть меньше одного")
        int eventId,

        @Min(value = 1, message = "Количество билетов не может быть меньше одного")
        @Max(value = 10, message = "Количество билетов не может быть больше 10")
        int ticketCount
) {
}
