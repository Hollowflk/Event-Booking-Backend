package com.hollow.booking.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "booking")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "events_id")
    private Events events;

    @Column(name = "booking_places")
    private int bookingPlaces;

    @Column(name = "time_create")
    private LocalDateTime timeCreate;

    @Column(name = "confirmation_time")
    private LocalDateTime confirmationTime;

    @Column(name = "confirm_status")
    private boolean confirmStatus;
}
