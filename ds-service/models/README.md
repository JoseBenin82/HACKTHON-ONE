# Modelos de Machine Learning

Este directorio contiene los modelos entrenados y artefactos necesarios para el servicio de predicción.

## Archivos Generados

Después de ejecutar `python app/train_model.py`, se generarán los siguientes archivos:

- **model.pkl**: Modelo Random Forest entrenado
- **scaler.pkl**: StandardScaler para normalización de features
- **le_airline.pkl**: LabelEncoder para aerolíneas
- **le_origin.pkl**: LabelEncoder para aeropuertos de origen
- **le_destination.pkl**: LabelEncoder para aeropuertos de destino
- **le_weather.pkl**: LabelEncoder para condiciones climáticas
- **feature_importance.csv**: Importancia de cada feature en el modelo

## Uso

Los modelos se cargan automáticamente al iniciar el servicio FastAPI.

```python
model = joblib.load('models/model.pkl')
scaler = joblib.load('models/scaler.pkl')
```

## Reentrenamiento

Para reentrenar el modelo:

```bash
cd ds-service
python app/train_model.py
```

Esto generará nuevos archivos .pkl con el modelo actualizado.
