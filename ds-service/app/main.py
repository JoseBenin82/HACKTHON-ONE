"""
API FastAPI para predicción de retrasos de vuelos
"""

from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
import joblib
import numpy as np
import os
from typing import Dict

# Inicializar FastAPI
app = FastAPI(
    title="FlightOnTime ML Service",
    description="Servicio de Machine Learning para predicción de retrasos de vuelos",
    version="1.0.0"
)

# Cargar modelos y artefactos
MODEL_PATH = os.getenv('MODEL_PATH', '../models/model.pkl')
SCALER_PATH = os.getenv('SCALER_PATH', '../models/scaler.pkl')

try:
    model = joblib.load(MODEL_PATH)
    scaler = joblib.load(SCALER_PATH)
    le_airline = joblib.load('../models/le_airline.pkl')
    le_origin = joblib.load('../models/le_origin.pkl')
    le_destination = joblib.load('../models/le_destination.pkl')
    le_weather = joblib.load('../models/le_weather.pkl')
    
    # Cargar importancia de features
    import pandas as pd
    feature_importance_df = pd.read_csv('../models/feature_importance.csv')
    base_feature_importance = dict(zip(feature_importance_df['feature'], feature_importance_df['importance']))
    
    print("Models loaded successfully")
except Exception as e:
    print(f"Error loading models: {e}")
    print("Please run first: python app/train_model.py")
    raise


# Modelos de datos
class FlightPredictionRequest(BaseModel):
    airline: str = Field(..., description="Código de aerolínea")
    origin: str = Field(..., description="Código IATA del aeropuerto de origen")
    destination: str = Field(..., description="Código IATA del aeropuerto de destino")
    hour: int = Field(..., ge=0, le=23, description="Hora del vuelo (0-23)")
    day_of_week: int = Field(..., ge=0, le=6, description="Día de la semana (0=Lunes, 6=Domingo)")
    month: int = Field(..., ge=1, le=12, description="Mes (1-12)")
    distance: float = Field(..., gt=0, description="Distancia del vuelo en km")
    weather: str = Field(..., description="Condición climática (Despejado, Nublado, Lluvia, Tormenta)")


class FlightPredictionResponse(BaseModel):
    prediction: str = Field(..., description="PUNTUAL o RETRASADO")
    probability: float = Field(..., description="Probabilidad de la predicción (0-1)")
    feature_importance: Dict[str, float] = Field(..., description="Importancia de cada variable en la predicción")


# Endpoints
@app.get("/")
async def root():
    """Health check endpoint"""
    return {
        "service": "FlightOnTime ML Service",
        "status": "running",
        "version": "1.0.0"
    }


@app.get("/health")
async def health():
    """Detailed health check"""
    return {
        "status": "healthy",
        "model_loaded": model is not None,
        "scaler_loaded": scaler is not None
    }


@app.post("/predict", response_model=FlightPredictionResponse)
async def predict(request: FlightPredictionRequest):
    """
    Predice si un vuelo llegará a tiempo o con retraso
    """
    try:
        # Validar y encodear variables categóricas
        try:
            airline_encoded = encode_with_fallback(le_airline, request.airline)
            origin_encoded = encode_with_fallback(le_origin, request.origin)
            destination_encoded = encode_with_fallback(le_destination, request.destination)
            weather_encoded = encode_with_fallback(le_weather, request.weather)
        except ValueError as e:
            raise HTTPException(status_code=400, detail=f"Valor inválido: {str(e)}")
        
        # Preparar features en el orden correcto
        features = np.array([[
            airline_encoded,
            origin_encoded,
            destination_encoded,
            request.hour,
            request.day_of_week,
            request.month,
            request.distance,
            weather_encoded
        ]])
        
        # Escalar features
        features_scaled = scaler.transform(features)
        
        # Realizar predicción
        prediction = model.predict(features_scaled)[0]
        probability = model.predict_proba(features_scaled)[0]
        
        # Obtener probabilidad de la clase predicha
        pred_probability = probability[prediction]
        
        # Calcular importancia contextual de variables
        feature_importance = calculate_contextual_importance(
            request, 
            weather_encoded,
            base_feature_importance
        )
        
        # Mapear predicción a texto
        prediction_text = "RETRASADO" if prediction == 1 else "PUNTUAL"
        
        return FlightPredictionResponse(
            prediction=prediction_text,
            probability=float(pred_probability),
            feature_importance=feature_importance
        )
        
    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Error en predicción: {str(e)}")


def encode_with_fallback(encoder, value):
    """
    Encodea un valor categórico, usando el valor más común si no existe
    """
    try:
        # Intentar transformar directamente
        return encoder.transform([value])[0]
    except ValueError:
        # Si el valor no existe, usar el primer valor conocido (más común)
        print(f"Warning: Unknown value '{value}', using fallback")
        return 0


def calculate_contextual_importance(request, weather_encoded, base_importance):
    """
    Calcula la importancia contextual de las variables basada en los valores específicos
    """
    importance = {
        "distancia": 0.0,
        "hora_del_dia": 0.0,
        "clima": 0.0,
        "aerolinea": 0.0,
        "dia_semana": 0.0
    }
    
    # Importancia base
    importance["distancia"] = base_importance.get('distance', 0.25)
    importance["hora_del_dia"] = base_importance.get('hour', 0.20)
    importance["clima"] = base_importance.get('weather_encoded', 0.25)
    importance["aerolinea"] = base_importance.get('airline_encoded', 0.15)
    importance["dia_semana"] = base_importance.get('day_of_week', 0.15)
    
    # Ajustes contextuales
    
    # Si hay mal clima, aumentar su importancia
    if weather_encoded >= 2:  # Lluvia o Tormenta
        importance["clima"] += 0.15
        importance["distancia"] -= 0.05
        importance["hora_del_dia"] -= 0.05
        importance["aerolinea"] -= 0.05
    
    # Si es distancia larga, aumentar su importancia
    if request.distance > 5000:
        importance["distancia"] += 0.10
        importance["dia_semana"] -= 0.05
        importance["aerolinea"] -= 0.05
    
    # Si es hora pico, aumentar importancia de hora
    if request.hour in [7, 8, 9, 17, 18, 19]:
        importance["hora_del_dia"] += 0.10
        importance["dia_semana"] -= 0.05
        importance["aerolinea"] -= 0.05
    
    # Si es viernes o domingo, aumentar importancia de día
    if request.day_of_week in [4, 6]:
        importance["dia_semana"] += 0.05
        importance["aerolinea"] -= 0.05
    
    # Normalizar para que sumen 1.0
    total = sum(importance.values())
    if total > 0:
        importance = {k: v/total for k, v in importance.items()}
    
    return importance


if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)
