package com.hackathon.flightontime.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@Slf4j
public class MLService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    @Value("${ml.service.url}")
    private String mlServiceUrl;

    public MLService(WebClient.Builder webClientBuilder, ObjectMapper objectMapper) {
        this.webClient = webClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    /**
     * Llama al servicio de ML para obtener una predicción
     * 
     * @param airline     Aerolínea
     * @param origin      Aeropuerto de origen
     * @param destination Aeropuerto de destino
     * @param dateTime    Fecha y hora del vuelo
     * @param distance    Distancia en km
     * @param weather     Condición climática
     * @return Respuesta del modelo ML con predicción y probabilidad
     */
    public MLPredictionResponse predict(String airline, String origin, String destination,
            LocalDateTime dateTime, double distance, String weather) {
        try {
            ObjectNode request = objectMapper.createObjectNode();
            request.put("airline", airline);
            request.put("origin", origin);
            request.put("destination", destination);
            request.put("hour", dateTime.getHour());
            request.put("day_of_week", dateTime.getDayOfWeek().getValue() - 1); // 0=Monday
            request.put("month", dateTime.getMonthValue());
            request.put("distance", distance);
            request.put("weather", weather);

            log.info("Enviando solicitud al servicio ML: {}", request);

            JsonNode response = webClient.post()
                    .uri(mlServiceUrl + "/predict")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            if (response != null) {
                MLPredictionResponse mlResponse = new MLPredictionResponse();
                mlResponse.setPrediction(response.get("prediction").asText());
                mlResponse.setProbability(response.get("probability").asDouble());

                // Parsear importancia de variables
                if (response.has("feature_importance")) {
                    JsonNode importance = response.get("feature_importance");
                    mlResponse.setFeatureImportance(Map.of(
                            "distancia", importance.has("distancia") ? importance.get("distancia").asDouble() : 0.0,
                            "hora_del_dia",
                            importance.has("hora_del_dia") ? importance.get("hora_del_dia").asDouble() : 0.0,
                            "clima", importance.has("clima") ? importance.get("clima").asDouble() : 0.0,
                            "aerolinea", importance.has("aerolinea") ? importance.get("aerolinea").asDouble() : 0.0,
                            "dia_semana",
                            importance.has("dia_semana") ? importance.get("dia_semana").asDouble() : 0.0));
                }

                return mlResponse;
            }

            throw new RuntimeException("Respuesta vacía del servicio ML");

        } catch (Exception e) {
            log.error("Error al comunicarse con el servicio ML: {}", e.getMessage());
            throw new RuntimeException("Error en el servicio de predicción: " + e.getMessage());
        }
    }

    public static class MLPredictionResponse {
        private String prediction;
        private Double probability;
        private Map<String, Double> featureImportance;

        public String getPrediction() {
            return prediction;
        }

        public void setPrediction(String prediction) {
            this.prediction = prediction;
        }

        public Double getProbability() {
            return probability;
        }

        public void setProbability(Double probability) {
            this.probability = probability;
        }

        public Map<String, Double> getFeatureImportance() {
            return featureImportance;
        }

        public void setFeatureImportance(Map<String, Double> featureImportance) {
            this.featureImportance = featureImportance;
        }
    }
}
