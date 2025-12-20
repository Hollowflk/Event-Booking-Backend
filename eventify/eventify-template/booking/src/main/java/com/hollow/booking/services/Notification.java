package com.hollow.booking.services;

public interface Notification {

    void send(String to, String subject, String message);
}
