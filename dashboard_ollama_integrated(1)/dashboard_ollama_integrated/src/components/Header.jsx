import React, { useState } from 'react';
import UserManagement from './UserManagement';

const Header = ({ user, onLogout }) => {
  const [showUserManagement, setShowUserManagement] = useState(false);

  const handleLogout = () => {
    localStorage.removeItem('sensorAuth');
    onLogout();
  };

  const getUserRole = () => {
    const auth = JSON.parse(localStorage.getItem('sensorAuth') || '{}');
    const roleNames = {
      administrator: 'Administrador',
      technician: 'Técnico',
      user: 'Usuario'
    };
    return roleNames[auth.role] || 'Usuario';
  };

  const isAdmin = () => {
    const auth = JSON.parse(localStorage.getItem('sensorAuth') || '{}');
    return auth.role === 'administrator';
  };

  const getLoginTime = () => {
    const auth = JSON.parse(localStorage.getItem('sensorAuth') || '{}');
    if (auth.loginTime) {
      return new Date(auth.loginTime).toLocaleString('es-ES');
    }
    return 'Desconocido';
  };

  return (
    <>
      <div className="bg-white shadow-sm border-b border-gray-200 px-6 py-4">
        <div className="flex items-center justify-between">
          <div className="flex items-center">
            <span className="text-2xl mr-3">🌡️</span>
            <div>
              <h1 className="text-xl font-bold text-gray-800">Monitor de Sensores IoT</h1>
              <p className="text-sm text-gray-600">Sistema de monitoreo en tiempo real</p>
            </div>
          </div>
          
          <div className="flex items-center space-x-4">
            {isAdmin() && (
              <button
                onClick={() => setShowUserManagement(true)}
                className="bg-blue-500 hover:bg-blue-600 text-white px-4 py-2 rounded-lg text-sm font-medium transition-colors duration-200 flex items-center"
              >
                <span className="mr-2">👥</span>
                Gestionar Usuarios
              </button>
            )}
            
            <div className="text-right">
              <div className="flex items-center text-sm text-gray-700">
                <span className="mr-2">👤</span>
                <span className="font-medium">{user}</span>
                <span className="mx-2">•</span>
                <span className="text-blue-600">{getUserRole()}</span>
              </div>
              <div className="text-xs text-gray-500">
                Sesión iniciada: {getLoginTime()}
              </div>
            </div>
            
            <button
              onClick={handleLogout}
              className="bg-red-500 hover:bg-red-600 text-white px-4 py-2 rounded-lg text-sm font-medium transition-colors duration-200 flex items-center"
            >
              <span className="mr-2">🚪</span>
              Cerrar Sesión
            </button>
          </div>
        </div>
      </div>

      {showUserManagement && (
        <UserManagement onClose={() => setShowUserManagement(false)} />
      )}
    </>
  );
};

export default Header;