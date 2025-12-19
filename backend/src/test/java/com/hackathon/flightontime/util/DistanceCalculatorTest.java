package com.hackathon.flightontime.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DistanceCalculatorTest {

    private final DistanceCalculator calculator = new DistanceCalculator();

    @Test
    void testCalculateDistance_GRUtoGIG() {
        // São Paulo (GRU) a Rio de Janeiro (GIG)
        double distance = calculator.calculateDistance(-23.4356, -46.4731, -22.8099, -43.2505);

        // La distancia real es aproximadamente 357 km
        assertTrue(distance > 350 && distance < 370,
                "La distancia GRU-GIG debería estar entre 350 y 370 km, pero fue: " + distance);
    }

    @Test
    void testCalculateDistance_GRUtoJFK() {
        // São Paulo (GRU) a Nueva York (JFK)
        double distance = calculator.calculateDistance(-23.4356, -46.4731, 40.6413, -73.7781);

        // La distancia real es aproximadamente 7675 km
        assertTrue(distance > 7600 && distance < 7750,
                "La distancia GRU-JFK debería estar entre 7600 y 7750 km, pero fue: " + distance);
    }

    @Test
    void testCalculateDistance_SameLocation() {
        // Misma ubicación debería dar distancia 0
        double distance = calculator.calculateDistance(40.0, -74.0, 40.0, -74.0);

        assertEquals(0.0, distance, 0.001,
                "La distancia entre el mismo punto debería ser 0");
    }

    @Test
    void testCalculateDistance_EZEtoSCL() {
        // Buenos Aires (EZE) a Santiago (SCL)
        double distance = calculator.calculateDistance(-34.8222, -58.5358, -33.3930, -70.7858);

        // La distancia real es aproximadamente 1140 km
        assertTrue(distance > 1100 && distance < 1200,
                "La distancia EZE-SCL debería estar entre 1100 y 1200 km, pero fue: " + distance);
    }

    @Test
    void testCalculateDistance_BOGtoMIA() {
        // Bogotá (BOG) a Miami (MIA)
        double distance = calculator.calculateDistance(4.7016, -74.1469, 25.7959, -80.2870);

        // La distancia real es aproximadamente 2235 km
        assertTrue(distance > 2200 && distance < 2300,
                "La distancia BOG-MIA debería estar entre 2200 y 2300 km, pero fue: " + distance);
    }

    @Test
    void testCalculateDistance_Symmetry() {
        // La distancia A->B debe ser igual a B->A
        double distanceAB = calculator.calculateDistance(-23.4356, -46.4731, 40.6413, -73.7781);
        double distanceBA = calculator.calculateDistance(40.6413, -73.7781, -23.4356, -46.4731);

        assertEquals(distanceAB, distanceBA, 0.001,
                "La distancia debe ser simétrica (A->B = B->A)");
    }

    @Test
    void testCalculateDistance_Equator() {
        // Prueba en el ecuador
        double distance = calculator.calculateDistance(0.0, 0.0, 0.0, 10.0);

        // 10 grados en el ecuador son aproximadamente 1111 km
        assertTrue(distance > 1100 && distance < 1120,
                "La distancia en el ecuador debería ser aproximadamente 1111 km, pero fue: " + distance);
    }
}
