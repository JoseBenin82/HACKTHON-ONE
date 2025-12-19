# 🎨 FlightOnTime - Frontend

Frontend standalone moderno y profesional para el sistema de predicción de retrasos de vuelos.

## 📋 Características

- ✨ **Diseño Moderno**: Gradientes, animaciones y efectos glassmorphism
- 📱 **Responsive**: Adaptado para desktop, tablet y móvil
- 🎯 **3 Secciones Principales**:
  - Predicción Individual
  - Estadísticas del Día
  - Predicción por Lotes (CSV)
- 🎨 **UI/UX Premium**: Inspirado en las mejores prácticas de diseño web
- ⚡ **Interactivo**: Drag & drop, animaciones suaves, feedback visual

## 🚀 Cómo Ejecutar

### Opción 1: Servidor Python Simple

```bash
cd frontend
python -m http.server 3000
```

Luego abrir: http://localhost:3000

### Opción 2: Live Server (VS Code)

1. Instalar extensión "Live Server" en VS Code
2. Click derecho en `index.html`
3. Seleccionar "Open with Live Server"

### Opción 3: Integrado en Backend

El frontend también está disponible en:
http://localhost:8080 (cuando el backend está corriendo)

## 📁 Archivos

- `index.html` - Estructura HTML
- `styles.css` - Estilos CSS con sistema de diseño
- `app.js` - Lógica JavaScript y API calls

## 🎨 Sistema de Diseño

### Colores

- **Primary**: Gradiente púrpura (#667eea → #764ba2)
- **Success**: Gradiente verde (#11998e → #38ef7d)
- **Danger**: Gradiente rojo (#eb3349 → #f45c43)
- **Warning**: Gradiente rosa (#f093fb → #f5576c)

### Tipografía

- **Font**: Inter (Google Fonts)
- **Pesos**: 300, 400, 600, 700, 800

### Espaciado

- Sistema consistente de 8px
- Border radius: 8px, 12px, 16px, 20px

## 🔌 Integración con API

El frontend se conecta al backend en `http://localhost:8080`:

- `POST /predict` - Predicción individual
- `GET /stats` - Estadísticas
- `POST /predict/batch` - Predicción por lotes

## 📸 Capturas

### Predicción Individual
- Formulario con dropdowns de aerolíneas y aeropuertos
- Resultado con gradiente (verde=puntual, rojo=retrasado)
- Gráfico de importancia de variables

### Estadísticas
- Cards con métricas clave
- Distribución por hora del día

### Predicción por Lotes
- Drag & drop de archivos CSV
- Tabla con resultados

## 🛠️ Personalización

### Cambiar API URL

Editar en `app.js`:

```javascript
const API_BASE_URL = 'http://localhost:8080';
```

### Modificar Colores

Editar variables CSS en `styles.css`:

```css
:root {
    --primary-gradient: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    /* ... más variables */
}
```

## 📱 Responsive Breakpoints

- Desktop: > 768px
- Tablet/Mobile: ≤ 768px

## ⚡ Performance

- CSS optimizado con variables
- JavaScript vanilla (sin frameworks)
- Imágenes optimizadas (SVG para iconos)
- Lazy loading de estadísticas

## 🎯 Próximas Mejoras

- [ ] Gráficos con Chart.js
- [ ] Modo oscuro
- [ ] Historial de predicciones
- [ ] Exportar resultados a PDF
- [ ] Notificaciones push

---

**Desarrollado con ❤️ para FlightOnTime Hackathon**
