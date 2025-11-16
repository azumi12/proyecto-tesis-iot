import React, { useState } from 'react';
import { LineChart, Line, BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from 'recharts';

const ReportsModule = () => {
  const [reportType, setReportType] = useState('daily');
  const [selectedSensor, setSelectedSensor] = useState('all');
  const [dateFrom, setDateFrom] = useState(new Date(Date.now() - 7 * 24 * 60 * 60 * 1000).toISOString().split('T')[0]);
  const [dateTo, setDateTo] = useState(new Date().toISOString().split('T')[0]);

  const generateReportData = () => {
    const data = [];
    const startDate = new Date(dateFrom);
    const endDate = new Date(dateTo);
    const daysDiff = Math.ceil((endDate - startDate) / (1000 * 60 * 60 * 24));

    for (let i = 0; i <= daysDiff; i++) {
      const date = new Date(startDate);
      date.setDate(date.getDate() + i);
      
      data.push({
        date: date.toLocaleDateString('es-ES'),
        temperatura: {
          avg: parseFloat((22 + Math.sin(i * 0.2) * 3 + Math.random() * 2).toFixed(1)),
          min: parseFloat((18 + Math.sin(i * 0.15) * 2 + Math.random()).toFixed(1)),
          max: parseFloat((26 + Math.sin(i * 0.25) * 4 + Math.random() * 2).toFixed(1))
        },
        humedad: {
          avg: parseFloat((60 + Math.cos(i * 0.3) * 15 + Math.random() * 5).toFixed(1)),
          min: parseFloat((45 + Math.cos(i * 0.2) * 10 + Math.random() * 3).toFixed(1)),
          max: parseFloat((75 + Math.cos(i * 0.35) * 20 + Math.random() * 5).toFixed(1))
        },
        gas: {
          avg: Math.floor(200 + Math.sin(i * 0.4) * 80 + Math.random() * 30),
          min: Math.floor(150 + Math.sin(i * 0.3) * 50 + Math.random() * 20),
          max: Math.floor(250 + Math.sin(i * 0.5) * 100 + Math.random() * 40)
        }
      });
    }
    
    return data;
  };

  const reportData = generateReportData();

  const exportReport = () => {
    const csvContent = [
      ['Fecha', 'Temp Promedio (°C)', 'Temp Min (°C)', 'Temp Max (°C)', 'Humedad Promedio (%)', 'Humedad Min (%)', 'Humedad Max (%)', 'Gas Promedio (ppm)', 'Gas Min (ppm)', 'Gas Max (ppm)'],
      ...reportData.map(row => [
        row.date,
        row.temperatura.avg,
        row.temperatura.min,
        row.temperatura.max,
        row.humedad.avg,
        row.humedad.min,
        row.humedad.max,
        row.gas.avg,
        row.gas.min,
        row.gas.max
      ])
    ].map(row => row.join(',')).join('\n');
    
    const blob = new Blob([csvContent], { type: 'text/csv' });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `reporte_sensores_${dateFrom}_${dateTo}.csv`;
    a.click();
    window.URL.revokeObjectURL(url);
  };

  const getChartData = () => {
    if (selectedSensor === 'all') {
      return reportData.map(item => ({
        date: item.date,
        temperatura: item.temperatura.avg,
        humedad: item.humedad.avg,
        gas: item.gas.avg
      }));
    } else {
      return reportData.map(item => ({
        date: item.date,
        avg: item[selectedSensor].avg,
        min: item[selectedSensor].min,
        max: item[selectedSensor].max
      }));
    }
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="bg-gradient-to-r from-green-600 to-teal-600 rounded-xl shadow-lg p-6 text-white">
        <h2 className="text-2xl font-bold mb-2 flex items-center">
          <span className="mr-3">📈</span>
          Reportes y Análisis
        </h2>
        <p className="text-green-100">Genera reportes detallados y análisis de tendencias de sensores</p>
      </div>

      {/* Report Configuration */}
      <div className="bg-white rounded-xl shadow-lg p-6">
        <h3 className="text-lg font-semibold text-gray-800 mb-4">Configuración del Reporte</h3>
        
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-6">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Tipo de Reporte
            </label>
            <select
              value={reportType}
              onChange={(e) => setReportType(e.target.value)}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            >
              <option value="daily">Reporte Diario</option>
              <option value="weekly">Reporte Semanal</option>
              <option value="monthly">Reporte Mensual</option>
            </select>
          </div>
          
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Sensor
            </label>
            <select
              value={selectedSensor}
              onChange={(e) => setSelectedSensor(e.target.value)}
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
              Fecha Desde
            </label>
            <input
              type="date"
              value={dateFrom}
              onChange={(e) => setDateFrom(e.target.value)}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            />
          </div>
          
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Fecha Hasta
            </label>
            <input
              type="date"
              value={dateTo}
              onChange={(e) => setDateTo(e.target.value)}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            />
          </div>
        </div>
        
        <button
          onClick={exportReport}
          className="bg-green-500 hover:bg-green-600 text-white px-6 py-2 rounded-lg font-medium transition-colors duration-200 flex items-center"
        >
          <span className="mr-2">📊</span>
          Exportar Reporte CSV
        </button>
      </div>

      {/* Summary Statistics */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div className="bg-white rounded-xl shadow-lg p-6">
          <h4 className="text-lg font-semibold text-gray-800 mb-4 flex items-center">
            <span className="mr-2">🌡️</span>
            Temperatura
          </h4>
          <div className="space-y-2">
            <div className="flex justify-between">
              <span className="text-gray-600">Promedio:</span>
              <span className="font-semibold text-red-600">
                {(reportData.reduce((sum, item) => sum + item.temperatura.avg, 0) / reportData.length).toFixed(1)}°C
              </span>
            </div>
            <div className="flex justify-between">
              <span className="text-gray-600">Mínimo:</span>
              <span className="font-semibold text-blue-600">
                {Math.min(...reportData.map(item => item.temperatura.min)).toFixed(1)}°C
              </span>
            </div>
            <div className="flex justify-between">
              <span className="text-gray-600">Máximo:</span>
              <span className="font-semibold text-red-600">
                {Math.max(...reportData.map(item => item.temperatura.max)).toFixed(1)}°C
              </span>
            </div>
          </div>
        </div>

        <div className="bg-white rounded-xl shadow-lg p-6">
          <h4 className="text-lg font-semibold text-gray-800 mb-4 flex items-center">
            <span className="mr-2">💧</span>
            Humedad
          </h4>
          <div className="space-y-2">
            <div className="flex justify-between">
              <span className="text-gray-600">Promedio:</span>
              <span className="font-semibold text-blue-600">
                {(reportData.reduce((sum, item) => sum + item.humedad.avg, 0) / reportData.length).toFixed(1)}%
              </span>
            </div>
            <div className="flex justify-between">
              <span className="text-gray-600">Mínimo:</span>
              <span className="font-semibold text-green-600">
                {Math.min(...reportData.map(item => item.humedad.min)).toFixed(1)}%
              </span>
            </div>
            <div className="flex justify-between">
              <span className="text-gray-600">Máximo:</span>
              <span className="font-semibold text-blue-600">
                {Math.max(...reportData.map(item => item.humedad.max)).toFixed(1)}%
              </span>
            </div>
          </div>
        </div>

        <div className="bg-white rounded-xl shadow-lg p-6">
          <h4 className="text-lg font-semibold text-gray-800 mb-4 flex items-center">
            <span className="mr-2">🌬️</span>
            Gas
          </h4>
          <div className="space-y-2">
            <div className="flex justify-between">
              <span className="text-gray-600">Promedio:</span>
              <span className="font-semibold text-yellow-600">
                {Math.round(reportData.reduce((sum, item) => sum + item.gas.avg, 0) / reportData.length)} ppm
              </span>
            </div>
            <div className="flex justify-between">
              <span className="text-gray-600">Mínimo:</span>
              <span className="font-semibold text-green-600">
                {Math.min(...reportData.map(item => item.gas.min))} ppm
              </span>
            </div>
            <div className="flex justify-between">
              <span className="text-gray-600">Máximo:</span>
              <span className="font-semibold text-red-600">
                {Math.max(...reportData.map(item => item.gas.max))} ppm
              </span>
            </div>
          </div>
        </div>
      </div>

      {/* Chart */}
      <div className="bg-white rounded-xl shadow-lg p-6">
        <h3 className="text-xl font-bold text-gray-800 mb-4">
          Gráfico de Tendencias - {selectedSensor === 'all' ? 'Todos los Sensores' : selectedSensor.charAt(0).toUpperCase() + selectedSensor.slice(1)}
        </h3>
        
        <div className="h-96">
          <ResponsiveContainer width="100%" height="100%">
            {selectedSensor === 'all' ? (
              <LineChart data={getChartData()}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="date" />
                <YAxis />
                <Tooltip />
                <Legend />
                <Line type="monotone" dataKey="temperatura" stroke="#ef4444" strokeWidth={2} name="Temperatura (°C)" />
                <Line type="monotone" dataKey="humedad" stroke="#3b82f6" strokeWidth={2} name="Humedad (%)" />
                <Line type="monotone" dataKey="gas" stroke="#f59e0b" strokeWidth={2} name="Gas (ppm)" />
              </LineChart>
            ) : (
              <LineChart data={getChartData()}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="date" />
                <YAxis />
                <Tooltip />
                <Legend />
                <Line type="monotone" dataKey="avg" stroke="#3b82f6" strokeWidth={2} name="Promedio" />
                <Line type="monotone" dataKey="min" stroke="#10b981" strokeWidth={2} name="Mínimo" />
                <Line type="monotone" dataKey="max" stroke="#ef4444" strokeWidth={2} name="Máximo" />
              </LineChart>
            )}
          </ResponsiveContainer>
        </div>
      </div>

      {/* Data Table */}
      <div className="bg-white rounded-xl shadow-lg p-6">
        <h3 className="text-xl font-bold text-gray-800 mb-4">Datos Detallados</h3>
        
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="bg-gray-50 border-b border-gray-200">
                <th className="text-left p-3 font-semibold text-gray-700">Fecha</th>
                <th className="text-left p-3 font-semibold text-gray-700">Temp Prom</th>
                <th className="text-left p-3 font-semibold text-gray-700">Temp Min/Max</th>
                <th className="text-left p-3 font-semibold text-gray-700">Hum Prom</th>
                <th className="text-left p-3 font-semibold text-gray-700">Hum Min/Max</th>
                <th className="text-left p-3 font-semibold text-gray-700">Gas Prom</th>
                <th className="text-left p-3 font-semibold text-gray-700">Gas Min/Max</th>
              </tr>
            </thead>
            <tbody>
              {reportData.slice(0, 10).map((row, index) => (
                <tr key={index} className="border-b border-gray-100 hover:bg-gray-50">
                  <td className="p-3 text-gray-800">{row.date}</td>
                  <td className="p-3 text-red-600 font-medium">{row.temperatura.avg}°C</td>
                  <td className="p-3 text-gray-600">{row.temperatura.min}°C / {row.temperatura.max}°C</td>
                  <td className="p-3 text-blue-600 font-medium">{row.humedad.avg}%</td>
                  <td className="p-3 text-gray-600">{row.humedad.min}% / {row.humedad.max}%</td>
                  <td className="p-3 text-yellow-600 font-medium">{row.gas.avg} ppm</td>
                  <td className="p-3 text-gray-600">{row.gas.min} / {row.gas.max} ppm</td>
                </tr>
              ))}
            </tbody>
          </table>
          
          {reportData.length > 10 && (
            <div className="mt-4 text-center text-gray-500 text-sm">
              Mostrando 10 de {reportData.length} registros. Exporta para ver todos los datos.
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default ReportsModule;