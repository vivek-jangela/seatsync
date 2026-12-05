package com.seatsync.backend.entity;

import jakarta.persistence.*;
import lombok.*;
@Entity
@Table(name = "movies")
@Getter @Setter @NoArgsConstructor
public class Movie {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String language;
    private Integer durationMinutes;
    private String posterUrl;
}
