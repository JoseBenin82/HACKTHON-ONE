# 📁 Estructura del Proyecto FlightOnTime

## Árbol de Directorios Completo

```
FlightOnTime/
│
├── 📄 README.md                          # Documentación principal
├── 📄 CONTRATO_INTEGRACION.md            # Especificación técnica de APIs
├── 📄 ESTRUCTURA.md                      # Este archivo
├── 📄 .gitignore                         # Archivos ignorados por Git
├── 📄 docker-compose.yml                 # Orquestación de servicios Docker
├── 📄 sample_flights.csv                 # Datos de prueba para batch
│
├── 🔧 Scripts PowerShell
│   ├── train-model.ps1                   # Entrenar modelo ML
│   ├── run-local.ps1                     # Ejecutar proyecto localmente
│   ├── run-frontend.ps1                  # Ejecutar frontend standalone
│   └── test-api.ps1                      # Probar endpoints de API
│
├── 📁 backend/                           # Backend Java Spring Boot
│   ├── 📁 src/
│   │   ├── 📁 main/
│   │   │   ├── 📁 java/com/hackathon/flightontime/
│   │   │   │   ├── FlightOnTimeApplication.java    # Clase principal
│   │   │   │   │
│   │   │   │   ├── 📁 config/
│   │   │   │   │   └── WebClientConfig.java        # Configuración WebClient
│   │   │   │   │
│   │   │   │   ├── 📁 controller/
│   │   │   │   │   └── FlightPredictionController.java  # REST Controller
│   │   │   │   │
│   │   │   │   ├── 📁 entity/
│   │   │   │   │   └── FlightPrediction.java       # Entidad JPA
│   │   │   │   │
│   │   │   │   ├── 📁 model/
│   │   │   │   │   ├── FlightRequest.java          # DTO Request
│   │   │   │   │   ├── FlightResponse.java         # DTO Response
│   │   │   │   │   ├── ErrorResponse.java          # DTO Error
│   │   │   │   │   ├── StatsResponse.java          # DTO Stats
│   │   │   │   │   └── BatchPredictionResponse.java # DTO Batch
│   │   │   │   │
│   │   │   │   ├── 📁 repository/
│   │   │   │   │   └── FlightPredictionRepository.java  # Repositorio JPA
│   │   │   │   │
│   │   │   │   ├── 📁 service/
│   │   │   │   │   ├── FlightPredictionService.java # Servicio principal
│   │   │   │   │   ├── MLService.java               # Cliente ML
│   │   │   │   │   └── WeatherService.java          # Cliente Weather API
│   │   │   │   │
│   │   │   │   └── 📁 util/
│   │   │   │       ├── AirportDatabase.java         # BD de aeropuertos
│   │   │   │       └── DistanceCalculator.java      # Cálculo Haversine
│   │   │   │
│   │   │   └── 📁 resources/
│   │   │       ├── application.properties           # Configuración
│   │   │       └── 📁 static/
│   │   │           └── index.html                   # Frontend integrado
│   │   │
│   │   └── 📁 test/
│   │       └── 📁 java/com/hackathon/flightontime/
│   │           └── 📁 util/
│   │               └── DistanceCalculatorTest.java  # Tests unitarios
│   │
│   ├── build.gradle                      # Configuración Gradle
│   ├── settings.gradle                   # Settings Gradle
│   ├── gradlew.bat                       # Gradle Wrapper (Windows)
│   ├── 📁 gradle/wrapper/                # Gradle Wrapper files
│   └── Dockerfile                        # Docker backend
│
├── 📁 ds-service/                        # Servicio ML Python
│   ├── 📁 app/
│   │   ├── __init__.py                   # Inicialización paquete
│   │   ├── main.py                       # API FastAPI
│   │   └── train_model.py                # Script entrenamiento
│   │
│   ├── 📁 models/                        # Modelos entrenados
│   │   ├── model.pkl                     # Modelo Random Forest
│   │   ├── scaler.pkl                    # StandardScaler
│   │   ├── le_airline.pkl                # LabelEncoder aerolíneas
│   │   ├── le_origin.pkl                 # LabelEncoder origen
│   │   ├── le_destination.pkl            # LabelEncoder destino
│   │   ├── le_weather.pkl                # LabelEncoder clima
│   │   ├── feature_importance.csv        # Importancia features
│   │   └── README.md                     # Documentación modelos
│   │
│   ├── requirements.txt                  # Dependencias Python
│   └── Dockerfile                        # Docker ML service
│
└── 📁 frontend/                          # Frontend Standalone
    ├── index.html                        # HTML
    ├── styles.css                        # CSS
    ├── app.js                            # JavaScript
    └── README.md                         # Documentación frontend
```

---

## 📊 Estadísticas del Proyecto

### Código Fuente

| Componente | Archivos | Líneas de Código | Lenguaje |
|------------|----------|------------------|----------|
| **Backend** | 15+ | ~1,500 | Java |
| **ML Service** | 3 | ~400 | Python |
| **Frontend** | 3 | ~400 | HTML/CSS/JS |
| **Tests** | 1 | ~100 | Java |
| **Total** | **22+** | **~2,400** | - |

### Documentación

| Documento | Tamaño | Propósito |
|-----------|--------|-----------|
| README.md | ~12 KB | Documentación principal |
| CONTRATO_INTEGRACION.md | ~10 KB | Especificación técnica |
| ESTRUCTURA.md | ~6 KB | Este archivo |
| **Total** | **~28 KB** | **3 documentos** |

### Scripts

| Script | Propósito |
|--------|-----------|
| train-model.ps1 | Entrenar modelo ML |
| run-local.ps1 | Ejecutar proyecto localmente |
| run-frontend.ps1 | Ejecutar frontend standalone |
| test-api.ps1 | Probar endpoints de API |

---

## 🎯 Características Implementadas

### Backend (Java Spring Boot)

#### Capa de Controladores
- ✅ `FlightPredictionController` - REST API con 4 endpoints
  - POST /predict - Predicción individual
  - GET /stats - Estadísticas del día
  - POST /predict/batch - Predicción por lotes
  - GET /health - Health check

#### Capa de Servicios
- ✅ `FlightPredictionService` - Lógica de negocio principal
  - Orquestación de predicciones
  - Procesamiento de archivos CSV
  - Generación de estadísticas

- ✅ `MLService` - Cliente para servicio ML
  - Comunicación HTTP con FastAPI
  - Transformación de datos
  - Manejo de errores

- ✅ `WeatherService` - Cliente para API de clima
  - Integración con OpenWeatherMap
  - Patrón fail-safe
  - Timeout de 5 segundos

#### Capa de Utilidades
- ✅ `DistanceCalculator` - Cálculo de distancias
  - Fórmula de Haversine
  - Precisión matemática

- ✅ `AirportDatabase` - Base de datos de aeropuertos
  - 15 aeropuertos soportados
  - Coordenadas geográficas

#### Capa de Datos
- ✅ `FlightPredictionRepository` - Acceso a datos
  - Consultas personalizadas
  - Agregaciones para estadísticas

- ✅ `FlightPrediction` - Entidad JPA
  - Mapeo objeto-relacional
  - Auditoría automática

#### DTOs (Data Transfer Objects)
- ✅ `FlightRequest` - Request con validaciones
  - @Pattern para códigos IATA
  - @Size para longitudes
  - @PositiveOrZero para distancia

- ✅ `FlightResponse` - Response estructurada
- ✅ `ErrorResponse` - Manejo de errores
- ✅ `StatsResponse` - Estadísticas
- ✅ `BatchPredictionResponse` - Respuesta batch

### Servicio ML (Python FastAPI)

#### API
- ✅ `main.py` - API FastAPI
  - Endpoint /predict
  - Endpoint /health
  - Validación con Pydantic
  - Manejo de errores

#### Entrenamiento
- ✅ `train_model.py` - Script de entrenamiento
  - Generación de datos sintéticos (5,000 muestras)
  - Random Forest Classifier
  - Evaluación del modelo
  - Serialización con Joblib

#### Modelos
- ✅ Modelo entrenado (model.pkl)
- ✅ Scaler (scaler.pkl)
- ✅ Label Encoders (4 archivos)
- ✅ Feature importance (CSV)

### Frontend

#### Standalone
- ✅ `index.html` - Estructura HTML
  - 3 secciones (Predicción, Stats, Batch)
  - Formularios validados
  - Responsive design

- ✅ `styles.css` - Estilos CSS
  - Sistema de diseño moderno
  - Gradientes y animaciones
  - Variables CSS

- ✅ `app.js` - Lógica JavaScript
  - Integración con API
  - Manejo de errores
  - Drag & drop para CSV

#### Integrado
- ✅ `static/index.html` - Frontend en backend
  - Misma funcionalidad
  - Servido por Spring Boot

---

## 🔧 Tecnologías Utilizadas

### Backend
- **Java**: 17+
- **Spring Boot**: 3.2+
- **Gradle**: 8.5
- **Spring Data JPA**: Persistencia
- **Spring WebFlux**: WebClient
- **Jakarta Validation**: Validaciones
- **Lombok**: Reducción de boilerplate
- **H2 Database**: Base de datos en memoria
- **SpringDoc OpenAPI**: Documentación Swagger

### ML Service
- **Python**: 3.9+
- **FastAPI**: 0.109.0
- **Uvicorn**: 0.27.0
- **Pydantic**: 2.5.3
- **Scikit-learn**: 1.4.0
- **Joblib**: 1.3.2
- **NumPy**: 1.26.3
- **Pandas**: 2.1.4

### Frontend
- **HTML5**: Estructura
- **CSS3**: Estilos (variables, gradientes, animaciones)
- **JavaScript**: Lógica (vanilla, sin frameworks)
- **Google Fonts**: Tipografía (Inter)

### DevOps
- **Docker**: Containerización
- **Docker Compose**: Orquestación
- **PowerShell**: Scripts de automatización

---

## 📐 Patrones de Diseño Aplicados

### Arquitectura
- ✅ **Layered Architecture** (Capas)
  - Controller → Service → Repository
  - Separación de responsabilidades

- ✅ **Dependency Injection**
  - Constructor injection
  - @RequiredArgsConstructor (Lombok)

### Patrones de Código
- ✅ **Builder Pattern**
  - DTOs con @Builder
  - Construcción fluida de objetos

- ✅ **Repository Pattern**
  - Abstracción de acceso a datos
  - Spring Data JPA

- ✅ **DTO Pattern**
  - Transferencia de datos
  - Validación en la capa de presentación

- ✅ **Fail-Safe Pattern**
  - WeatherService con fallback
  - Timeout y manejo de excepciones

### Principios SOLID
- ✅ **Single Responsibility** - Cada clase una responsabilidad
- ✅ **Open/Closed** - Extensible sin modificar
- ✅ **Liskov Substitution** - Interfaces consistentes
- ✅ **Interface Segregation** - Interfaces específicas
- ✅ **Dependency Inversion** - Depender de abstracciones

---

## 🚀 Flujo de Ejecución

### 1. Inicio del Sistema

```
1. Entrenar Modelo ML
   ↓
2. Iniciar Servicio ML (Puerto 8000)
   ↓
3. Iniciar Backend (Puerto 8080)
   ↓
4. Sistema Listo
```

### 2. Flujo de Predicción

```
Cliente
  ↓ POST /predict
Backend (Controller)
  ↓ Validación
Backend (Service)
  ↓ Calcular distancia
  ↓ Obtener clima
  ↓ Preparar features
ML Service
  ↓ Encodear
  ↓ Escalar
  ↓ Predecir
  ↓ Calcular importancia
Backend (Service)
  ↓ Guardar en BD
  ↓ Construir respuesta
Cliente
```

---

## 📦 Dependencias

### Backend (build.gradle)

```gradle
dependencies {
    // Spring Boot
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.springframework.boot:spring-boot-starter-webflux'
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    implementation 'org.springframework.boot:spring-boot-starter-validation'
    
    // Database
    runtimeOnly 'com.h2database:h2'
    runtimeOnly 'org.postgresql:postgresql'
    
    // Lombok
    compileOnly 'org.projectlombok:lombok'
    annotationProcessor 'org.projectlombok:lombok'
    
    // OpenAPI
    implementation 'org.springdoc:springdoc-openapi-starter-webmvc-ui:2.3.0'
    
    // Testing
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
}
```

### ML Service (requirements.txt)

```
fastapi==0.109.0
uvicorn==0.27.0
pydantic==2.5.3
scikit-learn==1.4.0
joblib==1.3.2
numpy==1.26.3
pandas==2.1.4
```

---

## 🧪 Testing

### Tests Unitarios
- ✅ `DistanceCalculatorTest.java`
  - 7 casos de prueba
  - Cobertura: 100% del DistanceCalculator

### Tests de Integración
- ✅ `test-api.ps1`
  - Prueba todos los endpoints
  - Casos de éxito y error

---

## 🎯 Próximos Pasos

### Mejoras Sugeridas
1. Agregar más tests unitarios (servicios)
2. Implementar tests de integración
3. Agregar caché (Redis)
4. Implementar autenticación (Spring Security)
5. Agregar más aeropuertos
6. Mejorar modelo ML (más features)
7. Implementar CI/CD
8. Agregar métricas (Micrometer)

### Optimizaciones
1. Indexar base de datos
2. Implementar paginación
3. Comprimir respuestas HTTP
4. Optimizar queries JPA
5. Implementar circuit breaker

---

## 📝 Notas

- Todos los archivos siguen convenciones de nombres estándar
- Código documentado con JavaDoc y comentarios
- Logs estructurados con SLF4J
- Manejo de excepciones robusto
- Validaciones en múltiples capas
- Código limpio sin emojis (excepto README)

---

**Proyecto desarrollado para Hackathon FlightOnTime**  
**Fecha**: 2025-12-19  
**Versión**: 1.0.0
