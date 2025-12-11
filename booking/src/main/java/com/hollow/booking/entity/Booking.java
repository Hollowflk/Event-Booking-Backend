package com.hollow.booking.entity;

import com.hollow.booking.enums.ConfirmStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "booking")
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "events_id")
    private Events events;

    @Column(name = "booking_places")
    private int bookingPlaces;

    @Column(name = "time_create")
    private LocalDateTime timeCreate;

    @Column(name = "confirmation_time")
    private LocalDateTime confirmationTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "confirm_status")
    private ConfirmStatus confirmStatus;
}
