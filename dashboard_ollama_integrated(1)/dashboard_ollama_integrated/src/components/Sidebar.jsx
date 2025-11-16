import React, { useState } from 'react';

const Sidebar = ({ activeModule, onModuleChange }) => {
  const [isCollapsed, setIsCollapsed] = useState(false);

  const modules = [
    {
      id: 'dashboard',
      name: 'Dashboard Principal',
      icon: '📊',
      description: 'Vista general de sensores'
    },
    {
      id: 'history',
      name: 'Historial por Fecha',
      icon: '📅',
      description: 'Datos históricos filtrados'
    },
    {
      id: 'alerts',
      name: 'Registro de Alertas',
      icon: '🚨',
      description: 'Historial de alertas'
    },
    {
      id: 'reports',
      name: 'Reportes',
      icon: '📈',
      description: 'Análisis y reportes'
    },
    {
      id: 'settings',
      name: 'Configuración',
      icon: '⚙️',
      description: 'Ajustes del sistema'
    }
  ];

  return (
    <div className={`bg-white shadow-lg border-r border-gray-200 transition-all duration-300 ${
      isCollapsed ? 'w-16' : 'w-64'
    } min-h-screen`}>
      {/* Toggle Button */}
      <div className="p-4 border-b border-gray-200">
        <button
          onClick={() => setIsCollapsed(!isCollapsed)}
          className="w-full flex items-center justify-center p-2 rounded-lg hover:bg-gray-100 transition-colors duration-200"
        >
          <span className="text-xl">{isCollapsed ? '▶️' : '◀️'}</span>
          {!isCollapsed && <span className="ml-2 font-medium text-gray-700">Módulos</span>}
        </button>
      </div>

      {/* Modules List */}
      <div className="p-2">
        {modules.map((module) => (
          <button
            key={module.id}
            onClick={() => onModuleChange(module.id)}
            className={`w-full flex items-center p-3 mb-2 rounded-lg transition-all duration-200 ${
              activeModule === module.id
                ? 'bg-blue-100 border-l-4 border-blue-500 text-blue-700'
                : 'hover:bg-gray-100 text-gray-700'
            }`}
            title={isCollapsed ? module.name : ''}
          >
            <span className="text-xl flex-shrink-0">{module.icon}</span>
            {!isCollapsed && (
              <div className="ml-3 text-left">
                <div className="font-medium text-sm">{module.name}</div>
                <div className="text-xs text-gray-500">{module.description}</div>
              </div>
            )}
          </button>
        ))}
      </div>

      {/* System Status */}
      {!isCollapsed && (
        <div className="absolute bottom-4 left-4 right-4">
          <div className="bg-green-50 border border-green-200 rounded-lg p-3">
            <div className="flex items-center mb-2">
              <div className="w-2 h-2 bg-green-400 rounded-full mr-2 animate-pulse"></div>
              <span className="text-sm font-medium text-green-800">Sistema Activo</span>
            </div>
            <div className="text-xs text-green-600">
              Monitoreo en tiempo real
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default Sidebar;