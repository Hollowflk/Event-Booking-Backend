package com.hollow.booking.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "notification_setting")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class NotificationSetting {

    @Id
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "notification_about_new_event")
    private boolean notificationAboutNewEvent;

    @Column(name = "remind_about_event")
    private boolean remindAboutEvent;

    @Column(name = "remind_hour")
    private int remindHour;
}