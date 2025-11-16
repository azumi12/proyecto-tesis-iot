// Simulated sensor data to match ESP32 Firebase structure
export const generateSensorReading = () => {
  const now = new Date();
  return {
    timestamp: now.toISOString(),
    temperatura: (20 + Math.random() * 15).toFixed(1), // 20-35°C
    humedad: (40 + Math.random() * 40).toFixed(1),     // 40-80%
    gas: Math.floor(100 + Math.random() * 900)          // 100-1000 (analog reading)
  };
};

// Historical data for charts
export const generateHistoricalData = (hours = 24) => {
  const data = [];
  const now = new Date();
  
  for (let i = hours; i >= 0; i--) {
    const timestamp = new Date(now.getTime() - (i * 60 * 60 * 1000));
    data.push({
      time: timestamp.toLocaleTimeString('es-ES', { hour: '2-digit', minute: '2-digit' }),
      timestamp: timestamp.toISOString(),
      temperatura: parseFloat((22 + Math.sin(i * 0.1) * 3 + Math.random() * 2).toFixed(1)),
      humedad: parseFloat((60 + Math.cos(i * 0.15) * 15 + Math.random() * 5).toFixed(1)),
      gas: Math.floor(200 + Math.sin(i * 0.2) * 100 + Math.random() * 50)
    });
  }
  
  return data;
};

// Alert thresholds
export const THRESHOLDS = {
  temperatura: { min: 18, max: 32, unit: '°C' },
  humedad: { min: 30, max: 70, unit: '%' },
  gas: { min: 0, max: 500, unit: 'ppm' }
};

// Check if reading is within safe limits
export const checkAlerts = (reading) => {
  const alerts = [];
  
  if (reading.temperatura < THRESHOLDS.temperatura.min || reading.temperatura > THRESHOLDS.temperatura.max) {
    alerts.push({
      type: 'temperatura',
      message: `Temperatura fuera del rango: ${reading.temperatura}°C`,
      severity: 'warning'
    });
  }
  
  if (reading.humedad < THRESHOLDS.humedad.min || reading.humedad > THRESHOLDS.humedad.max) {
    alerts.push({
      type: 'humedad',
      message: `Humedad fuera del rango: ${reading.humedad}%`,
      severity: 'warning'
    });
  }
  
  if (reading.gas > THRESHOLDS.gas.max) {
    alerts.push({
      type: 'gas',
      message: `Nivel de gas elevado: ${reading.gas} ppm`,
      severity: 'danger'
    });
  }
  
  return alerts;
};