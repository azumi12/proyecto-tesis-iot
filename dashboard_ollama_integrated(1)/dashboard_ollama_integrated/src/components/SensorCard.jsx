import React from 'react';

const SensorCard = ({ title, value, unit, icon, trend, status = 'normal' }) => {
  const getStatusColor = () => {
    switch (status) {
      case 'warning': return 'border-yellow-400 bg-yellow-50';
      case 'danger': return 'border-red-400 bg-red-50';
      default: return 'border-green-400 bg-green-50';
    }
  };

  const getIconColor = () => {
    switch (status) {
      case 'warning': return 'text-yellow-600';
      case 'danger': return 'text-red-600';
      default: return 'text-green-600';
    }
  };

  const getTrendIcon = () => {
    if (trend > 0) return '↗️';
    if (trend < 0) return '↘️';
    return '➡️';
  };

  return (
    <div className={`bg-white rounded-xl shadow-lg p-6 border-l-4 ${getStatusColor()} transform hover:scale-105 transition-all duration-200`}>
      <div className="flex items-center justify-between">
        <div>
          <p className="text-sm font-medium text-gray-600 mb-1">{title}</p>
          <div className="flex items-baseline">
            <p className="text-3xl font-bold text-gray-900">{value}</p>
            <span className="ml-2 text-lg text-gray-500">{unit}</span>
          </div>
          <div className="flex items-center mt-2">
            <span className="text-sm text-gray-500 mr-2">Tendencia:</span>
            <span className="text-lg">{getTrendIcon()}</span>
          </div>
        </div>
        <div className={`text-4xl ${getIconColor()}`}>
          {icon}
        </div>
      </div>
      
      {status !== 'normal' && (
        <div className="mt-3 p-2 rounded-lg bg-white bg-opacity-70">
          <p className={`text-sm font-medium ${status === 'danger' ? 'text-red-700' : 'text-yellow-700'}`}>
            {status === 'danger' ? '⚠️ Valor crítico' : '⚡ Fuera del rango'}
          </p>
        </div>
      )}
    </div>
  );
};

export default SensorCard;