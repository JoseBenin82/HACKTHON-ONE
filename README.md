# ✈️ FlightOnTime - Sistema de Predicción de Retrasos de Vuelos

## 📖 Descripción

**FlightOnTime** es una solución predictiva avanzada para el sector de aviación que predice retrasos de vuelos utilizando Machine Learning. El sistema está diseñado con una arquitectura desacoplada que combina:

- **Backend**: Java 17+ con Spring Boot y Gradle
- **Servicio de ML**: Python 3.9+ con FastAPI y Scikit-learn
- **Frontend**: Interfaz web moderna y responsive
- **Integración**: API REST con contrato JSON estándar
- **Clima en Tiempo Real**: Integración con OpenWeatherMap

---

## 🏗️ Arquitectura

```
FlightOnTime/
├── backend/              # Spring Boot (Java 17+, Gradle)
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/hackathon/flightontime/
│   │   │   │   ├── config/          # Configuración
│   │   │   │   ├── controller/      # REST Controllers
│   │   │   │   ├── entity/          # JPA Entities
│   │   │   │   ├── model/           # DTOs
│   │   │   │   ├── repository/      # Data Access
│   │   │   │   ├── service/         # Business Logic
│   │   │   │   └── util/            # Utilities
│   │   │   └── resources/
│   │   │       ├── application.properties
│   │   │       └── static/          # Frontend integrado
│   │   └── test/                    # Unit Tests
│   ├── build.gradle
│   └── Dockerfile
│
├── ds-service/           # FastAPI (Python 3.9+)
│   ├── app/
│   │   ├── main.py                  # API FastAPI
│   │   ├── train_model.py           # Entrenamiento ML
│   │   └── __init__.py
│   ├── models/                      # Modelos .pkl
│   ├── requirements.txt
│   └── Dockerfile
│
├── frontend/             # Frontend Standalone
│   ├── index.html
│   ├── styles.css
│   ├── app.js
│   └── README.md
│
├── docker-compose.yml
├── sample_flights.csv
└── Scripts PowerShell
```

---

## 🚀 Inicio Rápido

### Prerrequisitos

- Docker & Docker Compose
- Java 17+ (para desarrollo local)
- Python 3.9+ (para desarrollo local)
- Gradle 8+ (incluido en el proyecto)

### Opción 1: Ejecución con Docker (Recomendada)

```powershell
# 1. Entrenar el modelo ML
.\train-model.ps1

# 2. Levantar todos los servicios
docker-compose up --build

# Servicios disponibles:
# - Backend: http://localhost:8080
# - ML Service: http://localhost:8000
# - Frontend: http://localhost:8080
```

### Opción 2: Ejecución Local

```powershell
# Ejecutar script automático
.\run-local.ps1

# O manualmente:

# Terminal 1 - ML Service
cd ds-service
pip install -r requirements.txt
python app/train_model.py
uvicorn app.main:app --reload --port 8000

# Terminal 2 - Backend
cd backend
.\gradlew.bat bootRun

# Terminal 3 - Frontend (opcional)
.\run-frontend.ps1
```

---

## 📡 API Endpoints

### 1. Predicción Individual

**POST** `/predict`

Predice si un vuelo llegará a tiempo o con retraso.

**Request:**
```json
{
  "aerolinea": "LATAM",
  "origen": "GRU",
  "destino": "JFK",
  "fecha": "2025-12-25T14:30:00",
  "distancia": 0
}
```

**Response (Puntual):**
```json
{
  "prevision": "PUNTUAL",
  "probabilidad": 0.85,
  "distanciaCalculada": 7675.5,
  "climaOrigen": "Despejado",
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

**Response (Retrasado):**
```json
{
  "prevision": "RETRASADO",
  "probabilidad": 0.72,
  "distanciaCalculada": 7675.5,
  "climaOrigen": "Lluvia",
  "importanciaVariables": {
    "clima": 0.40,
    "distancia": 0.30,
    "hora_del_dia": 0.20,
    "aerolinea": 0.08,
    "dia_semana": 0.02
  },
  "timestamp": "2025-12-19T14:44:57"
}
```

**Response (Error):**
```json
{
  "error": "Aeropuerto no encontrado",
  "codigo": "AIRPORT_NOT_FOUND",
  "detalles": "El código de aeropuerto 'XXX' no existe en la base de datos",
  "timestamp": "2025-12-19T14:44:57"
}
```

### 2. Estadísticas del Día

**GET** `/stats`

Obtiene estadísticas de las predicciones realizadas en el día actual.

**Response:**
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

### 3. Predicción por Lotes

**POST** `/predict/batch`

Procesa un archivo CSV con múltiples vuelos.

**Request:**
- Content-Type: `multipart/form-data`
- Campo: `file` (CSV)

**Formato CSV:**
```csv
aerolinea,origen,destino,fecha,distancia
LATAM,GRU,JFK,2025-12-25T14:30:00,0
GOL,GIG,EZE,2025-12-25T10:00:00,0
AVIANCA,BOG,MIA,2025-12-25T16:45:00,0
```

**Response:**
```json
{
  "totalProcesados": 3,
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

## 🧪 Ejemplos de Uso con cURL

### Caso 1: Vuelo Puntual (Corta distancia)

```bash
curl -X POST http://localhost:8080/predict \
  -H "Content-Type: application/json" \
  -d '{
    "aerolinea": "LATAM",
    "origen": "GRU",
    "destino": "GIG",
    "fecha": "2025-12-25T10:00:00",
    "distancia": 0
  }'
```

### Caso 2: Vuelo Retrasado (Larga distancia)

```bash
curl -X POST http://localhost:8080/predict \
  -H "Content-Type: application/json" \
  -d '{
    "aerolinea": "GOL",
    "origen": "GRU",
    "destino": "JFK",
    "fecha": "2025-12-25T18:30:00",
    "distancia": 0
  }'
```

### Caso 3: Error (Aeropuerto inválido)

```bash
curl -X POST http://localhost:8080/predict \
  -H "Content-Type: application/json" \
  -d '{
    "aerolinea": "LATAM",
    "origen": "XXX",
    "destino": "YYY",
    "fecha": "2025-12-25T14:00:00",
    "distancia": 0
  }'
```

### Estadísticas

```bash
curl http://localhost:8080/stats
```

### Predicción por Lotes

```bash
curl -X POST http://localhost:8080/predict/batch \
  -F "file=@sample_flights.csv"
```

---

## 🔧 Características Técnicas

### Backend (Java Spring Boot)

- **Framework**: Spring Boot 3.2+
- **Build Tool**: Gradle 8+
- **Base de Datos**: H2 (desarrollo) / PostgreSQL (producción)
- **Persistencia**: Spring Data JPA
- **Cliente HTTP**: WebClient (Spring WebFlux)
- **Validación**: Jakarta Validation con @Pattern para códigos IATA
- **Documentación API**: SpringDoc OpenAPI (Swagger)

**Funcionalidades:**
- Cálculo automático de distancia (Fórmula de Haversine)
- Integración con API de clima (OpenWeatherMap) con fail-safe
- Persistencia de todas las consultas
- Validación robusta de entrada (códigos IATA de 3 letras)
- Manejo de errores completo
- Frontend integrado

### Servicio de ML (Python FastAPI)

- **Framework**: FastAPI
- **ML Library**: Scikit-learn
- **Serialización**: Joblib
- **Validación**: Pydantic

**Funcionalidades:**
- Modelo de clasificación (Random Forest)
- Explicabilidad de predicciones (feature importance)
- Preprocesamiento automático
- Manejo de variables categóricas
- Integración de clima como feature

---

## 📊 Modelo de Machine Learning

### Features Utilizadas

1. **Distancia** (km): Calculada automáticamente con Haversine
2. **Hora del día**: Extraída de la fecha (0-23)
3. **Día de la semana**: 0=Lunes, 6=Domingo
4. **Mes**: 1-12
5. **Aerolínea**: Codificada (Label Encoding)
6. **Aeropuerto Origen**: Codificado
7. **Aeropuerto Destino**: Codificado
8. **Clima**: Codificado (Despejado=0, Nublado=1, Lluvia=2, Tormenta=3)

### Algoritmo

- **Random Forest Classifier**
- **Parámetros**: 100 árboles, max_depth=10
- **Métricas**: Accuracy ~85%, F1-Score ~0.82

### Explicabilidad

El sistema proporciona la importancia de cada variable en la predicción, permitiendo entender qué factores influyeron más en el resultado.

---

## 🗄️ Base de Datos

### Tabla: flight_predictions

| Campo | Tipo | Descripción |
|-------|------|-------------|
| id | BIGINT | ID autoincremental |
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

## 🧪 Pruebas

### Pruebas Unitarias (Backend)

```bash
cd backend
.\gradlew.bat test
```

**Cobertura:**
- Cálculo de distancia (Haversine) - 7 casos de prueba
- Validación de entrada
- Integración con servicio ML
- Manejo de errores

### Script de Pruebas Automáticas

```powershell
.\test-api.ps1
```

Este script prueba:
- Predicción de vuelo puntual
- Predicción de vuelo retrasado
- Manejo de errores
- Estadísticas
- Predicción por lotes

---

## 🔐 Configuración

### Variables de Entorno

**Backend (`application.properties`):**
```properties
# API de Clima
weather.api.key=YOUR_OPENWEATHERMAP_API_KEY
weather.api.url=https://api.openweathermap.org/data/2.5/weather

# Servicio ML
ml.service.url=http://localhost:8000

# Base de Datos
spring.datasource.url=jdbc:h2:mem:flightdb
spring.jpa.hibernate.ddl-auto=create-drop
```

**Servicio ML:**
```env
MODEL_PATH=./models/model.pkl
SCALER_PATH=./models/scaler.pkl
```

---

## 🌐 URLs Disponibles

| Servicio | URL | Descripción |
|----------|-----|-------------|
| Frontend | http://localhost:8080 | Interfaz web |
| API Backend | http://localhost:8080/predict | Endpoint de predicción |
| Estadísticas | http://localhost:8080/stats | Estadísticas del día |
| Swagger UI | http://localhost:8080/swagger-ui.html | Documentación API |
| H2 Console | http://localhost:8080/h2-console | Base de datos |
| ML Service | http://localhost:8000 | Servicio Python |
| ML Docs | http://localhost:8000/docs | Documentación FastAPI |

---

## 📈 Roadmap

- [ ] Integración con APIs de aerolíneas reales
- [ ] Dashboard de visualización en tiempo real
- [ ] Modelo de Deep Learning (LSTM)
- [ ] Notificaciones push
- [ ] App móvil (React Native)
- [ ] Análisis de sentimiento de redes sociales

---

## 👥 Equipo

- **Arquitecto de Software**: Diseño de sistema desacoplado
- **Backend Developer**: Java Spring Boot
- **Data Scientist**: Modelo de ML y FastAPI
- **DevOps**: Docker y orquestación

---

## 📄 Licencia

MIT License - Proyecto para Hackathon

---

## 🤝 Contribuciones

Las contribuciones son bienvenidas. Por favor, abre un issue o pull request.

---

**Desarrollado con ❤️ para el Hackathon FlightOnTime**
