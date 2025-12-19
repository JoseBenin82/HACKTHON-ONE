package com.hackathon.flightontime.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatsResponse {

    private LocalDate fecha;
    private Integer totalVuelos;
    private Double porcentajeRetrasos;
    private Double promedioProbabilidad;
    private Map<String, Integer> prediccionesPorHora;
}
