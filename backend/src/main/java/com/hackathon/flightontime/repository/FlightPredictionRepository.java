package com.hackathon.flightontime.repository;

import com.hackathon.flightontime.entity.FlightPrediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FlightPredictionRepository extends JpaRepository<FlightPrediction, Long> {

    List<FlightPrediction> findByTimestampBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT COUNT(f) FROM FlightPrediction f WHERE f.timestamp >= :start AND f.timestamp < :end")
    Long countByTimestampBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT COUNT(f) FROM FlightPrediction f WHERE f.prediction = 'RETRASADO' AND f.timestamp >= :start AND f.timestamp < :end")
    Long countDelayedByTimestampBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT AVG(f.probability) FROM FlightPrediction f WHERE f.timestamp >= :start AND f.timestamp < :end")
    Double averageProbabilityByTimestampBetween(LocalDateTime start, LocalDateTime end);
}
