import React, { useState, useEffect, useMemo } from 'react';
import SensorCard from './SensorCard';
import AlertPanel from './AlertPanel';
import RealTimeChart from './charts/RealTimeChart';
import { checkAlerts, THRESHOLDS } from '../data/sensorData';
import { useFirebaseData } from '../hooks/useFirebaseData';
import { useFirebaseHistory } from '../hooks/useFirebaseData';

const SensorDashboard = () => {
  // Hook de Firebase para datos en tiempo real
  const { data: firebaseData, loading, error, isConnected } = useFirebaseData();

  const [currentReading, setCurrentReading] = useState({
    temperatura: 0,
    humedad: 0,
    gas: 0,
    timestamp: new Date().toISOString(),
  });
  // Datos históricos almacenados en Firebase
  const { historyData } = useFirebaseHistory();
  const chartData = useMemo(() => {
    if (!historyData || historyData.length === 0) return [];
    // historyData viene descendente por timestamp; para el gráfico conviene ascendente
    const asc = [...historyData].reverse();
    return asc.map(item => {
      const ts = item.timestamp || item.fecha;
      const d = new Date(ts);
      const valid = !isNaN(d.getTime());
      return {
        time: valid ? d.toLocaleTimeString('es-ES', { hour: '2-digit', minute: '2-digit' }) : '',
        timestamp: valid ? d.toISOString() : new Date().toISOString(),
        temperatura: parseFloat(item.temperatura ?? item.temperature ?? item.temp ?? 0),
        humedad: parseFloat(item.humedad ?? item.humidity ?? item.hum ?? 0),
        gas: parseInt(item.gas ?? item.gasLevel ?? item.airQuality ?? 0),
      };
    });
  }, [historyData]);
  const [alerts, setAlerts] = useState([]);
  const [lastUpdate, setLastUpdate] = useState(new Date());

  // Efecto para procesar datos de Firebase
  useEffect(() => {
    if (firebaseData) {
      // Normalizar nombres de campos (soportar diferentes variaciones)
      const normalizedData = {
        temperatura: firebaseData.temperatura || firebaseData.temperature || firebaseData.temp || 0,
        humedad: firebaseData.humedad || firebaseData.humidity || firebaseData.hum || 0,
        gas: firebaseData.gas || firebaseData.gasLevel || firebaseData.airQuality || 0,
        timestamp: firebaseData.timestamp || firebaseData.fecha || new Date().toISOString()
      };
      
      setCurrentReading(normalizedData);
      const parsed = new Date(normalizedData.timestamp);
      setLastUpdate(isNaN(parsed.getTime()) ? new Date() : parsed);
      
      // Verificar alertas con datos reales
      const newAlerts = checkAlerts(normalizedData);
      setAlerts(newAlerts);
    }
  }, [firebaseData]);

  // Sin fallback: cuando no hay conexión, se muestran valores vacíos

  const getSensorStatus = (value, type) => {
    const threshold = THRESHOLDS[type];
    if (value < threshold.min || value > threshold.max) {
      return value > threshold.max ? 'danger' : 'warning';
    }
    return 'normal';
  };

  const calculateTrend = (current, historical, type) => {
    if (historical.length < 2) return 0;
    const previous = historical[historical.length - 2][type];
    return current - previous;
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="bg-gradient-to-r from-blue-600 to-purple-600 rounded-xl shadow-lg p-6 text-white">
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-3xl font-bold mb-2">🌡️ Monitor de Sensores IoT</h1>
            <p className="text-blue-100">
              Monitoreo en tiempo real de temperatura, humedad y calidad del aire
            </p>
          </div>
          <div className="text-right">
            <div className={`flex items-center mb-2 ${isConnected ? 'text-green-300' : 'text-red-300'}`}>
              <div className={`w-3 h-3 rounded-full mr-2 ${isConnected ? 'bg-green-400' : 'bg-red-400'} animate-pulse`}></div>
              <span className="text-sm font-medium">
                {loading ? 'Conectando...' : isConnected ? 'Firebase Conectado' : 'Firebase Desconectado'}
              </span>
            </div>
            <p className="text-sm text-blue-200">
              Última actualización: {!isNaN(lastUpdate.getTime()) ? lastUpdate.toLocaleTimeString('es-ES') : '-'}
            </p>
          </div>
        </div>
      </div>

      {/* Sensor Cards */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <SensorCard
          title="Temperatura"
          value={currentReading.temperatura}
          unit="°C"
          icon="🌡️"
          trend={calculateTrend(parseFloat(currentReading.temperatura), chartData, 'temperatura')}
          status={getSensorStatus(parseFloat(currentReading.temperatura), 'temperatura')}
        />
        
        <SensorCard
          title="Humedad"
          value={currentReading.humedad}
          unit="%"
          icon="💧"
          trend={calculateTrend(parseFloat(currentReading.humedad), chartData, 'humedad')}
          status={getSensorStatus(parseFloat(currentReading.humedad), 'humedad')}
        />
        
        <SensorCard
          title="Calidad del Aire"
          value={currentReading.gas}
          unit="ppm"
          icon="🌬️"
          trend={calculateTrend(parseInt(currentReading.gas), chartData, 'gas')}
          status={getSensorStatus(parseInt(currentReading.gas), 'gas')}
        />
      </div>

      {/* Alerts Panel */}
      <AlertPanel alerts={alerts} />

      {/* Historical Chart */}
      <RealTimeChart 
        data={chartData} 
        title="Histórico de Sensores (datos almacenados)"
        count={chartData.length}
      />

      {/* Panel de Debug Firebase */}
      {firebaseData && (
        <div className="bg-gray-50 rounded-xl shadow-lg p-6">
          <h3 className="text-xl font-bold text-gray-800 mb-4 flex items-center">
            <span className="mr-2">🔍</span>
            Panel de Debug - Datos Firebase
          </h3>
          <div className="bg-gray-800 text-green-400 p-4 rounded-lg font-mono text-sm overflow-x-auto">
            <pre>{JSON.stringify(firebaseData, null, 2)}</pre>
          </div>
          {error && (
            <div className="mt-4 p-4 bg-red-100 border border-red-400 text-red-700 rounded">
              <strong>Error de Firebase:</strong> {error}
            </div>
          )}
        </div>
      )}

      {/* System Info */}
      <div className="bg-white rounded-xl shadow-lg p-6">
        <h3 className="text-xl font-bold text-gray-800 mb-4 flex items-center">
          <span className="mr-2">⚙️</span>
          Información del Sistema
        </h3>
        
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          <div>
            <h4 className="font-semibold text-gray-700 mb-3">Configuración de Sensores</h4>
            <div className="space-y-2 text-sm">
              <div className="flex justify-between">
                <span>DHT22 (Temp/Hum):</span>
                <span className="text-green-600 font-medium">GPIO 15</span>
              </div>
              <div className="flex justify-between">
                <span>MQ2 (Gas):</span>
                <span className="text-green-600 font-medium">GPIO 34</span>
              </div>
              <div className="flex justify-between">
                <span>Frecuencia de lectura:</span>
                <span className="text-blue-600 font-medium">5 segundos</span>
              </div>
            </div>
          </div>
          
          <div>
            <h4 className="font-semibold text-gray-700 mb-3">Umbrales de Alerta</h4>
            <div className="space-y-2 text-sm">
              <div className="flex justify-between">
                <span>Temperatura:</span>
                <span className="text-gray-600">{THRESHOLDS.temperatura.min}°C - {THRESHOLDS.temperatura.max}°C</span>
              </div>
              <div className="flex justify-between">
                <span>Humedad:</span>
                <span className="text-gray-600">{THRESHOLDS.humedad.min}% - {THRESHOLDS.humedad.max}%</span>
              </div>
              <div className="flex justify-between">
                <span>Gas (máximo):</span>
                <span className="text-gray-600">{THRESHOLDS.gas.max} ppm</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default SensorDashboard;