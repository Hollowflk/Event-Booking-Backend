package com.hollow.booking.exceptions;

import com.hollow.booking.dto.response.ErrorResponse;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Hidden
@RestControllerAdvice
@Slf4j
public class HandlerException {

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ErrorResponse handlerValidationException(MethodArgumentNotValidException ex) {
        log.error("Ошибка валидации запроса", ex);
        ErrorResponse errorResponse = new ErrorResponse();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errorResponse.setError(fieldName);
            errorResponse.setMessage(errorMessage);
        });
        return errorResponse;
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(UserIsNotOwnerBookingException.class)
    public ErrorResponse handlerUserIsNotOwnerException(UserIsNotOwnerBookingException ex) {
        log.warn("{}", ex.getMessage());
        return new ErrorResponse("400", ex.getMessage());
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(BookingNotFoundException.class)
    public ErrorResponse handlerBookingNotFoundException(BookingNotFoundException ex) {
        log.warn("{}", ex.getMessage());
        return new ErrorResponse("404", ex.getMessage());
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(UserNotFoundException.class)
    public ErrorResponse handlerUserNotFoundException(UserNotFoundException ex) {
        log.warn("{}", ex.getMessage());
        return new ErrorResponse("404", ex.getMessage());
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(EventsNotFoundException.class)
    public ErrorResponse handlerEventsNotFoundException(EventsNotFoundException ex) {
        log.warn("{}", ex.getMessage());
        return new ErrorResponse("404", ex.getMessage());
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(ThereAreNotEnoughSeatsToReserve.class)
    public ErrorResponse handlerThereAreNotEnoughSeatsToReserve(ThereAreNotEnoughSeatsToReserve ex) {
        log.warn("{}", ex.getMessage());
        return new ErrorResponse("400", ex.getMessage());
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(SchedulerServiceException.class)
    public ErrorResponse handlerSchedulerServiceException(SchedulerServiceException ex) {
        log.error("Ошибка",ex);
        return new ErrorResponse("500", ex.getMessage());
    }
}
