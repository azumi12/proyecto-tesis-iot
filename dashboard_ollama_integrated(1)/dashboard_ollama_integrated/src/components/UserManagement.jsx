import React, { useState, useEffect } from 'react';

const UserManagement = ({ onClose }) => {
  const [users, setUsers] = useState([]);
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedUser, setSelectedUser] = useState(null);
  const [isEditing, setIsEditing] = useState(false);

  useEffect(() => {
    loadUsers();
  }, []);

  const loadUsers = () => {
    const registeredUsers = JSON.parse(localStorage.getItem('registeredUsers') || '{}');
    const defaultUsers = {
      admin: { username: 'admin', fullName: 'Administrador', email: 'admin@iot.com', role: 'administrator', createdAt: '2024-01-01T00:00:00Z', isActive: true },
      usuario: { username: 'usuario', fullName: 'Usuario Demo', email: 'usuario@iot.com', role: 'user', createdAt: '2024-01-01T00:00:00Z', isActive: true },
      tecnico: { username: 'tecnico', fullName: 'Técnico Demo', email: 'tecnico@iot.com', role: 'technician', createdAt: '2024-01-01T00:00:00Z', isActive: true }
    };
    
    const allUsers = { ...defaultUsers, ...registeredUsers };
    setUsers(Object.values(allUsers));
  };

  const filteredUsers = users.filter(user =>
    user.username.toLowerCase().includes(searchTerm.toLowerCase()) ||
    user.fullName.toLowerCase().includes(searchTerm.toLowerCase()) ||
    user.email.toLowerCase().includes(searchTerm.toLowerCase())
  );

  const toggleUserStatus = (username) => {
    const registeredUsers = JSON.parse(localStorage.getItem('registeredUsers') || '{}');
    if (registeredUsers[username]) {
      registeredUsers[username].isActive = !registeredUsers[username].isActive;
      localStorage.setItem('registeredUsers', JSON.stringify(registeredUsers));
      loadUsers();
    }
  };

  const deleteUser = (username) => {
    if (window.confirm(`¿Estás seguro de eliminar al usuario "${username}"?`)) {
      const registeredUsers = JSON.parse(localStorage.getItem('registeredUsers') || '{}');
      delete registeredUsers[username];
      localStorage.setItem('registeredUsers', JSON.stringify(registeredUsers));
      loadUsers();
      setSelectedUser(null);
    }
  };

  const getRoleDisplay = (role) => {
    const roles = {
      administrator: { label: 'Administrador', color: 'bg-red-100 text-red-800' },
      technician: { label: 'Técnico', color: 'bg-blue-100 text-blue-800' },
      user: { label: 'Usuario', color: 'bg-green-100 text-green-800' }
    };
    return roles[role] || { label: role, color: 'bg-gray-100 text-gray-800' };
  };

  return (
    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center p-4 z-50">
      <div className="bg-white rounded-2xl shadow-2xl w-full max-w-6xl max-h-[90vh] overflow-hidden">
        {/* Header */}
        <div className="bg-gradient-to-r from-blue-600 to-purple-600 text-white p-6">
          <div className="flex items-center justify-between">
            <div>
              <h2 className="text-2xl font-bold mb-2">👥 Gestión de Usuarios</h2>
              <p className="text-blue-100">Administrar cuentas del sistema IoT</p>
            </div>
            <button
              onClick={onClose}
              className="bg-white bg-opacity-20 hover:bg-opacity-30 text-white p-2 rounded-lg transition-all duration-200"
            >
              ✕
            </button>
          </div>
        </div>

        <div className="flex h-[calc(90vh-120px)]">
          {/* Users List */}
          <div className="w-1/2 p-6 border-r border-gray-200">
            <div className="mb-4">
              <input
                type="text"
                placeholder="Buscar usuarios..."
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              />
            </div>

            <div className="space-y-3 overflow-y-auto max-h-[calc(100%-60px)]">
              {filteredUsers.map((user) => {
                const roleInfo = getRoleDisplay(user.role);
                return (
                  <div
                    key={user.username}
                    onClick={() => setSelectedUser(user)}
                    className={`p-4 border rounded-lg cursor-pointer transition-all duration-200 ${
                      selectedUser?.username === user.username
                        ? 'border-blue-500 bg-blue-50'
                        : 'border-gray-200 hover:border-gray-300 hover:bg-gray-50'
                    }`}
                  >
                    <div className="flex items-center justify-between">
                      <div className="flex-1">
                        <div className="flex items-center mb-2">
                          <h3 className="font-semibold text-gray-800">{user.fullName}</h3>
                          <span className={`ml-2 px-2 py-1 rounded-full text-xs font-medium ${roleInfo.color}`}>
                            {roleInfo.label}
                          </span>
                        </div>
                        <p className="text-sm text-gray-600">@{user.username}</p>
                        <p className="text-sm text-gray-500">{user.email}</p>
                      </div>
                      <div className={`w-3 h-3 rounded-full ${user.isActive ? 'bg-green-400' : 'bg-red-400'}`}></div>
                    </div>
                  </div>
                );
              })}
            </div>
          </div>

          {/* User Details */}
          <div className="w-1/2 p-6">
            {selectedUser ? (
              <div className="space-y-6">
                <div className="text-center">
                  <div className="text-6xl mb-4">👤</div>
                  <h3 className="text-2xl font-bold text-gray-800">{selectedUser.fullName}</h3>
                  <p className="text-gray-600">@{selectedUser.username}</p>
                </div>

                <div className="space-y-4">
                  <div className="bg-gray-50 p-4 rounded-lg">
                    <h4 className="font-semibold text-gray-700 mb-3">Información Personal</h4>
                    <div className="space-y-2 text-sm">
                      <div className="flex justify-between">
                        <span className="text-gray-600">Email:</span>
                        <span className="font-medium">{selectedUser.email}</span>
                      </div>
                      <div className="flex justify-between">
                        <span className="text-gray-600">Rol:</span>
                        <span className={`px-2 py-1 rounded text-xs font-medium ${getRoleDisplay(selectedUser.role).color}`}>
                          {getRoleDisplay(selectedUser.role).label}
                        </span>
                      </div>
                      <div className="flex justify-between">
                        <span className="text-gray-600">Estado:</span>
                        <span className={`font-medium ${selectedUser.isActive ? 'text-green-600' : 'text-red-600'}`}>
                          {selectedUser.isActive ? 'Activo' : 'Inactivo'}
                        </span>
                      </div>
                      <div className="flex justify-between">
                        <span className="text-gray-600">Creado:</span>
                        <span className="font-medium">
                          {new Date(selectedUser.createdAt).toLocaleDateString('es-ES')}
                        </span>
                      </div>
                    </div>
                  </div>

                  <div className="space-y-3">
                    <button
                      onClick={() => toggleUserStatus(selectedUser.username)}
                      className={`w-full py-2 px-4 rounded-lg font-medium transition-all duration-200 ${
                        selectedUser.isActive
                          ? 'bg-yellow-500 hover:bg-yellow-600 text-white'
                          : 'bg-green-500 hover:bg-green-600 text-white'
                      }`}
                      disabled={['admin', 'usuario', 'tecnico'].includes(selectedUser.username)}
                    >
                      {selectedUser.isActive ? '🔒 Desactivar Usuario' : '🔓 Activar Usuario'}
                    </button>

                    <button
                      onClick={() => deleteUser(selectedUser.username)}
                      className="w-full bg-red-500 hover:bg-red-600 text-white py-2 px-4 rounded-lg font-medium transition-all duration-200"
                      disabled={['admin', 'usuario', 'tecnico'].includes(selectedUser.username)}
                    >
                      🗑️ Eliminar Usuario
                    </button>

                    {['admin', 'usuario', 'tecnico'].includes(selectedUser.username) && (
                      <p className="text-xs text-gray-500 text-center">
                        * Los usuarios del sistema no pueden ser modificados
                      </p>
                    )}
                  </div>
                </div>
              </div>
            ) : (
              <div className="flex items-center justify-center h-full text-gray-500">
                <div className="text-center">
                  <div className="text-6xl mb-4">👥</div>
                  <p>Selecciona un usuario para ver sus detalles</p>
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default UserManagement;