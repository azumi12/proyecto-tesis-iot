import React, { useState } from 'react';
import { THRESHOLDS } from '../../data/sensorData';

const SettingsModule = () => {
  const [thresholds, setThresholds] = useState(THRESHOLDS);
  const [notifications, setNotifications] = useState({
    email: true,
    browser: true,
    sound: false
  });
  const [updateInterval, setUpdateInterval] = useState(5);
  const [dataRetention, setDataRetention] = useState(30);
  const [saved, setSaved] = useState(false);

  const handleThresholdChange = (sensor, type, value) => {
    setThresholds(prev => ({
      ...prev,
      [sensor]: {
        ...prev[sensor],
        [type]: parseFloat(value)
      }
    }));
  };

  const handleNotificationChange = (type) => {
    setNotifications(prev => ({
      ...prev,
      [type]: !prev[type]
    }));
  };

  const saveSettings = () => {
    // Simulate saving settings
    localStorage.setItem('sensorSettings', JSON.stringify({
      thresholds,
      notifications,
      updateInterval,
      dataRetention
    }));
    
    setSaved(true);
    setTimeout(() => setSaved(false), 3000);
  };

  const resetSettings = () => {
    setThresholds(THRESHOLDS);
    setNotifications({
      email: true,
      browser: true,
      sound: false
    });
    setUpdateInterval(5);
    setDataRetention(30);
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="bg-gradient-to-r from-gray-600 to-blue-600 rounded-xl shadow-lg p-6 text-white">
        <h2 className="text-2xl font-bold mb-2 flex items-center">
          <span className="mr-3">⚙️</span>
          Configuración del Sistema
        </h2>
        <p className="text-gray-100">Ajusta los parámetros y configuraciones del sistema de monitoreo</p>
      </div>

      {/* Alert Thresholds */}
      <div className="bg-white rounded-xl shadow-lg p-6">
        <h3 className="text-xl font-bold text-gray-800 mb-4 flex items-center">
          <span className="mr-2">🎯</span>
          Umbrales de Alerta
        </h3>
        
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          {/* Temperature */}
          <div className="border border-gray-200 rounded-lg p-4">
            <h4 className="font-semibold text-gray-800 mb-3 flex items-center">
              <span className="mr-2">🌡️</span>
              Temperatura (°C)
            </h4>
            <div className="space-y-3">
              <div>
                <label className="block text-sm text-gray-600 mb-1">Mínimo</label>
                <input
                  type="number"
                  value={thresholds.temperatura.min}
                  onChange={(e) => handleThresholdChange('temperatura', 'min', e.target.value)}
                  className="w-full px-3 py-2 border border-gray-300 rounded focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                />
              </div>
              <div>
                <label className="block text-sm text-gray-600 mb-1">Máximo</label>
                <input
                  type="number"
                  value={thresholds.temperatura.max}
                  onChange={(e) => handleThresholdChange('temperatura', 'max', e.target.value)}
                  className="w-full px-3 py-2 border border-gray-300 rounded focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                />
              </div>
            </div>
          </div>

          {/* Humidity */}
          <div className="border border-gray-200 rounded-lg p-4">
            <h4 className="font-semibold text-gray-800 mb-3 flex items-center">
              <span className="mr-2">💧</span>
              Humedad (%)
            </h4>
            <div className="space-y-3">
              <div>
                <label className="block text-sm text-gray-600 mb-1">Mínimo</label>
                <input
                  type="number"
                  value={thresholds.humedad.min}
                  onChange={(e) => handleThresholdChange('humedad', 'min', e.target.value)}
                  className="w-full px-3 py-2 border border-gray-300 rounded focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                />
              </div>
              <div>
                <label className="block text-sm text-gray-600 mb-1">Máximo</label>
                <input
                  type="number"
                  value={thresholds.humedad.max}
                  onChange={(e) => handleThresholdChange('humedad', 'max', e.target.value)}
                  className="w-full px-3 py-2 border border-gray-300 rounded focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                />
              </div>
            </div>
          </div>

          {/* Gas */}
          <div className="border border-gray-200 rounded-lg p-4">
            <h4 className="font-semibold text-gray-800 mb-3 flex items-center">
              <span className="mr-2">🌬️</span>
              Gas (ppm)
            </h4>
            <div className="space-y-3">
              <div>
                <label className="block text-sm text-gray-600 mb-1">Mínimo</label>
                <input
                  type="number"
                  value={thresholds.gas.min}
                  onChange={(e) => handleThresholdChange('gas', 'min', e.target.value)}
                  className="w-full px-3 py-2 border border-gray-300 rounded focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                />
              </div>
              <div>
                <label className="block text-sm text-gray-600 mb-1">Máximo</label>
                <input
                  type="number"
                  value={thresholds.gas.max}
                  onChange={(e) => handleThresholdChange('gas', 'max', e.target.value)}
                  className="w-full px-3 py-2 border border-gray-300 rounded focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                />
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Notifications */}
      <div className="bg-white rounded-xl shadow-lg p-6">
        <h3 className="text-xl font-bold text-gray-800 mb-4 flex items-center">
          <span className="mr-2">🔔</span>
          Configuración de Notificaciones
        </h3>
        
        <div className="space-y-4">
          <div className="flex items-center justify-between p-4 border border-gray-200 rounded-lg">
            <div>
              <h4 className="font-medium text-gray-800">Notificaciones por Email</h4>
              <p className="text-sm text-gray-600">Recibir alertas por correo electrónico</p>
            </div>
            <label className="relative inline-flex items-center cursor-pointer">
              <input
                type="checkbox"
                checked={notifications.email}
                onChange={() => handleNotificationChange('email')}
                className="sr-only peer"
              />
              <div className="w-11 h-6 bg-gray-200 peer-focus:outline-none peer-focus:ring-4 peer-focus:ring-blue-300 rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-gray-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-blue-600"></div>
            </label>
          </div>

          <div className="flex items-center justify-between p-4 border border-gray-200 rounded-lg">
            <div>
              <h4 className="font-medium text-gray-800">Notificaciones del Navegador</h4>
              <p className="text-sm text-gray-600">Mostrar notificaciones en el navegador</p>
            </div>
            <label className="relative inline-flex items-center cursor-pointer">
              <input
                type="checkbox"
                checked={notifications.browser}
                onChange={() => handleNotificationChange('browser')}
                className="sr-only peer"
              />
              <div className="w-11 h-6 bg-gray-200 peer-focus:outline-none peer-focus:ring-4 peer-focus:ring-blue-300 rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-gray-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-blue-600"></div>
            </label>
          </div>

          <div className="flex items-center justify-between p-4 border border-gray-200 rounded-lg">
            <div>
              <h4 className="font-medium text-gray-800">Sonidos de Alerta</h4>
              <p className="text-sm text-gray-600">Reproducir sonidos para alertas críticas</p>
            </div>
            <label className="relative inline-flex items-center cursor-pointer">
              <input
                type="checkbox"
                checked={notifications.sound}
                onChange={() => handleNotificationChange('sound')}
                className="sr-only peer"
              />
              <div className="w-11 h-6 bg-gray-200 peer-focus:outline-none peer-focus:ring-4 peer-focus:ring-blue-300 rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-gray-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-blue-600"></div>
            </label>
          </div>
        </div>
      </div>

      {/* System Settings */}
      <div className="bg-white rounded-xl shadow-lg p-6">
        <h3 className="text-xl font-bold text-gray-800 mb-4 flex items-center">
          <span className="mr-2">🔧</span>
          Configuración del Sistema
        </h3>
        
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Intervalo de Actualización (segundos)
            </label>
            <select
              value={updateInterval}
              onChange={(e) => setUpdateInterval(parseInt(e.target.value))}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            >
              <option value={1}>1 segundo</option>
              <option value={5}>5 segundos</option>
              <option value={10}>10 segundos</option>
              <option value={30}>30 segundos</option>
              <option value={60}>1 minuto</option>
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Retención de Datos (días)
            </label>
            <select
              value={dataRetention}
              onChange={(e) => setDataRetention(parseInt(e.target.value))}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            >
              <option value={7}>7 días</option>
              <option value={15}>15 días</option>
              <option value={30}>30 días</option>
              <option value={90}>90 días</option>
              <option value={365}>1 año</option>
            </select>
          </div>
        </div>
      </div>

      {/* Action Buttons */}
      <div className="flex justify-between">
        <button
          onClick={resetSettings}
          className="bg-gray-500 hover:bg-gray-600 text-white px-6 py-3 rounded-lg font-medium transition-colors duration-200"
        >
          🔄 Restaurar Valores por Defecto
        </button>

        <button
          onClick={saveSettings}
          className="bg-green-500 hover:bg-green-600 text-white px-6 py-3 rounded-lg font-medium transition-colors duration-200 flex items-center"
        >
          <span className="mr-2">💾</span>
          Guardar Configuración
        </button>
      </div>

      {saved && (
        <div className="bg-green-50 border border-green-200 rounded-lg p-4 flex items-center">
          <span className="text-green-500 mr-2">✅</span>
          <span className="text-green-700">Configuración guardada exitosamente</span>
        </div>
      )}
    </div>
  );
};

export default SettingsModule;