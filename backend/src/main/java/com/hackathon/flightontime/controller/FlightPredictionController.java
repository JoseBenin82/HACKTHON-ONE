package com.hackathon.flightontime.controller;

import com.hackathon.flightontime.model.*;
import com.hackathon.flightontime.service.FlightPredictionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Flight Prediction API", description = "API para predicción de retrasos de vuelos")
public class FlightPredictionController {

    private final FlightPredictionService predictionService;

    @PostMapping("/predict")
    @Operation(summary = "Predecir retraso de vuelo", description = "Predice si un vuelo llegará a tiempo o con retraso")
    public ResponseEntity<?> predict(@Valid @RequestBody FlightRequest request) {
        try {
            log.info("Recibida solicitud de predicción: {}", request);
            FlightResponse response = predictionService.predictFlight(request);
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            log.error("Error de validación: {}", e.getMessage());
            ErrorResponse error = ErrorResponse.builder()
                    .error("Aeropuerto no encontrado")
                    .codigo("AIRPORT_NOT_FOUND")
                    .detalles(e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);

        } catch (Exception e) {
            log.error("Error en predicción: {}", e.getMessage(), e);
            ErrorResponse error = ErrorResponse.builder()
                    .error("Error interno del servidor")
                    .codigo("INTERNAL_ERROR")
                    .detalles(e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/stats")
    @Operation(summary = "Estadísticas del día", description = "Obtiene estadísticas de predicciones del día actual")
    public ResponseEntity<StatsResponse> getStats() {
        try {
            log.info("Recibida solicitud de estadísticas");
            StatsResponse response = predictionService.getStats();
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error obteniendo estadísticas: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/predict/batch")
    @Operation(summary = "Predicción por lotes", description = "Procesa un archivo CSV con múltiples vuelos")
    public ResponseEntity<?> predictBatch(@RequestParam("file") MultipartFile file) {
        try {
            log.info("Recibida solicitud de predicción por lotes: {}", file.getOriginalFilename());

            if (file.isEmpty()) {
                ErrorResponse error = ErrorResponse.builder()
                        .error("Archivo vacío")
                        .codigo("EMPTY_FILE")
                        .detalles("El archivo CSV está vacío")
                        .timestamp(LocalDateTime.now())
                        .build();
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            BatchPredictionResponse response = predictionService.predictBatch(file);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error en predicción por lotes: {}", e.getMessage(), e);
            ErrorResponse error = ErrorResponse.builder()
                    .error("Error procesando archivo")
                    .codigo("FILE_PROCESSING_ERROR")
                    .detalles(e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Verifica el estado del servicio")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }
}
