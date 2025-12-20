package com.hollow.booking.services.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EmailNotificationTest {

    @Mock
    private JavaMailSender mailSender;
    private EmailNotification emailNotification;

    @BeforeEach
    void setUp() {
        emailNotification = new EmailNotification(mailSender);
    }

    @Test
    void send() {
        String to = "usertest@mail.com";
        String subject = "Some subject";
        String message = "Some message";
        SimpleMailMessage simpleMailMessage = new SimpleMailMessage();
        simpleMailMessage.setTo(to);
        simpleMailMessage.setSubject(subject);
        simpleMailMessage.setText(message);
        emailNotification.send(to, subject, message);
        verify(mailSender, times(1)).send(simpleMailMessage);
    }
}