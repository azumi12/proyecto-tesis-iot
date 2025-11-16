import React, { useState } from 'react';
import { authHelpers, dbHelpers } from '../lib/supabase';

const Login = ({ onLogin }) => {
  const [credentials, setCredentials] = useState({
    email: '',
    password: ''
  });
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState('');
  const [showRegister, setShowRegister] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setIsLoading(true);
    setError('');

    try {
      // Try to sign in with Supabase
      const { data, error: authError } = await authHelpers.signIn(credentials.email, credentials.password);
      
      if (authError) {
        // Check for specific error types
        if (authError.message.includes('Invalid login credentials')) {
          setError('Email o contraseña incorrectos');
        } else if (authError.message.includes('Email not confirmed')) {
          setError('Por favor confirma tu email antes de iniciar sesión');
        } else {
          setError('Error al iniciar sesión: ' + authError.message);
        }
      } else if (data.user) {
        // Get user profile
        const { data: profile } = await dbHelpers.getUserProfile(data.user.id);
        onLogin(data.user.email, profile);
      }
    } catch (error) {
      console.error('Login error:', error);
      setError('Error de conexión. Intenta nuevamente.');
    }

    setIsLoading(false);
  };

  const handleChange = (e) => {
    setCredentials({
      ...credentials,
      [e.target.name]: e.target.value
    });
    setError('');
  };

  if (showRegister) {
    const Register = React.lazy(() => import('./Register'));
    return (
      <React.Suspense fallback={<div>Cargando...</div>}>
        <Register 
          onRegister={(userEmail) => {
            setShowRegister(false);
            // Auto-fill login form with new user
            setCredentials({ ...credentials, email: userEmail });
          }}
          onBackToLogin={() => setShowRegister(false)}
        />
      </React.Suspense>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-600 via-purple-600 to-indigo-800 flex items-center justify-center p-4">
      <div className="bg-white rounded-2xl shadow-2xl p-8 w-full max-w-md">
        {/* Header */}
        <div className="text-center mb-8">
          <div className="text-6xl mb-4">🌡️</div>
          <h1 className="text-3xl font-bold text-gray-800 mb-2">Monitor IoT</h1>
          <p className="text-gray-600">Acceso al sistema de sensores</p>
        </div>

        {/* Login Form */}
        <form onSubmit={handleSubmit} className="space-y-6">
          <div>
            <label htmlFor="email" className="block text-sm font-medium text-gray-700 mb-2">
              Email
            </label>
            <input
              type="email"
              id="email"
              name="email"
              value={credentials.email}
              onChange={handleChange}
              className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all duration-200"
              placeholder="Ingresa tu email"
              required
            />
          </div>

          <div>
            <label htmlFor="password" className="block text-sm font-medium text-gray-700 mb-2">
              Contraseña
            </label>
            <input
              type="password"
              id="password"
              name="password"
              value={credentials.password}
              onChange={handleChange}
              className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all duration-200"
              placeholder="Ingresa tu contraseña"
              required
            />
          </div>

          {error && (
            <div className="bg-red-50 border border-red-200 rounded-lg p-3 flex items-center">
              <span className="text-red-500 mr-2">❌</span>
              <span className="text-red-700 text-sm">{error}</span>
            </div>
          )}

          <div className="space-y-3">
            <button
              type="submit"
              disabled={isLoading}
              className="w-full bg-gradient-to-r from-blue-600 to-purple-600 text-white py-3 px-4 rounded-lg font-medium hover:from-blue-700 hover:to-purple-700 focus:ring-2 focus:ring-blue-500 focus:ring-offset-2 transition-all duration-200 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              {isLoading ? (
                <div className="flex items-center justify-center">
                  <div className="animate-spin rounded-full h-5 w-5 border-b-2 border-white mr-2"></div>
                  Iniciando sesión...
                </div>
              ) : (
                'Iniciar Sesión'
              )}
            </button>

            <button
              type="button"
              onClick={() => setShowRegister(true)}
              className="w-full bg-green-500 hover:bg-green-600 text-white py-3 px-4 rounded-lg font-medium transition-all duration-200"
            >
              👤 Registrar Nuevo Usuario
            </button>
          </div>
        </form>

        {/* Demo Credentials */}
        <div className="mt-8 p-4 bg-gray-50 rounded-lg">
          <h3 className="text-sm font-semibold text-gray-700 mb-3">Para probar, registra un usuario nuevo:</h3>
          <div className="space-y-2 text-xs text-gray-600">
            <div className="flex justify-between">
              <span className="font-medium">Email:</span>
              <span>tu@email.com</span>
            </div>
            <div className="flex justify-between">
              <span className="font-medium">Contraseña:</span>
              <span>mínimo 6 caracteres</span>
            </div>
          </div>
          <p className="text-xs text-gray-500 mt-2">
            Los usuarios ahora se almacenan en Supabase
          </p>
        </div>

        {/* Footer */}
        <div className="mt-6 text-center text-xs text-gray-500">
          Sistema de Monitoreo ESP32 v1.0
        </div>
      </div>
    </div>
  );
};

export default Login;