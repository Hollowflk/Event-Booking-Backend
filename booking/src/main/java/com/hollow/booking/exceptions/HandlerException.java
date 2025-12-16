package com.hollow.booking.exceptions;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class HandlerException {

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Map<String, String> handlerValidationException(MethodArgumentNotValidException ex) {
        log.error("Ошибка валидации запроса", ex);
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return errors;
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(UserIsNotOwnerBookingException.class)
    public Map<String, String> handlerUserIsNotOwnerException(UserIsNotOwnerBookingException ex) {
        log.warn("{}", ex.getMessage());
        return Map.of("message", ex.getMessage());
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(BookingNotFoundException.class)
    public Map<String, String> handlerBookingNotFoundException(BookingNotFoundException ex) {
        log.warn("{}", ex.getMessage());
        return Map.of("message", ex.getMessage());
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(UserNotFoundException.class)
    public Map<String, String> handlerUserNotFoundException(UserNotFoundException ex) {
        log.warn("{}", ex.getMessage());
        return Map.of("message", ex.getMessage());
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(EventsNotFoundException.class)
    public Map<String, String> handlerEventsNotFoundException(EventsNotFoundException ex) {
        log.warn("{}", ex.getMessage());
        return Map.of("message", ex.getMessage());
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(ThereAreNotEnoughSeatsToReserve.class)
    public Map<String, String> handlerThereAreNotEnoughSeatsToReserve(ThereAreNotEnoughSeatsToReserve ex) {
        log.warn("{}", ex.getMessage());
        return Map.of("message", ex.getMessage());
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(SchedulerServiceException.class)
    public Map<String, String> handlerSchedulerServiceException(SchedulerServiceException ex) {
        log.error("Ошибка",ex);
        return Map.of("error", ex.getMessage());
    }
}
