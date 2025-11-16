import React from 'react';

const AlertPanel = ({ alerts }) => {
  if (!alerts || alerts.length === 0) {
    return (
      <div className="bg-green-50 border border-green-200 rounded-lg p-4">
        <div className="flex items-center">
          <div className="text-green-600 text-xl mr-3">✅</div>
          <div>
            <h3 className="text-lg font-semibold text-green-800">Sistema Normal</h3>
            <p className="text-green-700">Todos los sensores funcionan dentro de los parámetros normales.</p>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="space-y-3">
      <h3 className="text-lg font-semibold text-gray-800 flex items-center">
        <span className="text-red-500 mr-2">🚨</span>
        Alertas Activas ({alerts.length})
      </h3>
      
      {alerts.map((alert, index) => (
        <div
          key={index}
          className={`border rounded-lg p-4 ${
            alert.severity === 'danger'
              ? 'bg-red-50 border-red-200'
              : 'bg-yellow-50 border-yellow-200'
          }`}
        >
          <div className="flex items-start">
            <div className={`text-xl mr-3 ${
              alert.severity === 'danger' ? 'text-red-600' : 'text-yellow-600'
            }`}>
              {alert.severity === 'danger' ? '🔴' : '🟡'}
            </div>
            <div className="flex-1">
              <div className="flex items-center justify-between">
                <span className={`inline-block px-2 py-1 rounded text-xs font-medium ${
                  alert.severity === 'danger'
                    ? 'bg-red-100 text-red-800'
                    : 'bg-yellow-100 text-yellow-800'
                }`}>
                  {alert.type.toUpperCase()}
                </span>
                <span className="text-xs text-gray-500">
                  {new Date().toLocaleTimeString('es-ES')}
                </span>
              </div>
              <p className={`mt-2 ${
                alert.severity === 'danger' ? 'text-red-700' : 'text-yellow-700'
              }`}>
                {alert.message}
              </p>
            </div>
          </div>
        </div>
      ))}
    </div>
  );
};

export default AlertPanel;