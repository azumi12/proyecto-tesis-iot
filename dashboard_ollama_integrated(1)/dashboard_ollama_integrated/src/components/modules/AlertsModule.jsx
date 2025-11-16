import React, { useState, useEffect } from 'react';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, PieChart, Pie, Cell } from 'recharts';

const AlertsModule = () => {
  const [alerts, setAlerts] = useState([]);
  const [filteredAlerts, setFilteredAlerts] = useState([]);
  const [filterType, setFilterType] = useState('all');
  const [filterDate, setFilterDate] = useState('');
  const [alertStats, setAlertStats] = useState({});

  useEffect(() => {
    generateAlertHistory();
  }, []);

  useEffect(() => {
    filterAlerts();
  }, [alerts, filterType, filterDate]);

  const generateAlertHistory = () => {
    const alertTypes = ['temperatura', 'humedad', 'gas'];
    const severities = ['warning', 'danger'];
    const alertHistory = [];

    // Generate 50 random alerts over the last 30 days
    for (let i = 0; i < 50; i++) {
      const daysAgo = Math.floor(Math.random() * 30);
      const hoursAgo = Math.floor(Math.random() * 24);
      const minutesAgo = Math.floor(Math.random() * 60);
      
      const timestamp = new Date();
      timestamp.setDate(timestamp.getDate() - daysAgo);
      timestamp.setHours(timestamp.getHours() - hoursAgo);
      timestamp.setMinutes(timestamp.getMinutes() - minutesAgo);
      
      const type = alertTypes[Math.floor(Math.random() * alertTypes.length)];
      const severity = severities[Math.floor(Math.random() * severities.length)];
      
      let message = '';
      let value = 0;
      
      switch (type) {
        case 'temperatura':
          value = severity === 'danger' ? (Math.random() > 0.5 ? 35 + Math.random() * 5 : 15 - Math.random() * 3) : (Math.random() > 0.5 ? 32 + Math.random() * 3 : 18 - Math.random() * 2);
          message = `Temperatura ${severity === 'danger' ? 'crítica' : 'fuera del rango'}: ${value.toFixed(1)}°C`;
          break;
        case 'humedad':
          value = severity === 'danger' ? (Math.random() > 0.5 ? 80 + Math.random() * 15 : 20 - Math.random() * 10) : (Math.random() > 0.5 ? 70 + Math.random() * 10 : 30 - Math.random() * 5);
          message = `Humedad ${severity === 'danger' ? 'crítica' : 'fuera del rango'}: ${value.toFixed(1)}%`;
          break;
        case 'gas':
          value = severity === 'danger' ? 600 + Math.random() * 400 : 500 + Math.random() * 100;
          message = `Nivel de gas ${severity === 'danger' ? 'peligroso' : 'elevado'}: ${Math.round(value)} ppm`;
          break;
      }
      
      alertHistory.push({
        id: i + 1,
        type,
        severity,
        message,
        value: parseFloat(value.toFixed(1)),
        timestamp: timestamp.toISOString(),
        dateStr: timestamp.toLocaleDateString('es-ES'),
        timeStr: timestamp.toLocaleTimeString('es-ES'),
        resolved: Math.random() > 0.3 // 70% resolved
      });
    }
    
    // Sort by timestamp (newest first)
    alertHistory.sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp));
    
    setAlerts(alertHistory);
    calculateAlertStats(alertHistory);
  };

  const filterAlerts = () => {
    let filtered = [...alerts];
    
    if (filterType !== 'all') {
      filtered = filtered.filter(alert => alert.type === filterType);
    }
    
    if (filterDate) {
      filtered = filtered.filter(alert => alert.dateStr === new Date(filterDate).toLocaleDateString('es-ES'));
    }
    
    setFilteredAlerts(filtered);
  };

  const calculateAlertStats = (alertData) => {
    const stats = {
      total: alertData.length,
      byType: {},
      bySeverity: {},
      resolved: alertData.filter(a => a.resolved).length,
      pending: alertData.filter(a => !a.resolved).length
    };
    
    alertData.forEach(alert => {
      stats.byType[alert.type] = (stats.byType[alert.type] || 0) + 1;
      stats.bySeverity[alert.severity] = (stats.bySeverity[alert.severity] || 0) + 1;
    });
    
    setAlertStats(stats);
  };

  const getAlertIcon = (type) => {
    const icons = {
      temperatura: '🌡️',
      humedad: '💧',
      gas: '🌬️'
    };
    return icons[type] || '⚠️';
  };

  const getAlertColor = (severity) => {
    return severity === 'danger' ? 'text-red-600' : 'text-yellow-600';
  };

  const getAlertBg = (severity) => {
    return severity === 'danger' ? 'bg-red-50 border-red-200' : 'bg-yellow-50 border-yellow-200';
  };

  const pieColors = ['#ef4444', '#f59e0b', '#3b82f6'];
  const pieData = Object.entries(alertStats.byType || {}).map(([type, count], index) => ({
    name: type === 'temperatura' ? 'Temperatura' : type === 'humedad' ? 'Humedad' : 'Gas',
    value: count,
    color: pieColors[index]
  }));

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="bg-gradient-to-r from-red-600 to-orange-600 rounded-xl shadow-lg p-6 text-white">
        <h2 className="text-2xl font-bold mb-2 flex items-center">
          <span className="mr-3">🚨</span>
          Registro de Alertas
        </h2>
        <p className="text-red-100">Historial completo de alertas y notificaciones del sistema</p>
      </div>

      {/* Statistics Cards */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
        <div className="bg-white rounded-xl shadow-lg p-6">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-sm text-gray-600">Total de Alertas</p>
              <p className="text-2xl font-bold text-gray-800">{alertStats.total || 0}</p>
            </div>
            <div className="text-3xl">📊</div>
          </div>
        </div>
        
        <div className="bg-white rounded-xl shadow-lg p-6">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-sm text-gray-600">Resueltas</p>
              <p className="text-2xl font-bold text-green-600">{alertStats.resolved || 0}</p>
            </div>
            <div className="text-3xl">✅</div>
          </div>
        </div>
        
        <div className="bg-white rounded-xl shadow-lg p-6">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-sm text-gray-600">Pendientes</p>
              <p className="text-2xl font-bold text-red-600">{alertStats.pending || 0}</p>
            </div>
            <div className="text-3xl">⏳</div>
          </div>
        </div>
        
        <div className="bg-white rounded-xl shadow-lg p-6">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-sm text-gray-600">Críticas</p>
              <p className="text-2xl font-bold text-red-600">{alertStats.bySeverity?.danger || 0}</p>
            </div>
            <div className="text-3xl">🔴</div>
          </div>
        </div>
      </div>

      {/* Filters */}
      <div className="bg-white rounded-xl shadow-lg p-6">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Tipo de Sensor
            </label>
            <select
              value={filterType}
              onChange={(e) => setFilterType(e.target.value)}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            >
              <option value="all">Todos los sensores</option>
              <option value="temperatura">Temperatura</option>
              <option value="humedad">Humedad</option>
              <option value="gas">Gas</option>
            </select>
          </div>
          
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Fecha Específica
            </label>
            <input
              type="date"
              value={filterDate}
              onChange={(e) => setFilterDate(e.target.value)}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            />
          </div>
          
          <div className="flex items-end">
            <button
              onClick={() => {
                setFilterType('all');
                setFilterDate('');
              }}
              className="w-full bg-gray-500 hover:bg-gray-600 text-white px-4 py-2 rounded-lg font-medium transition-colors duration-200"
            >
              🔄 Limpiar Filtros
            </button>
          </div>
        </div>
      </div>

      {/* Charts */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Pie Chart */}
        <div className="bg-white rounded-xl shadow-lg p-6">
          <h3 className="text-xl font-bold text-gray-800 mb-4">Alertas por Tipo de Sensor</h3>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie
                  data={pieData}
                  cx="50%"
                  cy="50%"
                  outerRadius={80}
                  dataKey="value"
                  label={({ name, value }) => `${name}: ${value}`}
                >
                  {pieData.map((entry, index) => (
                    <Cell key={`cell-${index}`} fill={entry.color} />
                  ))}
                </Pie>
                <Tooltip />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* Bar Chart */}
        <div className="bg-white rounded-xl shadow-lg p-6">
          <h3 className="text-xl font-bold text-gray-800 mb-4">Alertas por Severidad</h3>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={[
                { name: 'Advertencias', value: alertStats.bySeverity?.warning || 0, fill: '#f59e0b' },
                { name: 'Críticas', value: alertStats.bySeverity?.danger || 0, fill: '#ef4444' }
              ]}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="name" />
                <YAxis />
                <Tooltip />
                <Bar dataKey="value" />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      {/* Alerts List */}
      <div className="bg-white rounded-xl shadow-lg p-6">
        <h3 className="text-xl font-bold text-gray-800 mb-4 flex items-center">
          <span className="mr-2">📋</span>
          Lista de Alertas ({filteredAlerts.length})
        </h3>
        
        <div className="space-y-3 max-h-96 overflow-y-auto">
          {filteredAlerts.slice(0, 20).map((alert) => (
            <div
              key={alert.id}
              className={`border rounded-lg p-4 ${getAlertBg(alert.severity)}`}
            >
              <div className="flex items-start justify-between">
                <div className="flex items-start">
                  <div className="text-2xl mr-3">{getAlertIcon(alert.type)}</div>
                  <div className="flex-1">
                    <div className="flex items-center mb-2">
                      <span className={`inline-block px-2 py-1 rounded text-xs font-medium mr-2 ${
                        alert.severity === 'danger'
                          ? 'bg-red-100 text-red-800'
                          : 'bg-yellow-100 text-yellow-800'
                      }`}>
                        {alert.severity === 'danger' ? 'CRÍTICA' : 'ADVERTENCIA'}
                      </span>
                      <span className={`inline-block px-2 py-1 rounded text-xs font-medium ${
                        alert.resolved
                          ? 'bg-green-100 text-green-800'
                          : 'bg-red-100 text-red-800'
                      }`}>
                        {alert.resolved ? 'RESUELTA' : 'PENDIENTE'}
                      </span>
                    </div>
                    <p className={`font-medium ${getAlertColor(alert.severity)}`}>
                      {alert.message}
                    </p>
                    <p className="text-sm text-gray-500 mt-1">
                      {alert.dateStr} a las {alert.timeStr}
                    </p>
                  </div>
                </div>
              </div>
            </div>
          ))}
          
          {filteredAlerts.length === 0 && (
            <div className="text-center py-8 text-gray-500">
              <div className="text-4xl mb-2">🔍</div>
              <p>No se encontraron alertas con los filtros aplicados</p>
            </div>
          )}
          
          {filteredAlerts.length > 20 && (
            <div className="text-center py-4 text-gray-500 text-sm">
              Mostrando 20 de {filteredAlerts.length} alertas
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default AlertsModule;