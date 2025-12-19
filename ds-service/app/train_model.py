"""
Script de entrenamiento del modelo de predicción de retrasos de vuelos
Genera datos sintéticos y entrena un modelo Random Forest
"""

import numpy as np
import pandas as pd
from sklearn.ensemble import RandomForestClassifier
from sklearn.preprocessing import LabelEncoder, StandardScaler
from sklearn.model_selection import train_test_split
from sklearn.metrics import accuracy_score, classification_report, confusion_matrix
import joblib
import os

# Crear directorio para modelos si no existe
os.makedirs('../models', exist_ok=True)

# Configuración de semilla para reproducibilidad
np.random.seed(42)

# Generar dataset sintético
print("Generando dataset sintético...")
n_samples = 5000

# Aerolíneas
airlines = ['LATAM', 'GOL', 'AVIANCA', 'COPA', 'AMERICAN', 'UNITED', 'DELTA']

# Aeropuertos
airports = ['GRU', 'GIG', 'EZE', 'JFK', 'MIA', 'BOG', 'LIM', 'SCL', 'MEX', 'MAD', 'LAX', 'ORD']

# Condiciones climáticas
weather_conditions = ['Despejado', 'Nublado', 'Lluvia', 'Tormenta']

# Generar datos
data = {
    'airline': np.random.choice(airlines, n_samples),
    'origin': np.random.choice(airports, n_samples),
    'destination': np.random.choice(airports, n_samples),
    'hour': np.random.randint(0, 24, n_samples),
    'day_of_week': np.random.randint(0, 7, n_samples),
    'month': np.random.randint(1, 13, n_samples),
    'distance': np.random.uniform(200, 10000, n_samples),
    'weather': np.random.choice(weather_conditions, n_samples)
}

df = pd.DataFrame(data)

# Eliminar vuelos donde origen = destino
df = df[df['origin'] != df['destination']]

# Generar etiqueta de retraso basada en reglas lógicas
def generate_delay_label(row):
    """
    Genera etiqueta de retraso basada en factores realistas:
    - Clima adverso aumenta probabilidad de retraso
    - Distancias largas aumentan probabilidad
    - Horas pico (7-9, 17-19) aumentan probabilidad
    - Ciertos días de la semana (viernes, domingo) aumentan probabilidad
    """
    delay_score = 0
    
    # Factor clima (40% de peso)
    if row['weather'] == 'Tormenta':
        delay_score += 0.6
    elif row['weather'] == 'Lluvia':
        delay_score += 0.3
    elif row['weather'] == 'Nublado':
        delay_score += 0.1
    
    # Factor distancia (30% de peso)
    if row['distance'] > 5000:
        delay_score += 0.3
    elif row['distance'] > 2000:
        delay_score += 0.15
    
    # Factor hora pico (20% de peso)
    if row['hour'] in [7, 8, 9, 17, 18, 19]:
        delay_score += 0.2
    
    # Factor día de la semana (10% de peso)
    if row['day_of_week'] in [4, 6]:  # Viernes y Domingo
        delay_score += 0.1
    
    # Añadir algo de aleatoriedad
    delay_score += np.random.uniform(-0.15, 0.15)
    
    # Convertir a binario (umbral 0.5)
    return 1 if delay_score > 0.5 else 0

df['delayed'] = df.apply(generate_delay_label, axis=1)

print(f"Dataset generado: {len(df)} muestras")
print(f"Distribución de clases:")
print(df['delayed'].value_counts())
print(f"Porcentaje de retrasos: {(df['delayed'].sum() / len(df) * 100):.2f}%")

# Preparar features
print("\nPreparando features...")

# Label Encoding para variables categóricas
le_airline = LabelEncoder()
le_origin = LabelEncoder()
le_destination = LabelEncoder()
le_weather = LabelEncoder()

df['airline_encoded'] = le_airline.fit_transform(df['airline'])
df['origin_encoded'] = le_origin.fit_transform(df['origin'])
df['destination_encoded'] = le_destination.fit_transform(df['destination'])
df['weather_encoded'] = le_weather.fit_transform(df['weather'])

# Features para el modelo
feature_columns = ['airline_encoded', 'origin_encoded', 'destination_encoded', 
                   'hour', 'day_of_week', 'month', 'distance', 'weather_encoded']

X = df[feature_columns]
y = df['delayed']

# Split train/test
X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2, random_state=42, stratify=y)

# Escalar features
print("Escalando features...")
scaler = StandardScaler()
X_train_scaled = scaler.fit_transform(X_train)
X_test_scaled = scaler.transform(X_test)

# Entrenar modelo
print("\nEntrenando modelo Random Forest...")
model = RandomForestClassifier(
    n_estimators=100,
    max_depth=10,
    min_samples_split=5,
    min_samples_leaf=2,
    random_state=42,
    n_jobs=-1
)

model.fit(X_train_scaled, y_train)

# Evaluar modelo
print("\nEvaluando modelo...")
y_pred = model.predict(X_test_scaled)
accuracy = accuracy_score(y_test, y_pred)

print(f"Accuracy: {accuracy:.4f}")
print("\nReporte de Clasificación:")
print(classification_report(y_test, y_pred, target_names=['Puntual', 'Retrasado']))
print("\nMatriz de Confusión:")
print(confusion_matrix(y_test, y_pred))

# Feature importance
feature_importance = pd.DataFrame({
    'feature': feature_columns,
    'importance': model.feature_importances_
}).sort_values('importance', ascending=False)

print("\nImportancia de Features:")
print(feature_importance)

# Guardar modelo y artefactos
print("\nGuardando modelo y artefactos...")
joblib.dump(model, '../models/model.pkl')
joblib.dump(scaler, '../models/scaler.pkl')
joblib.dump(le_airline, '../models/le_airline.pkl')
joblib.dump(le_origin, '../models/le_origin.pkl')
joblib.dump(le_destination, '../models/le_destination.pkl')
joblib.dump(le_weather, '../models/le_weather.pkl')

# Guardar feature importance
feature_importance.to_csv('../models/feature_importance.csv', index=False)

print("\nModel trained and saved successfully!")
print("Generated files:")
print("  - ../models/model.pkl")
print("  - ../models/scaler.pkl")
print("  - ../models/le_*.pkl")
print("  - ../models/feature_importance.csv")
