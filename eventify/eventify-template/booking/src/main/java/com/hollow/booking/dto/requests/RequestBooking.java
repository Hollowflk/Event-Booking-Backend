package com.hollow.booking.dto.requests;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Schema(description = "Тело запроса для создания брони.")
public record RequestBooking(

        @Schema(description = "id мероприятия.", example = "1")
        @Min(value = 1, message = "Id не может быть меньше одного")
        int eventId,

        @Schema(description = "Количество зарезервированных билетов.", example = "7")
        @Min(value = 1, message = "Количество билетов не может быть меньше одного")
        @Max(value = 10, message = "Количество билетов не может быть больше 10")
        int ticketCount
) {
}
