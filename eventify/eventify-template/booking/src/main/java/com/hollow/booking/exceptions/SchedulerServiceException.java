package com.hollow.booking.exceptions;

public class SchedulerServiceException extends RuntimeException {
    public SchedulerServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
