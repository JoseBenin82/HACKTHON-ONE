# Python FastAPI ML Service
FROM python:3.9-slim

WORKDIR /app

# Copiar requirements
COPY requirements.txt .

# Instalar dependencias
RUN pip install --no-cache-dir -r requirements.txt

# Copiar código
COPY app/ ./app/
COPY models/ ./models/

# Exponer puerto
EXPOSE 8000

# Variables de entorno
ENV MODEL_PATH=/app/models/model.pkl
ENV SCALER_PATH=/app/models/scaler.pkl

# Comando de inicio
CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8000"]
