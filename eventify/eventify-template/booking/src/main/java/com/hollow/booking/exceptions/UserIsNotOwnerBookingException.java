package com.hollow.booking.exceptions;

public class UserIsNotOwnerBookingException extends RuntimeException {
    public UserIsNotOwnerBookingException(String message) {
        super(message);
    }
}
