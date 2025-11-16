import React, { useState, useEffect } from 'react';
import { Suspense, lazy } from 'react';
const Login = lazy(() => import('./Login'));
const Header = lazy(() => import('./Header'));
const Sidebar = lazy(() => import('./Sidebar'));
const SensorDashboard = lazy(() => import('./SensorDashboard'));
const HistoryModule = lazy(() => import('./modules/HistoryModule'));
const AlertsModule = lazy(() => import('./modules/AlertsModule'));
const ReportsModule = lazy(() => import('./modules/ReportsModule'));
const SettingsModule = lazy(() => import('./modules/SettingsModule'));
const FloatingChat = lazy(() => import('./FloatingChat'));
import { authHelpers, dbHelpers } from '../lib/supabase';

const AuthWrapper = () => {
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const [currentUser, setCurrentUser] = useState('');
  const [userProfile, setUserProfile] = useState(null);
  const [isLoading, setIsLoading] = useState(true);
  const [activeModule, setActiveModule] = useState('dashboard');

  useEffect(() => {
    // Check if user is already logged in
    const checkAuth = async () => {
      try {
        const { data: { session } } = await authHelpers.getSession();
        
        if (session && session.user) {
          setIsAuthenticated(true);
          setCurrentUser(session.user.email);
          
          // Get user profile from database
          const { data: profile, error } = await dbHelpers.getUserProfile(session.user.id);
          if (!error && profile) {
            setUserProfile(profile);
          }
        }
      } catch (error) {
        console.error('Error checking auth:', error);
      } finally {
        setIsLoading(false);
      }
    };

    checkAuth();

    // Listen to auth changes
    const { data: { subscription } } = authHelpers.onAuthStateChange(async (event, session) => {
      if (event === 'SIGNED_IN' && session) {
        setIsAuthenticated(true);
        setCurrentUser(session.user.email);
        
        // Get user profile
        const { data: profile } = await dbHelpers.getUserProfile(session.user.id);
        if (profile) {
          setUserProfile(profile);
        }
      } else if (event === 'SIGNED_OUT') {
        setIsAuthenticated(false);
        setCurrentUser('');
        setUserProfile(null);
        setActiveModule('dashboard');
      }
    });

    // Cleanup subscription on unmount
    return () => {
      subscription?.unsubscribe();
    };
  }, []);

  const handleLogin = (userEmail, profile) => {
    setIsAuthenticated(true);
    setCurrentUser(userEmail);
    setUserProfile(profile);
  };

  const handleLogout = async () => {
    try {
      await authHelpers.signOut();
      // Immediately clear state to ensure UI updates even if listener is delayed
      setIsAuthenticated(false);
      setCurrentUser('');
      setUserProfile(null);
      setActiveModule('dashboard');
    } catch (error) {
      console.error('Error signing out:', error);
      // Fallback: clear state manually
      setIsAuthenticated(false);
      setCurrentUser('');
      setUserProfile(null);
      setActiveModule('dashboard');
    }
  };

  const renderActiveModule = () => {
    switch (activeModule) {
      case 'dashboard':
        return <SensorDashboard />;
      case 'history':
        return <HistoryModule />;
      case 'alerts':
        return <AlertsModule />;
      case 'reports':
        return <ReportsModule />;
      case 'settings':
        return <SettingsModule />;
      default:
        return <SensorDashboard />;
    }
  };

  if (isLoading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-blue-600 to-purple-600 flex items-center justify-center">
        <div className="bg-white rounded-xl p-8 shadow-2xl text-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto mb-4"></div>
          <p className="text-gray-600">Cargando sistema...</p>
        </div>
      </div>
    );
  }

  if (!isAuthenticated) {
    return (
      <Suspense fallback={
        <div className="min-h-screen bg-gradient-to-br from-blue-600 to-purple-600 flex items-center justify-center">
          <div className="bg-white rounded-xl p-8 shadow-2xl text-center">
            <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto mb-4"></div>
            <p className="text-gray-600">Cargando login...</p>
          </div>
        </div>
      }>
        <Login onLogin={handleLogin} />
      </Suspense>
    );
  }

  return (
    <Suspense fallback={
      <div className="min-h-screen bg-gradient-to-br from-blue-600 to-purple-600 flex items-center justify-center">
        <div className="bg-white rounded-xl p-8 shadow-2xl text-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto mb-4"></div>
          <p className="text-gray-600">Cargando interfaz...</p>
        </div>
      </div>
    }>
      <div className="min-h-screen bg-gradient-to-br from-gray-50 to-blue-50 flex flex-col">
        <Header user={currentUser} onLogout={handleLogout} />
        <div className="flex flex-1">
          <Sidebar activeModule={activeModule} onModuleChange={setActiveModule} />
          <main className="flex-1 p-6 overflow-auto">
            <Suspense fallback={<div className="text-gray-500">Cargando módulo...</div>}>
              {renderActiveModule()}
            </Suspense>
            <Suspense fallback={null}>
              <FloatingChat />
            </Suspense>
          </main>
        </div>
      </div>
    </Suspense>
  );
};

export default AuthWrapper;