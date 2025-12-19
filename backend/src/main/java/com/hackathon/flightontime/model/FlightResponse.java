package com.hackathon.flightontime.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlightResponse {

    private String prevision;
    private Double probabilidad;
    private Double distanciaCalculada;
    private String climaOrigen;
    private Map<String, Double> importanciaVariables;
    private LocalDateTime timestamp;
}
