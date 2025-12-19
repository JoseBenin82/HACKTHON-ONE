package com.hackathon.flightontime.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "flight_predictions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlightPrediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(columnDefinition = "TEXT")
    private String inputData;

    @Column(length = 20)
    private String prediction;

    private Double probability;

    @Column(length = 50)
    private String airline;

    @Column(length = 10)
    private String origin;

    @Column(length = 10)
    private String destination;

    private Double distance;

    @Column(length = 50)
    private String weather;

    @PrePersist
    protected void onCreate() {
        timestamp = LocalDateTime.now();
    }
}
