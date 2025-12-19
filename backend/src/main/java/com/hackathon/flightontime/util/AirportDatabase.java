package com.hackathon.flightontime.util;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class AirportDatabase {

    private final Map<String, Airport> airports = new HashMap<>();

    public AirportDatabase() {
        initializeAirports();
    }

    private void initializeAirports() {
        airports.put("GRU", new Airport("GRU", "São Paulo", "Brasil", -23.4356, -46.4731));
        airports.put("GIG", new Airport("GIG", "Rio de Janeiro", "Brasil", -22.8099, -43.2505));
        airports.put("EZE", new Airport("EZE", "Buenos Aires", "Argentina", -34.8222, -58.5358));
        airports.put("JFK", new Airport("JFK", "Nueva York", "EE.UU.", 40.6413, -73.7781));
        airports.put("MIA", new Airport("MIA", "Miami", "EE.UU.", 25.7959, -80.2870));
        airports.put("BOG", new Airport("BOG", "Bogotá", "Colombia", 4.7016, -74.1469));
        airports.put("LIM", new Airport("LIM", "Lima", "Perú", -12.0219, -77.1143));
        airports.put("SCL", new Airport("SCL", "Santiago", "Chile", -33.3930, -70.7858));
        airports.put("MEX", new Airport("MEX", "Ciudad de México", "México", 19.4363, -99.0721));
        airports.put("MAD", new Airport("MAD", "Madrid", "España", 40.4983, -3.5676));
        airports.put("LAX", new Airport("LAX", "Los Ángeles", "EE.UU.", 33.9416, -118.4085));
        airports.put("ORD", new Airport("ORD", "Chicago", "EE.UU.", 41.9742, -87.9073));
        airports.put("LHR", new Airport("LHR", "Londres", "Reino Unido", 51.4700, -0.4543));
        airports.put("CDG", new Airport("CDG", "París", "Francia", 49.0097, 2.5479));
        airports.put("FRA", new Airport("FRA", "Frankfurt", "Alemania", 50.0379, 8.5622));
    }

    public Airport getAirport(String code) {
        return airports.get(code.toUpperCase());
    }

    public boolean exists(String code) {
        return airports.containsKey(code.toUpperCase());
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Airport {
        private String code;
        private String city;
        private String country;
        private double latitude;
        private double longitude;
    }
}
