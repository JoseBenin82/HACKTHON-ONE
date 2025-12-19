package com.hackathon.flightontime.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchPredictionResponse {

    private Integer totalProcesados;
    private List<BatchPredictionItem> predicciones;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BatchPredictionItem {
        private Integer fila;
        private String prevision;
        private Double probabilidad;
        private Double distanciaCalculada;
    }
}
