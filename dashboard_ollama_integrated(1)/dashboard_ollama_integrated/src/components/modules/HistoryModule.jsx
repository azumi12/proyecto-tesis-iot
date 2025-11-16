import React, { useState, useEffect } from 'react';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer, BarChart, Bar } from 'recharts';
import { generateHistoricalData } from '../../data/sensorData';
import { database, ref, onValue, off } from '../../config/firebase';

const HistoryModule = () => {
  const [selectedDate, setSelectedDate] = useState(new Date().toISOString().split('T')[0]);
  const [dateRange, setDateRange] = useState('day');
  const [historicalData, setHistoricalData] = useState([]);
  const [filteredData, setFilteredData] = useState([]);
  const [loading, setLoading] = useState(false);
  const [stats, setStats] = useState({});

  useEffect(() => {
    loadHistoricalData();
  }, [selectedDate, dateRange]);

  const loadHistoricalData = async () => {
    setLoading(true);
    
    try {
      // Intentar cargar datos desde Firebase
      const historyRef = ref(database, '/history');
      
      onValue(historyRef, (snapshot) => {
        const firebaseData = snapshot.val();
        
        if (firebaseData) {
          // Convertir datos de Firebase a formato esperado
          const firebaseArray = Object.keys(firebaseData).map(key => ({
            id: key,
            ...firebaseData[key],
            // Normalizar nombres de campos
            temperatura: firebaseData[key].temperatura || firebaseData[key].temperature || firebaseData[key].temp || 0,
            humedad: firebaseData[key].humedad || firebaseData[key].humidity || firebaseData[key].hum || 0,
            gas: firebaseData[key].gas || firebaseData[key].gasLevel || firebaseData[key].airQuality || 0
          }));
          
          // Filtrar por fecha y rango seleccionado
          const filteredFirebaseData = filterDataByDateRange(firebaseArray, selectedDate, dateRange);
          
          if (filteredFirebaseData.length > 0) {
            setHistoricalData(filteredFirebaseData);
            setFilteredData(filteredFirebaseData);
            calculateStats(filteredFirebaseData);
            setLoading(false);
            return;
          }
        }
        
        // Fallback a datos simulados si no hay datos en Firebase
        generateFallbackData();
      }, (error) => {
        console.error('Error al cargar datos de Firebase:', error);
        generateFallbackData();
      });
      
    } catch (error) {
      console.error('Error de conexión Firebase:', error);
      generateFallbackData();
    }
  };

  const filterDataByDateRange = (data, selectedDate, dateRange) => {
    const selectedDateTime = new Date(selectedDate);
    
    return data.filter(item => {
      const itemDate = new Date(item.timestamp);
      
      if (dateRange === 'day') {
        return itemDate.toDateString() === selectedDateTime.toDateString();
      } else if (dateRange === 'week') {
        const weekStart = new Date(selectedDateTime);
        weekStart.setDate(selectedDateTime.getDate() - selectedDateTime.getDay());
        const weekEnd = new Date(weekStart);
        weekEnd.setDate(weekStart.getDate() + 6);
        return itemDate >= weekStart && itemDate <= weekEnd;
      } else if (dateRange === 'month') {
        return itemDate.getMonth() === selectedDateTime.getMonth() && 
               itemDate.getFullYear() === selectedDateTime.getFullYear();
      }
      return false;
    }).map(item => ({
      ...item,
      time: formatTimeForRange(new Date(item.timestamp), dateRange),
      fullTime: new Date(item.timestamp).toLocaleString('es-ES')
    }));
  };

  const formatTimeForRange = (date, range) => {
    if (range === 'day') {
      return date.toLocaleTimeString('es-ES', { hour: '2-digit', minute: '2-digit' });
    } else if (range === 'week') {
      return date.toLocaleDateString('es-ES', { weekday: 'short', day: 'numeric' });
    } else if (range === 'month') {
      return date.getDate().toString();
    }
    return date.toLocaleString('es-ES');
  };

  const generateFallbackData = async () => {
    // Simular delay de API
    await new Promise(resolve => setTimeout(resolve, 800));
    
    let data = [];
    const selectedDateTime = new Date(selectedDate);
    
    if (dateRange === 'day') {
      // Generar datos por hora para el día seleccionado
      for (let hour = 0; hour < 24; hour++) {
        const timestamp = new Date(selectedDateTime);
        timestamp.setHours(hour, 0, 0, 0);
        
        data.push({
          time: timestamp.toLocaleTimeString('es-ES', { hour: '2-digit', minute: '2-digit' }),
          fullTime: timestamp.toLocaleString('es-ES'),
          timestamp: timestamp.toISOString(),
          temperatura: parseFloat((22 + Math.sin(hour * 0.3) * 4 + Math.random() * 3).toFixed(1)),
          humedad: parseFloat((55 + Math.cos(hour * 0.2) * 20 + Math.random() * 8).toFixed(1)),
          gas: Math.floor(150 + Math.sin(hour * 0.4) * 80 + Math.random() * 40)
        });
      }
    } else if (dateRange === 'week') {
      // Generar datos diarios para la semana seleccionada
      for (let day = 0; day < 7; day++) {
        const timestamp = new Date(selectedDateTime);
        timestamp.setDate(timestamp.getDate() - timestamp.getDay() + day);
        
        data.push({
          time: timestamp.toLocaleDateString('es-ES', { weekday: 'short', day: 'numeric' }),
          fullTime: timestamp.toLocaleDateString('es-ES'),
          timestamp: timestamp.toISOString(),
          temperatura: parseFloat((23 + Math.sin(day * 0.5) * 3 + Math.random() * 2).toFixed(1)),
          humedad: parseFloat((58 + Math.cos(day * 0.3) * 15 + Math.random() * 6).toFixed(1)),
          gas: Math.floor(180 + Math.sin(day * 0.6) * 60 + Math.random() * 30)
        });
      }
    } else if (dateRange === 'month') {
      // Generar datos diarios para el mes seleccionado
      const daysInMonth = new Date(selectedDateTime.getFullYear(), selectedDateTime.getMonth() + 1, 0).getDate();
      
      for (let day = 1; day <= daysInMonth; day++) {
        const timestamp = new Date(selectedDateTime.getFullYear(), selectedDateTime.getMonth(), day);
        
        data.push({
          time: `${day}`,
          fullTime: timestamp.toLocaleDateString('es-ES'),
          timestamp: timestamp.toISOString(),
          temperatura: parseFloat((21 + Math.sin(day * 0.2) * 5 + Math.random() * 4).toFixed(1)),
          humedad: parseFloat((60 + Math.cos(day * 0.15) * 18 + Math.random() * 7).toFixed(1)),
          gas: Math.floor(200 + Math.sin(day * 0.25) * 100 + Math.random() * 50)
        });
      }
    }
    
    setHistoricalData(data);
    setFilteredData(data);
    calculateStats(data);
    setLoading(false);
  };

  const calculateStats = (data) => {
    if (data.length === 0) return;
    
    const temps = data.map(d => d.temperatura);
    const humidity = data.map(d => d.humedad);
    const gas = data.map(d => d.gas);
    
    setStats({
      temperatura: {
        avg: (temps.reduce((a, b) => a + b, 0) / temps.length).toFixed(1),
        min: Math.min(...temps).toFixed(1),
        max: Math.max(...temps).toFixed(1)
      },
      humedad: {
        avg: (humidity.reduce((a, b) => a + b, 0) / humidity.length).toFixed(1),
        min: Math.min(...humidity).toFixed(1),
        max: Math.max(...humidity).toFixed(1)
      },
      gas: {
        avg: Math.round(gas.reduce((a, b) => a + b, 0) / gas.length),
        min: Math.min(...gas),
        max: Math.max(...gas)
      }
    });
  };

  const exportData = () => {
    const csvContent = [
      ['Fecha/Hora', 'Temperatura (°C)', 'Humedad (%)', 'Gas (ppm)'],
      ...filteredData.map(row => [
        row.fullTime,
        row.temperatura,
        row.humedad,
        row.gas
      ])
    ].map(row => row.join(',')).join('\n');
    
    const blob = new Blob([csvContent], { type: 'text/csv' });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `sensores_${selectedDate}_${dateRange}.csv`;
    a.click();
    window.URL.revokeObjectURL(url);
  };

  const CustomTooltip = ({ active, payload, label }) => {
    if (active && payload && payload.length) {
      return (
        <div className="bg-white p-4 border border-gray-200 rounded-lg shadow-lg">
          <p className="font-semibold text-gray-800 mb-2">{payload[0]?.payload?.fullTime}</p>
          {payload.map((entry, index) => (
            <p key={index} style={{ color: entry.color }} className="text-sm">
              {`${entry.name}: ${entry.value}${entry.name === 'temperatura' ? '°C' : entry.name === 'humedad' ? '%' : ' ppm'}`}
            </p>
          ))}
        </div>
      );
    }
    return null;
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="bg-gradient-to-r from-purple-600 to-blue-600 rounded-xl shadow-lg p-6 text-white">
        <h2 className="text-2xl font-bold mb-2 flex items-center">
          <span className="mr-3">📅</span>
          Historial por Fecha
        </h2>
        <p className="text-purple-100">Consulta datos históricos de sensores por períodos específicos</p>
      </div>

      {/* Filters */}
      <div className="bg-white rounded-xl shadow-lg p-6">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mb-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Fecha de Referencia
            </label>
            <input
              type="date"
              value={selectedDate}
              onChange={(e) => setSelectedDate(e.target.value)}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            />
          </div>
          
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Período
            </label>
            <select
              value={dateRange}
              onChange={(e) => setDateRange(e.target.value)}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            >
              <option value="day">Día (24 horas)</option>
              <option value="week">Semana</option>
              <option value="month">Mes</option>
            </select>
          </div>
          
          <div className="flex items-end">
            <button
              onClick={exportData}
              disabled={loading || filteredData.length === 0}
              className="w-full bg-green-500 hover:bg-green-600 text-white px-4 py-2 rounded-lg font-medium transition-colors duration-200 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              📊 Exportar CSV
            </button>
          </div>
        </div>
      </div>

      {loading ? (
        <div className="bg-white rounded-xl shadow-lg p-12 text-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto mb-4"></div>
          <p className="text-gray-600">Cargando datos históricos...</p>
        </div>
      ) : (
        <>
          {/* Statistics Cards */}
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
            {Object.entries(stats).map(([sensor, data]) => (
              <div key={sensor} className="bg-white rounded-xl shadow-lg p-6">
                <h3 className="text-lg font-semibold text-gray-800 mb-4 capitalize flex items-center">
                  <span className="mr-2">
                    {sensor === 'temperatura' ? '🌡️' : sensor === 'humedad' ? '💧' : '🌬️'}
                  </span>
                  {sensor === 'temperatura' ? 'Temperatura' : sensor === 'humedad' ? 'Humedad' : 'Gas'}
                </h3>
                <div className="space-y-2">
                  <div className="flex justify-between">
                    <span className="text-gray-600">Promedio:</span>
                    <span className="font-semibold text-blue-600">
                      {data.avg}{sensor === 'temperatura' ? '°C' : sensor === 'humedad' ? '%' : ' ppm'}
                    </span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-gray-600">Mínimo:</span>
                    <span className="font-semibold text-green-600">
                      {data.min}{sensor === 'temperatura' ? '°C' : sensor === 'humedad' ? '%' : ' ppm'}
                    </span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-gray-600">Máximo:</span>
                    <span className="font-semibold text-red-600">
                      {data.max}{sensor === 'temperatura' ? '°C' : sensor === 'humedad' ? '%' : ' ppm'}
                    </span>
                  </div>
                </div>
              </div>
            ))}
          </div>

          {/* Historical Chart */}
          <div className="bg-white rounded-xl shadow-lg p-6">
            <h3 className="text-xl font-bold text-gray-800 mb-4 flex items-center">
              <span className="mr-2">📈</span>
              Gráfico Histórico - {dateRange === 'day' ? 'Por Horas' : dateRange === 'week' ? 'Por Días' : 'Por Días del Mes'}
            </h3>
            
            <div className="h-96">
              <ResponsiveContainer width="100%" height="100%">
                <LineChart data={filteredData} margin={{ top: 5, right: 30, left: 20, bottom: 5 }}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
                  <XAxis 
                    dataKey="time" 
                    stroke="#666"
                    fontSize={12}
                    tick={{ fill: '#666' }}
                  />
                  <YAxis 
                    stroke="#666"
                    fontSize={12}
                    tick={{ fill: '#666' }}
                  />
                  <Tooltip content={<CustomTooltip />} />
                  <Legend />
                  
                  <Line
                    type="monotone"
                    dataKey="temperatura"
                    stroke="#ef4444"
                    strokeWidth={3}
                    dot={{ fill: '#ef4444', strokeWidth: 2, r: 4 }}
                    name="Temperatura"
                  />
                  
                  <Line
                    type="monotone"
                    dataKey="humedad"
                    stroke="#3b82f6"
                    strokeWidth={3}
                    dot={{ fill: '#3b82f6', strokeWidth: 2, r: 4 }}
                    name="Humedad"
                  />
                  
                  <Line
                    type="monotone"
                    dataKey="gas"
                    stroke="#f59e0b"
                    strokeWidth={3}
                    dot={{ fill: '#f59e0b', strokeWidth: 2, r: 4 }}
                    name="Gas"
                  />
                </LineChart>
              </ResponsiveContainer>
            </div>
          </div>

          {/* Data Table */}
          <div className="bg-white rounded-xl shadow-lg p-6">
            <h3 className="text-xl font-bold text-gray-800 mb-4 flex items-center">
              <span className="mr-2">📋</span>
              Tabla de Datos
            </h3>
            
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead>
                  <tr className="bg-gray-50 border-b border-gray-200">
                    <th className="text-left p-3 font-semibold text-gray-700">Fecha/Hora</th>
                    <th className="text-left p-3 font-semibold text-gray-700">Temperatura (°C)</th>
                    <th className="text-left p-3 font-semibold text-gray-700">Humedad (%)</th>
                    <th className="text-left p-3 font-semibold text-gray-700">Gas (ppm)</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredData.slice(0, 10).map((row, index) => (
                    <tr key={index} className="border-b border-gray-100 hover:bg-gray-50">
                      <td className="p-3 text-gray-800">{row.fullTime}</td>
                      <td className="p-3 text-red-600 font-medium">{row.temperatura}°C</td>
                      <td className="p-3 text-blue-600 font-medium">{row.humedad}%</td>
                      <td className="p-3 text-yellow-600 font-medium">{row.gas} ppm</td>
                    </tr>
                  ))}
                </tbody>
              </table>
              
              {filteredData.length > 10 && (
                <div className="mt-4 text-center text-gray-500 text-sm">
                  Mostrando 10 de {filteredData.length} registros. Exporta para ver todos los datos.
                </div>
              )}
            </div>
          </div>
        </>
      )}
    </div>
  );
};

export default HistoryModule;