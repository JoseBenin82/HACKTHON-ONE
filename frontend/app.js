// API Base URL
const API_BASE_URL = 'http://localhost:8080';

// ===== Utility Functions =====
const $ = (selector) => document.querySelector(selector);
const $$ = (selector) => document.querySelectorAll(selector);

// ===== Prediction Form =====
const predictionForm = $('#predictionForm');
const loading = $('#loading');
const result = $('#result');

// Set default date/time
const now = new Date();
now.setMinutes(now.getMinutes() - now.getTimezoneOffset());
$('#fecha').value = now.toISOString().slice(0, 16);

// Handle prediction form submission
predictionForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    
    // Show loading, hide result
    loading.classList.add('active');
    result.classList.remove('active');
    
    const data = {
        aerolinea: $('#aerolinea').value,
        origen: $('#origen').value,
        destino: $('#destino').value,
        fecha: $('#fecha').value,
        distancia: 0
    };
    
    try {
        const response = await fetch(`${API_BASE_URL}/predict`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(data)
        });
        
        const responseData = await response.json();
        
        loading.classList.remove('active');
        result.classList.add('active');
        
        if (response.ok) {
            displayPredictionResult(responseData);
        } else {
            displayError(responseData);
        }
    } catch (error) {
        loading.classList.remove('active');
        result.classList.add('active');
        displayError({
            error: 'Error de Conexión',
            detalles: 'No se pudo conectar con el servidor. Verifica que esté ejecutándose.'
        });
    }
});

// Display prediction result
function displayPredictionResult(data) {
    const isPuntual = data.prevision === 'PUNTUAL';
    result.className = `result active ${isPuntual ? 'puntual' : 'retrasado'}`;
    
    let importanceHTML = '';
    if (data.importanciaVariables) {
        const sortedImportance = Object.entries(data.importanciaVariables)
            .sort((a, b) => b[1] - a[1]);
        
        importanceHTML = `
            <div class="importance">
                <h3 class="importance-title">Factores de Influencia</h3>
                ${sortedImportance.map(([key, value]) => `
                    <div class="importance-item">
                        <span>${formatFeatureName(key)}</span>
                        <div class="importance-bar">
                            <div class="importance-fill" style="width: ${value * 100}%"></div>
                        </div>
                        <span>${(value * 100).toFixed(1)}%</span>
                    </div>
                `).join('')}
            </div>
        `;
    }
    
    result.innerHTML = `
        <div class="result-icon">${isPuntual ? '✅' : '⚠️'}</div>
        <h2 class="result-title">${data.prevision}</h2>
        <div class="result-details">
            <div class="result-detail">
                <div class="result-detail-label">Probabilidad</div>
                <div class="result-detail-value">${(data.probabilidad * 100).toFixed(1)}%</div>
            </div>
            <div class="result-detail">
                <div class="result-detail-label">Distancia</div>
                <div class="result-detail-value">${data.distanciaCalculada.toFixed(0)} km</div>
            </div>
            <div class="result-detail">
                <div class="result-detail-label">Clima en Origen</div>
                <div class="result-detail-value">${data.climaOrigen}</div>
            </div>
        </div>
        ${importanceHTML}
    `;
    
    // Scroll to result
    result.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
}

// Display error
function displayError(data) {
    result.className = 'result active error';
    result.innerHTML = `
        <div class="result-icon">❌</div>
        <h2 class="result-title">${data.error || 'Error'}</h2>
        <div class="result-details">
            <div class="result-detail" style="grid-column: 1 / -1;">
                <div class="result-detail-label">Detalles</div>
                <div class="result-detail-value" style="font-size: 1.125rem;">
                    ${data.detalles || data.detail || 'Ha ocurrido un error inesperado'}
                </div>
            </div>
        </div>
    `;
    
    result.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
}

// Format feature names
function formatFeatureName(key) {
    const names = {
        'distancia': '✈️ Distancia',
        'hora_del_dia': '🕐 Hora del Día',
        'clima': '🌦️ Clima',
        'aerolinea': '🏢 Aerolínea',
        'dia_semana': '📅 Día de la Semana'
    };
    return names[key] || key;
}

// ===== Statistics =====
const loadStatsBtn = $('#loadStatsBtn');
const statsContainer = $('#statsContainer');

loadStatsBtn.addEventListener('click', async () => {
    loadStatsBtn.disabled = true;
    loadStatsBtn.innerHTML = '<span class="btn-icon">⏳</span> Cargando...';
    
    try {
        const response = await fetch(`${API_BASE_URL}/stats`);
        const data = await response.json();
        
        if (response.ok) {
            displayStats(data);
        } else {
            statsContainer.innerHTML = `
                <div class="card" style="grid-column: 1 / -1; text-align: center; color: var(--danger-color);">
                    <p>Error al cargar estadísticas</p>
                </div>
            `;
        }
    } catch (error) {
        statsContainer.innerHTML = `
            <div class="card" style="grid-column: 1 / -1; text-align: center; color: var(--danger-color);">
                <p>Error de conexión al cargar estadísticas</p>
            </div>
        `;
    } finally {
        loadStatsBtn.disabled = false;
        loadStatsBtn.innerHTML = '<span class="btn-icon">📊</span> Actualizar Estadísticas';
    }
});

// Display statistics
function displayStats(data) {
    const hourlyData = Object.entries(data.prediccionesPorHora || {});
    const hourlyHTML = hourlyData.map(([range, count]) => `
        <div class="result-detail">
            <div class="result-detail-label">${range}</div>
            <div class="result-detail-value">${count}</div>
        </div>
    `).join('');
    
    statsContainer.innerHTML = `
        <div class="stat-card">
            <div class="stat-icon">📊</div>
            <div class="stat-value">${data.totalVuelos || 0}</div>
            <div class="stat-label">Total de Vuelos</div>
        </div>
        
        <div class="stat-card">
            <div class="stat-icon">⚠️</div>
            <div class="stat-value">${data.porcentajeRetrasos?.toFixed(1) || 0}%</div>
            <div class="stat-label">Retrasos</div>
        </div>
        
        <div class="stat-card">
            <div class="stat-icon">🎯</div>
            <div class="stat-value">${data.promedioProbabilidad?.toFixed(2) || 0}</div>
            <div class="stat-label">Probabilidad Promedio</div>
        </div>
        
        <div class="stat-card">
            <div class="stat-icon">📅</div>
            <div class="stat-value">${data.fecha || 'Hoy'}</div>
            <div class="stat-label">Fecha</div>
        </div>
        
        ${hourlyData.length > 0 ? `
            <div class="card" style="grid-column: 1 / -1;">
                <h3 style="margin-bottom: 1.5rem; text-align: center;">Predicciones por Hora</h3>
                <div class="result-details">
                    ${hourlyHTML}
                </div>
            </div>
        ` : ''}
    `;
    
    statsContainer.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
}

// ===== Batch Prediction =====
const csvFile = $('#csvFile');
const uploadArea = $('#uploadArea');
const batchResult = $('#batchResult');

// Handle file selection
csvFile.addEventListener('change', async (e) => {
    const file = e.target.files[0];
    if (!file) return;
    
    if (!file.name.endsWith('.csv')) {
        alert('Por favor selecciona un archivo CSV válido');
        return;
    }
    
    uploadArea.innerHTML = `
        <div class="upload-icon">⏳</div>
        <h3 class="upload-title">Procesando ${file.name}...</h3>
        <p class="upload-description">Esto puede tomar unos momentos</p>
    `;
    
    const formData = new FormData();
    formData.append('file', file);
    
    try {
        const response = await fetch(`${API_BASE_URL}/predict/batch`, {
            method: 'POST',
            body: formData
        });
        
        const data = await response.json();
        
        if (response.ok) {
            displayBatchResult(data);
        } else {
            displayBatchError(data);
        }
    } catch (error) {
        displayBatchError({
            error: 'Error de Conexión',
            detalles: 'No se pudo procesar el archivo'
        });
    }
    
    // Reset upload area
    uploadArea.innerHTML = `
        <div class="upload-icon">📁</div>
        <h3 class="upload-title">Arrastra tu archivo CSV aquí</h3>
        <p class="upload-description">o haz clic para seleccionar</p>
        <input type="file" id="csvFile" accept=".csv" class="file-input">
        <button type="button" class="btn btn-secondary" onclick="document.getElementById('csvFile').click()">
            Seleccionar Archivo
        </button>
    `;
    
    // Re-attach event listener
    $('#csvFile').addEventListener('change', csvFile.onchange);
});

// Display batch result
function displayBatchResult(data) {
    const rows = data.predicciones.map(pred => `
        <tr>
            <td>${pred.fila}</td>
            <td>
                <span class="status-badge status-${pred.prevision.toLowerCase()}">
                    ${pred.prevision}
                </span>
            </td>
            <td>${(pred.probabilidad * 100).toFixed(1)}%</td>
            <td>${pred.distanciaCalculada.toFixed(0)} km</td>
        </tr>
    `).join('');
    
    batchResult.innerHTML = `
        <div class="card">
            <h3 style="margin-bottom: 1.5rem;">
                ✅ Procesados ${data.totalProcesados} vuelos
            </h3>
            <div style="overflow-x: auto;">
                <table class="batch-table">
                    <thead>
                        <tr>
                            <th>Fila</th>
                            <th>Predicción</th>
                            <th>Probabilidad</th>
                            <th>Distancia</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${rows}
                    </tbody>
                </table>
            </div>
        </div>
    `;
    
    batchResult.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
}

// Display batch error
function displayBatchError(data) {
    batchResult.innerHTML = `
        <div class="card" style="background: var(--warning-gradient); color: white;">
            <div class="result-icon">❌</div>
            <h3 style="text-align: center; margin-bottom: 1rem;">${data.error || 'Error'}</h3>
            <p style="text-align: center;">${data.detalles || 'No se pudo procesar el archivo'}</p>
        </div>
    `;
    
    batchResult.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
}

// ===== Smooth Scroll for Navigation =====
$$('.nav-link').forEach(link => {
    link.addEventListener('click', (e) => {
        const href = link.getAttribute('href');
        if (href.startsWith('#')) {
            e.preventDefault();
            const target = $(href);
            if (target) {
                target.scrollIntoView({ behavior: 'smooth' });
                
                // Update active link
                $$('.nav-link').forEach(l => l.classList.remove('active'));
                link.classList.add('active');
            }
        }
    });
});

// ===== Drag and Drop for CSV Upload =====
uploadArea.addEventListener('dragover', (e) => {
    e.preventDefault();
    uploadArea.style.borderColor = 'var(--primary-color)';
    uploadArea.style.background = 'var(--bg-secondary)';
});

uploadArea.addEventListener('dragleave', () => {
    uploadArea.style.borderColor = '';
    uploadArea.style.background = '';
});

uploadArea.addEventListener('drop', (e) => {
    e.preventDefault();
    uploadArea.style.borderColor = '';
    uploadArea.style.background = '';
    
    const files = e.dataTransfer.files;
    if (files.length > 0) {
        csvFile.files = files;
        csvFile.dispatchEvent(new Event('change'));
    }
});

// ===== Auto-load stats on page load (optional) =====
// Uncomment to auto-load stats when page loads
// window.addEventListener('load', () => {
//     setTimeout(() => loadStatsBtn.click(), 1000);
// });

console.log('🚀 FlightOnTime Frontend loaded successfully!');
console.log('📡 API Base URL:', API_BASE_URL);
