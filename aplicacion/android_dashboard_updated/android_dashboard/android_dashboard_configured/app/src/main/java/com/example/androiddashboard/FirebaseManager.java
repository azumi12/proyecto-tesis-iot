package com.example.androiddashboard;

import android.util.Log;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class FirebaseManager {
    private static final String TAG = "FirebaseManager";
    private static FirebaseManager instance;
    private DatabaseReference databaseReference;
    private SensorDataListener sensorDataListener;
    private ValueEventListener currentListener;
    
    // Interface para callbacks de datos de sensores
    public interface SensorDataListener {
        void onTemperatureUpdate(double temperature);
        void onHumidityUpdate(double humidity);
        void onGasUpdate(double gas);
        void onConnectionStatusChanged(boolean isConnected);
        void onError(String error);
    }
    
    // Clase para representar datos de sensores
    public static class SensorData {
        public double temperature;
        public double humidity;
        public double gas;
        // Campos en español para compatibilidad con Firebase
        public double temperatura;
        public double humedad;
        public long timestamp;
        public String deviceId;
        
        public SensorData() {
            // Constructor vacío requerido por Firebase
        }
        
        public SensorData(double temperature, double humidity, double gas, long timestamp, String deviceId) {
            this.temperature = temperature;
            this.humidity = humidity;
            this.gas = gas;
            this.temperatura = temperature;
            this.humedad = humidity;
            this.timestamp = timestamp;
            this.deviceId = deviceId;
        }
    }
    
    private FirebaseManager() {
        try {
            // Inicializar Firebase Database
            FirebaseDatabase database = FirebaseDatabase.getInstance();
            databaseReference = database.getReference();
            
            Log.d(TAG, "FirebaseManager initialized successfully");
            Log.d(TAG, "Database URL: " + database.getReference().toString());
        } catch (Exception e) {
            Log.e(TAG, "Error initializing FirebaseManager", e);
        }
    }
    
    public static synchronized FirebaseManager getInstance() {
        if (instance == null) {
            instance = new FirebaseManager();
        }
        return instance;
    }
    
    public void setSensorDataListener(SensorDataListener listener) {
        this.sensorDataListener = listener;
        Log.d(TAG, "SensorDataListener set");
    }
    
    public void startListeningToSensorData() {
        Log.d(TAG, "Starting to listen to sensor data...");
        
        // Escuchar cambios en tiempo real en el nodo "sensores" (en español)
        DatabaseReference sensorsRef = databaseReference.child("sensores");
        
        Log.d(TAG, "Listening to path: " + sensorsRef.toString());
        
        currentListener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                Log.d(TAG, "onDataChange called");
                Log.d(TAG, "Data exists: " + dataSnapshot.exists());
                
                try {
                    if (dataSnapshot.exists()) {
                        // Iterar sobre todos los hijos (cada sensor tiene un ID único)
                        boolean dataFound = false;
                        
                        for (DataSnapshot sensorSnapshot : dataSnapshot.getChildren()) {
                            Log.d(TAG, "Processing sensor: " + sensorSnapshot.getKey());
                            
                            // Intentar leer campos en español primero
                            Double temperatura = sensorSnapshot.child("temperatura").getValue(Double.class);
                            Double humedad = sensorSnapshot.child("humedad").getValue(Double.class);
                            Object gasValue = sensorSnapshot.child("gas").getValue();
                            
                            // Convertir gas a Double (puede venir como Long o Double)
                            Double gas = null;
                            if (gasValue instanceof Long) {
                                gas = ((Long) gasValue).doubleValue();
                            } else if (gasValue instanceof Double) {
                                gas = (Double) gasValue;
                            } else if (gasValue instanceof Integer) {
                                gas = ((Integer) gasValue).doubleValue();
                            }
                            
                            Log.d(TAG, "Temperatura: " + temperatura);
                            Log.d(TAG, "Humedad: " + humedad);
                            Log.d(TAG, "Gas: " + gas);
                            
                            if (temperatura != null && humedad != null && sensorDataListener != null) {
                                sensorDataListener.onTemperatureUpdate(temperatura);
                                sensorDataListener.onHumidityUpdate(humedad);
                                
                                if (gas != null) {
                                    sensorDataListener.onGasUpdate(gas);
                                } else {
                                    // Si no hay gas, poner 0
                                    sensorDataListener.onGasUpdate(0);
                                }
                                
                                sensorDataListener.onConnectionStatusChanged(true);
                                dataFound = true;
                                
                                Log.d(TAG, "Sensor data updated successfully");
                                
                                // Solo procesar el primer sensor encontrado
                                break;
                            }
                        }
                        
                        if (!dataFound) {
                            Log.w(TAG, "No valid sensor data found");
                            if (sensorDataListener != null) {
                                sensorDataListener.onError("No se encontraron datos válidos de sensores");
                            }
                        }
                    } else {
                        Log.w(TAG, "No sensor data found in Firebase");
                        if (sensorDataListener != null) {
                            sensorDataListener.onConnectionStatusChanged(false);
                            sensorDataListener.onError("No hay datos en Firebase. Verifica que el nodo 'sensores' exista.");
                        }
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error parsing sensor data", e);
                    e.printStackTrace();
                    if (sensorDataListener != null) {
                        sensorDataListener.onError("Error al procesar datos: " + e.getMessage());
                    }
                }
            }
            
            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e(TAG, "Firebase listener cancelled");
                Log.e(TAG, "Error code: " + databaseError.getCode());
                Log.e(TAG, "Error message: " + databaseError.getMessage());
                Log.e(TAG, "Error details: " + databaseError.getDetails());
                
                if (sensorDataListener != null) {
                    sensorDataListener.onConnectionStatusChanged(false);
                    sensorDataListener.onError("Error de conexión: " + databaseError.getMessage());
                }
            }
        };
        
        sensorsRef.addValueEventListener(currentListener);
        Log.d(TAG, "Listener attached to sensores reference");
    }
    
    public void stopListeningToSensorData() {
        if (databaseReference != null && currentListener != null) {
            databaseReference.child("sensores").removeEventListener(currentListener);
            Log.d(TAG, "Listener removed");
        }
    }
    
    // Método para obtener historial de datos
    public void getHistoricalData(int limitToLast, HistoricalDataCallback callback) {
        DatabaseReference historyRef = databaseReference.child("history");
        
        historyRef.orderByChild("timestamp").limitToLast(limitToLast).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                try {
                    java.util.List<SensorData> historicalData = new java.util.ArrayList<>();
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        SensorData data = snapshot.getValue(SensorData.class);
                        if (data != null) {
                            historicalData.add(data);
                        }
                    }
                    callback.onHistoricalDataReceived(historicalData);
                } catch (Exception e) {
                    Log.e(TAG, "Error getting historical data", e);
                    callback.onError("Error al obtener datos históricos: " + e.getMessage());
                }
            }
            
            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e(TAG, "Historical data query cancelled", databaseError.toException());
                callback.onError("Error de conexión: " + databaseError.getMessage());
            }
        });
    }
    
    // Interface para callbacks de datos históricos
    public interface HistoricalDataCallback {
        void onHistoricalDataReceived(java.util.List<SensorData> data);
        void onError(String error);
    }
    
    // Método para obtener alertas
    public void getAlerts(AlertsCallback callback) {
        DatabaseReference alertsRef = databaseReference.child("alerts");
        
        alertsRef.orderByChild("timestamp").limitToLast(50).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                try {
                    java.util.List<Alert> alerts = new java.util.ArrayList<>();
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        Alert alert = snapshot.getValue(Alert.class);
                        if (alert != null) {
                            alerts.add(alert);
                        }
                    }
                    callback.onAlertsReceived(alerts);
                } catch (Exception e) {
                    Log.e(TAG, "Error getting alerts", e);
                    callback.onError("Error al obtener alertas: " + e.getMessage());
                }
            }
            
            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e(TAG, "Alerts query cancelled", databaseError.toException());
                callback.onError("Error de conexión: " + databaseError.getMessage());
            }
        });
    }
    
    // Clase para representar alertas
    public static class Alert {
        public String id;
        public String type;
        public String message;
        public String severity;
        public long timestamp;
        public boolean resolved;
        
        public Alert() {
            // Constructor vacío requerido por Firebase
        }
        
        public Alert(String id, String type, String message, String severity, long timestamp, boolean resolved) {
            this.id = id;
            this.type = type;
            this.message = message;
            this.severity = severity;
            this.timestamp = timestamp;
            this.resolved = resolved;
        }
    }
    
    // Interface para callbacks de alertas
    public interface AlertsCallback {
        void onAlertsReceived(java.util.List<Alert> alerts);
        void onError(String error);
    }
    
    // Método para generar reportes
    public void generateReport(String reportType, long startDate, long endDate, ReportCallback callback) {
        DatabaseReference historyRef = databaseReference.child("history");
        
        historyRef.orderByChild("timestamp").startAt(startDate).endAt(endDate).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                try {
                    java.util.List<SensorData> reportData = new java.util.ArrayList<>();
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        SensorData data = snapshot.getValue(SensorData.class);
                        if (data != null) {
                            reportData.add(data);
                        }
                    }
                    
                    // Generar estadísticas del reporte
                    ReportSummary summary = generateReportSummary(reportData, reportType);
                    callback.onReportGenerated(summary, reportData);
                } catch (Exception e) {
                    Log.e(TAG, "Error generating report", e);
                    callback.onError("Error al generar reporte: " + e.getMessage());
                }
            }
            
            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e(TAG, "Report query cancelled", databaseError.toException());
                callback.onError("Error de conexión: " + databaseError.getMessage());
            }
        });
    }
    
    private ReportSummary generateReportSummary(java.util.List<SensorData> data, String reportType) {
        if (data.isEmpty()) {
            return new ReportSummary(0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
        }
        
        double tempSum = 0, humSum = 0, gasSum = 0;
        double tempMin = Double.MAX_VALUE, tempMax = Double.MIN_VALUE;
        double humMin = Double.MAX_VALUE, humMax = Double.MIN_VALUE;
        double gasMin = Double.MAX_VALUE, gasMax = Double.MIN_VALUE;
        
        for (SensorData item : data) {
            double temp = item.temperature != 0 ? item.temperature : item.temperatura;
            double hum = item.humidity != 0 ? item.humidity : item.humedad;
            
            tempSum += temp;
            humSum += hum;
            gasSum += item.gas;
            
            tempMin = Math.min(tempMin, temp);
            tempMax = Math.max(tempMax, temp);
            humMin = Math.min(humMin, hum);
            humMax = Math.max(humMax, hum);
            gasMin = Math.min(gasMin, item.gas);
            gasMax = Math.max(gasMax, item.gas);
        }
        
        double tempAvg = tempSum / data.size();
        double humAvg = humSum / data.size();
        double gasAvg = gasSum / data.size();
        
        return new ReportSummary(tempAvg, humAvg, gasAvg, tempMin, tempMax, humMin, humMax, gasMin, gasMax, data.size());
    }
    
    // Clase para resumen de reportes
    public static class ReportSummary {
        public double avgTemperature;
        public double avgHumidity;
        public double avgGas;
        public double minTemperature;
        public double maxTemperature;
        public double minHumidity;
        public double maxHumidity;
        public double minGas;
        public double maxGas;
        public int totalReadings;
        
        public ReportSummary(double avgTemp, double avgHum, double avgGas, double minTemp, double maxTemp, 
                           double minHum, double maxHum, double minGas, double maxGas, int total) {
            this.avgTemperature = avgTemp;
            this.avgHumidity = avgHum;
            this.avgGas = avgGas;
            this.minTemperature = minTemp;
            this.maxTemperature = maxTemp;
            this.minHumidity = minHum;
            this.maxHumidity = maxHum;
            this.minGas = minGas;
            this.maxGas = maxGas;
            this.totalReadings = total;
        }
    }
    
    // Interface para callbacks de reportes
    public interface ReportCallback {
        void onReportGenerated(ReportSummary summary, java.util.List<SensorData> data);
        void onError(String error);
    }
}

