package com.hackathon.flightontime.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for flight prediction requests.
 * Validates input according to IATA standards and business rules.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlightRequest {

    @NotBlank(message = "La aerolínea es obligatoria")
    @Size(min = 2, max = 50, message = "El nombre de la aerolínea debe tener entre 2 y 50 caracteres")
    private String aerolinea;

    @NotBlank(message = "El código de aeropuerto de origen es obligatorio")
    @Size(min = 3, max = 3, message = "El código IATA debe tener exactamente 3 caracteres")
    @Pattern(regexp = "^[A-Z]{3}$", message = "El código IATA debe contener exactamente 3 letras mayúsculas")
    private String origen;

    @NotBlank(message = "El código de aeropuerto de destino es obligatorio")
    @Size(min = 3, max = 3, message = "El código IATA debe tener exactamente 3 caracteres")
    @Pattern(regexp = "^[A-Z]{3}$", message = "El código IATA debe contener exactamente 3 letras mayúsculas")
    private String destino;

    @NotNull(message = "La fecha y hora del vuelo es obligatoria")
    private LocalDateTime fecha;

    @PositiveOrZero(message = "La distancia debe ser un valor positivo o cero")
    private Double distancia = 0.0;
}
