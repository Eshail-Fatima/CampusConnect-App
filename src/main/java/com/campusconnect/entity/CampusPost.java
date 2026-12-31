package com.campusconnect.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.*;

/** An event, or a lost / found item. */
@Entity @Getter @Setter @NoArgsConstructor
public class CampusPost {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String type;
    private String title;
    @Column(length = 2000)
    private String details;
    private String place;
    private LocalDate date;
    private LocalTime reportingTime;
    @ManyToOne @JoinColumn(name = "owner_id")
    private User owner;
}
