package com.hackathon.flightontime.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hackathon.flightontime.entity.FlightPrediction;
import com.hackathon.flightontime.model.*;
import com.hackathon.flightontime.repository.FlightPredictionRepository;
import com.hackathon.flightontime.util.AirportDatabase;
import com.hackathon.flightontime.util.DistanceCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class FlightPredictionService {

    private final FlightPredictionRepository repository;
    private final AirportDatabase airportDatabase;
    private final DistanceCalculator distanceCalculator;
    private final WeatherService weatherService;
    private final MLService mlService;
    private final ObjectMapper objectMapper;

    /**
     * Realiza una predicción individual de vuelo
     */
    public FlightResponse predictFlight(FlightRequest request) {
        // Validar aeropuertos
        validateAirports(request.getOrigen(), request.getDestino());

        // Obtener información de aeropuertos
        AirportDatabase.Airport origin = airportDatabase.getAirport(request.getOrigen());
        AirportDatabase.Airport destination = airportDatabase.getAirport(request.getDestino());

        // Calcular distancia si no se proporcionó o es 0
        Double distanciaInput = request.getDistancia();
        double distance;
        if (distanciaInput == null || distanciaInput == 0.0) {
            distance = distanceCalculator.calculateDistance(
                    origin.getLatitude(), origin.getLongitude(),
                    destination.getLatitude(), destination.getLongitude());
        } else {
            distance = distanciaInput;
        }

        // Obtener clima en origen
        String weather = weatherService.getWeather(origin.getLatitude(), origin.getLongitude());

        // Llamar al servicio de ML
        MLService.MLPredictionResponse mlResponse = mlService.predict(
                request.getAerolinea(),
                request.getOrigen(),
                request.getDestino(),
                request.getFecha(),
                distance,
                weather);

        // Guardar en base de datos
        savePrediction(request, mlResponse, distance, weather);

        // Construir respuesta
        return FlightResponse.builder()
                .prevision(mlResponse.getPrediction())
                .probabilidad(mlResponse.getProbability())
                .distanciaCalculada(Math.round(distance * 100.0) / 100.0)
                .climaOrigen(weather)
                .importanciaVariables(mlResponse.getFeatureImportance())
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Procesa un archivo CSV con múltiples vuelos
     */
    public BatchPredictionResponse predictBatch(MultipartFile file) {
        try {
            List<BatchPredictionResponse.BatchPredictionItem> predictions = new ArrayList<>();

            BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()));
            String line;
            int rowNumber = 0;

            // Saltar encabezado
            reader.readLine();

            while ((line = reader.readLine()) != null) {
                rowNumber++;
                String[] fields = line.split(",");

                if (fields.length >= 4) {
                    try {
                        FlightRequest request = new FlightRequest();
                        request.setAerolinea(fields[0].trim());
                        request.setOrigen(fields[1].trim());
                        request.setDestino(fields[2].trim());
                        request.setFecha(LocalDateTime.parse(fields[3].trim()));
                        request.setDistancia(fields.length > 4 ? Double.parseDouble(fields[4].trim()) : 0.0);

                        FlightResponse response = predictFlight(request);

                        predictions.add(BatchPredictionResponse.BatchPredictionItem.builder()
                                .fila(rowNumber)
                                .prevision(response.getPrevision())
                                .probabilidad(response.getProbabilidad())
                                .distanciaCalculada(response.getDistanciaCalculada())
                                .build());

                    } catch (Exception e) {
                        log.error("Error procesando fila {}: {}", rowNumber, e.getMessage());
                    }
                }
            }

            return BatchPredictionResponse.builder()
                    .totalProcesados(predictions.size())
                    .predicciones(predictions)
                    .build();

        } catch (Exception e) {
            throw new RuntimeException("Error procesando archivo CSV: " + e.getMessage());
        }
    }

    /**
     * Obtiene estadísticas del día actual
     */
    public StatsResponse getStats() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);

        Long totalFlights = repository.countByTimestampBetween(startOfDay, endOfDay);
        Long delayedFlights = repository.countDelayedByTimestampBetween(startOfDay, endOfDay);
        Double avgProbability = repository.averageProbabilityByTimestampBetween(startOfDay, endOfDay);

        // Obtener predicciones por hora
        List<FlightPrediction> predictions = repository.findByTimestampBetween(startOfDay, endOfDay);
        Map<String, Integer> predictionsByHour = new LinkedHashMap<>();
        predictionsByHour.put("00-06", 0);
        predictionsByHour.put("06-12", 0);
        predictionsByHour.put("12-18", 0);
        predictionsByHour.put("18-24", 0);

        for (FlightPrediction prediction : predictions) {
            int hour = prediction.getTimestamp().getHour();
            String range = getHourRange(hour);
            predictionsByHour.put(range, predictionsByHour.get(range) + 1);
        }

        double delayPercentage = totalFlights > 0 ? (delayedFlights * 100.0 / totalFlights) : 0.0;

        return StatsResponse.builder()
                .fecha(today)
                .totalVuelos(totalFlights.intValue())
                .porcentajeRetrasos(Math.round(delayPercentage * 100.0) / 100.0)
                .promedioProbabilidad(avgProbability != null ? Math.round(avgProbability * 100.0) / 100.0 : 0.0)
                .prediccionesPorHora(predictionsByHour)
                .build();
    }

    private void validateAirports(String origin, String destination) {
        if (!airportDatabase.exists(origin)) {
            throw new IllegalArgumentException("Aeropuerto de origen no encontrado: " + origin);
        }
        if (!airportDatabase.exists(destination)) {
            throw new IllegalArgumentException("Aeropuerto de destino no encontrado: " + destination);
        }
        if (origin.equalsIgnoreCase(destination)) {
            throw new IllegalArgumentException("El origen y destino no pueden ser el mismo aeropuerto");
        }
    }

    private void savePrediction(FlightRequest request, MLService.MLPredictionResponse mlResponse,
            double distance, String weather) {
        try {
            FlightPrediction entity = FlightPrediction.builder()
                    .inputData(objectMapper.writeValueAsString(request))
                    .prediction(mlResponse.getPrediction())
                    .probability(mlResponse.getProbability())
                    .airline(request.getAerolinea())
                    .origin(request.getOrigen())
                    .destination(request.getDestino())
                    .distance(distance)
                    .weather(weather)
                    .build();

            repository.save(entity);
            log.info("Predicción guardada: {}", entity.getId());

        } catch (Exception e) {
            log.error("Error guardando predicción: {}", e.getMessage());
        }
    }

    private String getHourRange(int hour) {
        if (hour >= 0 && hour < 6)
            return "00-06";
        if (hour >= 6 && hour < 12)
            return "06-12";
        if (hour >= 12 && hour < 18)
            return "12-18";
        return "18-24";
    }
}
