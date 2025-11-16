// Configuración e inicialización de Firebase
import { initializeApp } from 'firebase/app';
import { getDatabase, ref, onValue, off } from 'firebase/database';

// Configuración Firebase proporcionada por el usuario
const firebaseConfig = {
  apiKey: import.meta.env.VITE_FIREBASE_API_KEY,
  authDomain: import.meta.env.VITE_FIREBASE_AUTH_DOMAIN,
  databaseURL: import.meta.env.VITE_FIREBASE_DATABASE_URL,
  projectId: import.meta.env.VITE_FIREBASE_PROJECT_ID,
  storageBucket: import.meta.env.VITE_FIREBASE_STORAGE_BUCKET,
  messagingSenderId: import.meta.env.VITE_FIREBASE_MESSAGING_SENDER_ID,
  appId: import.meta.env.VITE_FIREBASE_APP_ID,
  measurementId: import.meta.env.VITE_FIREBASE_MEASUREMENT_ID
};

// Inicializar Firebase de forma segura
let app = null;
try {
  // initializeApp puede lanzar si faltan campos críticos (p.ej., projectId)
  app = initializeApp(firebaseConfig);
} catch (e) {
  console.warn('Firebase no inicializado: revisa variables VITE_FIREBASE_*', e?.message);
}

// Obtener referencia a la base de datos solo si hay app y databaseURL
let database = null;
try {
  if (app && firebaseConfig.databaseURL) {
    database = getDatabase(app, firebaseConfig.databaseURL);
  }
} catch (e) {
  console.warn('Realtime Database no configurada: falta VITE_FIREBASE_DATABASE_URL o configuración válida', e?.message);
}

// Exportar funciones y referencias necesarias
export { database, ref, onValue, off };
export default app;

