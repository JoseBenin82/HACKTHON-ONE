# 📋 Contrato de Integración FlightOnTime

## Versión: 1.0.0
## Fecha: 2025-12-19

---

## 🎯 Objetivo

Definir el contrato de integración entre el **Backend (Java Spring Boot)** y el **Servicio de ML (Python FastAPI)** para el sistema de predicción de retrasos de vuelos FlightOnTime.

---

## 🔗 Endpoints

### 1. Backend → Cliente (API Pública)

#### 1.1 POST /predict

**Descripción**: Predice si un vuelo llegará a tiempo o con retraso.

**Request Body**:
```json
{
  "aerolinea": "string (requerido)",
  "origen": "string (requerido, código IATA de 3 letras)",
  "destino": "string (requerido, código IATA de 3 letras)",
  "fecha": "string (requerido, formato ISO 8601: YYYY-MM-DDTHH:mm:ss)",
  "distancia": "number (opcional, 0 para cálculo automático)"
}
```

**Validaciones**:
- `aerolinea`: 2-50 caracteres
- `origen`: Exactamente 3 letras mayúsculas (patrón: ^[A-Z]{3}$)
- `destino`: Exactamente 3 letras mayúsculas (patrón: ^[A-Z]{3}$)
- `fecha`: Formato ISO 8601 válido
- `distancia`: Número positivo o cero

**Response Success (200)**:
```json
{
  "prevision": "PUNTUAL | RETRASADO",
  "probabilidad": 0.85,
  "distanciaCalculada": 7675.5,
  "climaOrigen": "Despejado | Nublado | Lluvia | Tormenta",
  "importanciaVariables": {
    "distancia": 0.35,
    "hora_del_dia": 0.25,
    "clima": 0.20,
    "aerolinea": 0.15,
    "dia_semana": 0.05
  },
  "timestamp": "2025-12-19T14:44:57"
}
```

**Response Error (400)**:
```json
{
  "error": "Aeropuerto no encontrado",
  "codigo": "AIRPORT_NOT_FOUND",
  "detalles": "El código de aeropuerto 'XXX' no existe en la base de datos",
  "timestamp": "2025-12-19T14:44:57"
}
```

**Response Error (500)**:
```json
{
  "error": "Error interno del servidor",
  "codigo": "INTERNAL_ERROR",
  "detalles": "Descripción del error",
  "timestamp": "2025-12-19T14:44:57"
}
```

---

#### 1.2 GET /stats

**Descripción**: Obtiene estadísticas de las predicciones del día actual.

**Response Success (200)**:
```json
{
  "fecha": "2025-12-19",
  "totalVuelos": 150,
  "porcentajeRetrasos": 32.5,
  "promedioProbabilidad": 0.68,
  "prediccionesPorHora": {
    "00-06": 5,
    "06-12": 45,
    "12-18": 70,
    "18-24": 30
  }
}
```

---

#### 1.3 POST /predict/batch

**Descripción**: Procesa un archivo CSV con múltiples vuelos.

**Request**:
- Content-Type: `multipart/form-data`
- Campo: `file` (archivo CSV)

**Formato CSV**:
```csv
aerolinea,origen,destino,fecha,distancia
LATAM,GRU,JFK,2025-12-25T14:30:00,0
GOL,GIG,EZE,2025-12-25T10:00:00,0
```

**Response Success (200)**:
```json
{
  "totalProcesados": 2,
  "predicciones": [
    {
      "fila": 1,
      "prevision": "PUNTUAL",
      "probabilidad": 0.85,
      "distanciaCalculada": 7675.5
    },
    {
      "fila": 2,
      "prevision": "RETRASADO",
      "probabilidad": 0.65,
      "distanciaCalculada": 1890.2
    }
  ]
}
```

---

### 2. Backend → Servicio ML (Comunicación Interna)

#### 2.1 POST /predict

**URL**: `http://ds-service:8000/predict` (en Docker) o `http://localhost:8000/predict` (local)

**Request Body**:
```json
{
  "airline": "LATAM",
  "origin": "GRU",
  "destination": "JFK",
  "hour": 14,
  "day_of_week": 3,
  "month": 12,
  "distance": 7675.5,
  "weather": "Despejado"
}
```

**Especificación de Campos**:
- `airline`: string - Nombre de la aerolínea
- `origin`: string - Código IATA del aeropuerto de origen
- `destination`: string - Código IATA del aeropuerto de destino
- `hour`: integer (0-23) - Hora del vuelo
- `day_of_week`: integer (0-6) - Día de la semana (0=Lunes, 6=Domingo)
- `month`: integer (1-12) - Mes del año
- `distance`: float - Distancia en kilómetros
- `weather`: string - Condición climática

**Response Success (200)**:
```json
{
  "prediction": "PUNTUAL | RETRASADO",
  "probability": 0.85,
  "feature_importance": {
    "distancia": 0.35,
    "hora_del_dia": 0.25,
    "clima": 0.20,
    "aerolinea": 0.15,
    "dia_semana": 0.05
  }
}
```

**Response Error (400)**:
```json
{
  "detail": "Valor inválido: descripción del error"
}
```

**Response Error (500)**:
```json
{
  "detail": "Error en predicción: descripción del error"
}
```

---

### 3. Backend → API de Clima (Externa)

#### 3.1 GET /data/2.5/weather

**URL**: `https://api.openweathermap.org/data/2.5/weather`

**Query Parameters**:
- `lat`: float - Latitud
- `lon`: float - Longitud
- `appid`: string - API Key
- `lang`: string - Idioma (es)

**Response** (simplificado):
```json
{
  "weather": [
    {
      "main": "Clear | Clouds | Rain | Thunderstorm"
    }
  ]
}
```

**Mapeo de Condiciones**:
- `Clear` → `Despejado`
- `Clouds` → `Nublado`
- `Rain` / `Drizzle` → `Lluvia`
- `Thunderstorm` → `Tormenta`
- `Snow` → `Nieve`
- `Mist` / `Fog` → `Niebla`

**Fail-Safe**:
- Timeout: 5 segundos
- Si falla: Retorna clima aleatorio
- Si API key inválida: Modo demo

---

## 📊 Modelo de Datos

### Base de Datos (Backend)

**Tabla**: `flight_predictions`

| Campo | Tipo | Descripción |
|-------|------|-------------|
| id | BIGINT | ID autoincremental (PK) |
| timestamp | TIMESTAMP | Fecha/hora de la consulta |
| input_data | TEXT | JSON con datos de entrada |
| prediction | VARCHAR(20) | PUNTUAL o RETRASADO |
| probability | DOUBLE | Probabilidad (0-1) |
| airline | VARCHAR(50) | Aerolínea |
| origin | VARCHAR(10) | Código IATA origen |
| destination | VARCHAR(10) | Código IATA destino |
| distance | DOUBLE | Distancia calculada (km) |
| weather | VARCHAR(50) | Clima en origen |

---

## 🔐 Seguridad y Validación

### Validaciones del Backend

1. **Aerolínea**: 
   - No vacía
   - 2-50 caracteres

2. **Origen/Destino**: 
   - No vacíos
   - Exactamente 3 letras mayúsculas
   - Patrón regex: `^[A-Z]{3}$`
   - Deben existir en la base de datos de aeropuertos
   - No pueden ser iguales

3. **Fecha**: 
   - No nula
   - Formato ISO 8601 válido

4. **Distancia**: 
   - Si es 0 o null, se calcula automáticamente
   - Si se proporciona, debe ser ≥ 0

### Validaciones del Servicio ML

1. **hour**: Entero entre 0 y 23
2. **day_of_week**: Entero entre 0 y 6
3. **month**: Entero entre 1 y 12
4. **distance**: Número mayor que 0
5. **weather**: String válido

---

## 🧮 Lógica de Negocio

### Cálculo de Distancia (Haversine)

```
a = sin²(Δlat/2) + cos(lat1) × cos(lat2) × sin²(Δlon/2)
c = 2 × atan2(√a, √(1-a))
distancia = R × c

donde R = 6371 km (radio de la Tierra)
```

**Implementación**: `DistanceCalculator.java`

### Extracción de Features de Fecha

```java
hour = fecha.getHour()                    // 0-23
day_of_week = fecha.getDayOfWeek() - 1    // 0=Lunes, 6=Domingo
month = fecha.getMonthValue()             // 1-12
```

### Obtención de Clima

1. Obtener coordenadas del aeropuerto de origen
2. Llamar a API de clima con lat/lon
3. Mapear condición a categoría
4. Si falla, usar clima aleatorio (modo demo)

---

## 📈 Features del Modelo ML

| Feature | Tipo | Descripción | Encoding |
|---------|------|-------------|----------|
| airline | Categórica | Aerolínea | Label Encoding |
| origin | Categórica | Aeropuerto origen | Label Encoding |
| destination | Categórica | Aeropuerto destino | Label Encoding |
| hour | Numérica | Hora del día (0-23) | - |
| day_of_week | Numérica | Día de la semana (0-6) | - |
| month | Numérica | Mes (1-12) | - |
| distance | Numérica | Distancia en km | Standard Scaling |
| weather | Categórica | Condición climática | Label Encoding |

**Target**: `delayed` (0 = Puntual, 1 = Retrasado)

---

## 🔄 Flujo de Datos

```
1. Cliente → Backend: POST /predict con datos del vuelo
2. Backend: Validar aeropuertos (códigos IATA)
3. Backend: Calcular distancia (si es 0)
4. Backend → Weather API: Obtener clima (con fail-safe)
5. Backend: Extraer features de fecha
6. Backend → ML Service: POST /predict con features
7. ML Service: Encodear variables categóricas
8. ML Service: Escalar features
9. ML Service: Predecir con modelo
10. ML Service: Calcular importancia contextual
11. ML Service → Backend: Respuesta con predicción
12. Backend: Guardar en base de datos
13. Backend → Cliente: Respuesta final
```

---

## 🧪 Casos de Prueba

### Caso 1: Vuelo Puntual
```json
{
  "aerolinea": "LATAM",
  "origen": "GRU",
  "destino": "GIG",
  "fecha": "2025-12-25T10:00:00",
  "distancia": 0
}
```
**Esperado**: `prevision: "PUNTUAL"`, `probabilidad > 0.7`

### Caso 2: Vuelo Retrasado
```json
{
  "aerolinea": "GOL",
  "origen": "GRU",
  "destino": "JFK",
  "fecha": "2025-12-25T18:30:00",
  "distancia": 0
}
```
**Esperado**: `prevision: "RETRASADO"`, `probabilidad > 0.6`

### Caso 3: Error - Aeropuerto Inválido
```json
{
  "aerolinea": "LATAM",
  "origen": "XXX",
  "destino": "YYY",
  "fecha": "2025-12-25T14:00:00",
  "distancia": 0
}
```
**Esperado**: HTTP 400, `codigo: "AIRPORT_NOT_FOUND"`

---

## 🌍 Aeropuertos Soportados

| Código | Ciudad | País | Latitud | Longitud |
|--------|--------|------|---------|----------|
| GRU | São Paulo | Brasil | -23.4356 | -46.4731 |
| GIG | Rio de Janeiro | Brasil | -22.8099 | -43.2505 |
| EZE | Buenos Aires | Argentina | -34.8222 | -58.5358 |
| JFK | Nueva York | EE.UU. | 40.6413 | -73.7781 |
| MIA | Miami | EE.UU. | 25.7959 | -80.2870 |
| BOG | Bogotá | Colombia | 4.7016 | -74.1469 |
| LIM | Lima | Perú | -12.0219 | -77.1143 |
| SCL | Santiago | Chile | -33.3930 | -70.7858 |
| MEX | Ciudad de México | México | 19.4363 | -99.0721 |
| MAD | Madrid | España | 40.4983 | -3.5676 |
| LAX | Los Ángeles | EE.UU. | 33.9416 | -118.4085 |
| ORD | Chicago | EE.UU. | 41.9742 | -87.9073 |
| LHR | Londres | Reino Unido | 51.4700 | -0.4543 |
| CDG | París | Francia | 49.0097 | 2.5479 |
| FRA | Frankfurt | Alemania | 50.0379 | 8.5622 |

---

## 📝 Notas de Implementación

### Backend (Java)
- Spring Boot 3.2+
- Java 17+
- WebClient para comunicación HTTP
- JPA para persistencia
- Validación con Jakarta Validation
- Patrón fail-safe para API de clima

### Servicio ML (Python)
- FastAPI para API REST
- Scikit-learn para modelo
- Joblib para serialización
- Pydantic para validación

### Comunicación
- Protocolo: HTTP/REST
- Formato: JSON
- Encoding: UTF-8
- Timeout: 30 segundos (general), 5 segundos (clima)

---

## 🔄 Versionado

**Versión Actual**: 1.0.0

**Cambios Futuros**:
- Agregar más aeropuertos
- Soporte para múltiples modelos
- Caché de predicciones
- Autenticación/Autorización

---

**Documento elaborado por**: Equipo FlightOnTime  
**Fecha**: 2025-12-19  
**Próxima Revisión**: 2026-01-19
