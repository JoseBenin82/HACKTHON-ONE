package com.hackathon.flightontime.service;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;

/**
 * Service for retrieving weather information from external API.
 * Implements fail-safe pattern with default values when API is unavailable.
 */
@Service
@Slf4j
public class WeatherService {

    private static final String DEFAULT_WEATHER = "Despejado";
    private static final Duration API_TIMEOUT = Duration.ofSeconds(5);

    private final WebClient webClient;

    @Value("${weather.api.key}")
    private String apiKey;

    @Value("${weather.api.url}")
    private String apiUrl;

    public WeatherService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .baseUrl("https://api.openweathermap.org")
                .build();
    }

    /**
     * Retrieves current weather for given coordinates.
     * Returns default value if API is unavailable or key is invalid.
     * 
     * @param lat Latitude
     * @param lon Longitude
     * @return Weather description (Despejado, Nublado, Lluvia, Tormenta)
     */
    public String getWeather(double lat, double lon) {
        if (isApiKeyInvalid()) {
            log.debug("Using demo mode - returning random weather");
            return getRandomWeather();
        }

        try {
            JsonNode response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/data/2.5/weather")
                            .queryParam("lat", lat)
                            .queryParam("lon", lon)
                            .queryParam("appid", apiKey)
                            .queryParam("lang", "es")
                            .build())
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .timeout(API_TIMEOUT)
                    .block();

            if (response != null && response.has("weather") && response.get("weather").isArray()
                    && response.get("weather").size() > 0) {
                String main = response.get("weather").get(0).get("main").asText();
                return mapWeatherCondition(main);
            }

            log.warn("Invalid weather API response structure, using default");
            return DEFAULT_WEATHER;

        } catch (WebClientResponseException e) {
            log.warn("Weather API returned error status {}: {}", e.getStatusCode(), e.getMessage());
            return getRandomWeather();
        } catch (Exception e) {
            log.warn("Error retrieving weather data: {}", e.getMessage());
            return getRandomWeather();
        }
    }

    private boolean isApiKeyInvalid() {
        return apiKey == null || apiKey.isBlank() || "demo_key".equals(apiKey);
    }

    private String mapWeatherCondition(String condition) {
        return switch (condition.toLowerCase()) {
            case "clear" -> "Despejado";
            case "clouds" -> "Nublado";
            case "rain", "drizzle" -> "Lluvia";
            case "thunderstorm" -> "Tormenta";
            case "snow" -> "Nieve";
            case "mist", "fog" -> "Niebla";
            default -> DEFAULT_WEATHER;
        };
    }

    private String getRandomWeather() {
        String[] conditions = { "Despejado", "Despejado", "Despejado", "Nublado", "Nublado", "Lluvia", "Tormenta" };
        int index = (int) (Math.random() * conditions.length);
        return conditions[index];
    }
}
