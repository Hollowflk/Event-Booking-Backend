package com.hollow.booking.exceptions;

public class ThereAreNotEnoughSeatsToReserve extends RuntimeException {
    public ThereAreNotEnoughSeatsToReserve(String message) {
        super(message);
    }
}
