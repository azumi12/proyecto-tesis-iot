// Hooks personalizados para datos de Firebase
import { useState, useEffect } from 'react';
import { database, ref, onValue, off } from '../config/firebase';

// Hook para datos en tiempo real
export const useFirebaseData = () => {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [isConnected, setIsConnected] = useState(false);

  useEffect(() => {
    const hasEnv = Boolean(
      import.meta.env.VITE_FIREBASE_PROJECT_ID &&
      import.meta.env.VITE_FIREBASE_DATABASE_URL
    );

    if (!hasEnv || !database) {
      setError('Firebase no configurado. Falta VITE_FIREBASE_PROJECT_ID o VITE_FIREBASE_DATABASE_URL');
      setLoading(false);
      setIsConnected(false);
      return;
    }

    const dataRef = ref(database, '/sensores');

    const unsubscribe = onValue(
      dataRef,
      (snapshot) => {
        try {
          const value = snapshot.val();
          if (value) {
            // Convertir el objeto de registros a un array y encontrar el más reciente
            const records = Object.keys(value).map(key => ({ id: key, ...value[key] }));
            // Ordenar por timestamp numérico/ISO en orden descendente
            records.sort((a, b) => (b.timestamp ?? 0) - (a.timestamp ?? 0));
            // Tomar el primer elemento (el más reciente)
            const latestRecord = records[0];
            setData(latestRecord);
          } else {
            setData(null); // No hay datos
          }
          setLoading(false);
          setIsConnected(true);
          setError(null);
        } catch (err) {
          setError(err.message);
          setLoading(false);
          setIsConnected(false);
        }
      }
    );

    // Cleanup function
    return () => {
      // onValue devuelve una función para desuscribirse
      if (typeof unsubscribe === 'function') unsubscribe();
    };
  }, []);

  return { data, loading, error, isConnected };
};

// Hook para datos históricos
export const useFirebaseHistory = () => {
  const [historyData, setHistoryData] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const hasEnv = Boolean(
      import.meta.env.VITE_FIREBASE_PROJECT_ID &&
      import.meta.env.VITE_FIREBASE_DATABASE_URL
    );

    if (!hasEnv || !database) {
      setError('Firebase no configurado. Falta VITE_FIREBASE_PROJECT_ID o VITE_FIREBASE_DATABASE_URL');
      setLoading(false);
      return;
    }

    // Leer datos históricos desde la ruta por defecto
    const historyRef = ref(database, '/history');

    const unsubscribe = onValue(
      historyRef,
      (snapshot) => {
        try {
          const value = snapshot.val();
          if (value) {
            // Convertir objeto a array y ordenar por fecha/timestamp descendente
            const historyArray = Object.keys(value)
              .map(key => ({ id: key, ...value[key] }))
              .sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp));

            setHistoryData(historyArray);
          } else {
            setHistoryData([]);
          }
          setLoading(false);
          setError(null);
        } catch (err) {
          setError(err.message);
          setLoading(false);
        }
      },
      (error) => {
        setError(error.message);
        setLoading(false);
      }
    );

    // Cleanup function
    return () => {
      if (typeof unsubscribe === 'function') unsubscribe();
    };
  }, []);

  return { historyData, loading, error };
};

