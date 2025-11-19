package com.hollow.booking.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "events")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Events {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "name")
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "price")
    private int price;

    @Column(name = "date")
    private LocalDate date;

    @Column(name = "time")
    private LocalTime time;

    @Column(name = "category")
    private String category;

    @ManyToOne
    @JoinColumn(name = "location_id")
    private Location location;

    public Events(String name, String description, int price, LocalDate date, LocalTime time, String category, Location location) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.date = date;
        this.time = time;
        this.category = category;
        this.location = location;
    }
}
