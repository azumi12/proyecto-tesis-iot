package com.example.androiddashboard;

import android.os.AsyncTask;
import android.util.Log;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Cliente para conexión directa a PostgreSQL de Supabase
 * Maneja operaciones de base de datos para sensores y alertas
 */
public class PostgreSQLClient {
    private static final String TAG = "PostgreSQLClient";
    
    // Configuración de conexión a Supabase PostgreSQL
    private static final String DB_URL = "jdbc:postgresql://aws-1-us-east-2.pooler.supabase.com:6543/postgres";
    private static final String DB_USER = "postgres.imnbzmjzneppdhtahjvi";
    private static final String DB_PASSWORD = "[YOUR-PASSWORD]"; // Reemplazar con la contraseña real
    
    private static PostgreSQLClient instance;
    
    private PostgreSQLClient() {}
    
    public static synchronized PostgreSQLClient getInstance() {
        if (instance == null) {
            instance = new PostgreSQLClient();
        }
        return instance;
    }
    
    // Interfaces para callbacks
    public interface SensorDataCallback {
        void onSuccess(SensorData data);
        void onError(String error);
    }
    
    public interface AlertsCallback {
        void onSuccess(List<Alert> alerts);
        void onError(String error);
    }
    
    // Clases de datos
    public static class SensorData {
        public double temperature;
        public double humidity;
        public double gas;
        public String lastUpdate;
        public boolean isConnected;
        
        public SensorData(double temperature, double humidity, double gas, String lastUpdate, boolean isConnected) {
            this.temperature = temperature;
            this.humidity = humidity;
            this.gas = gas;
            this.lastUpdate = lastUpdate;
            this.isConnected = isConnected;
        }
    }
    
    public static class Alert {
        public int id;
        public String message;
        public String timestamp;
        public String type;
        
        public Alert(int id, String message, String timestamp, String type) {
            this.id = id;
            this.message = message;
            this.timestamp = timestamp;
            this.type = type;
        }
    }
    
    /**
     * Obtiene los datos más recientes de los sensores
     */
    public void getSensorData(SensorDataCallback callback) {
        new AsyncTask<Void, Void, SensorData>() {
            private String errorMessage = null;
            
            @Override
            protected SensorData doInBackground(Void... voids) {
                Connection connection = null;
                PreparedStatement statement = null;
                ResultSet resultSet = null;
                
                try {
                    // Cargar el driver JDBC
                    Class.forName("org.postgresql.Driver");
                    
                    // Establecer conexión
                    connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                    
                    // Consulta para obtener los datos más recientes de sensores
                    String query = "SELECT temperature, humidity, gas, created_at FROM sensor_readings ORDER BY created_at DESC LIMIT 1";
                    statement = connection.prepareStatement(query);
                    resultSet = statement.executeQuery();
                    
                    if (resultSet.next()) {
                        double temperature = resultSet.getDouble("temperature");
                        double humidity = resultSet.getDouble("humidity");
                        double gas = resultSet.getDouble("gas");
                        String lastUpdate = resultSet.getTimestamp("created_at").toString();
                        
                        return new SensorData(temperature, humidity, gas, lastUpdate, true);
                    } else {
                        // Si no hay datos, devolver valores por defecto
                        return new SensorData(0.0, 0.0, 0.0, "Sin datos", false);
                    }
                    
                } catch (Exception e) {
                    Log.e(TAG, "Error al obtener datos de sensores", e);
                    errorMessage = e.getMessage();
                    return null;
                } finally {
                    // Cerrar recursos
                    try {
                        if (resultSet != null) resultSet.close();
                        if (statement != null) statement.close();
                        if (connection != null) connection.close();
                    } catch (SQLException e) {
                        Log.e(TAG, "Error al cerrar conexión", e);
                    }
                }
            }
            
            @Override
            protected void onPostExecute(SensorData data) {
                if (data != null) {
                    callback.onSuccess(data);
                } else {
                    callback.onError(errorMessage != null ? errorMessage : "Error desconocido");
                }
            }
        }.execute();
    }
    
    /**
     * Obtiene las alertas recientes
     */
    public void getRecentAlerts(AlertsCallback callback) {
        new AsyncTask<Void, Void, List<Alert>>() {
            private String errorMessage = null;
            
            @Override
            protected List<Alert> doInBackground(Void... voids) {
                Connection connection = null;
                PreparedStatement statement = null;
                ResultSet resultSet = null;
                List<Alert> alerts = new ArrayList<>();
                
                try {
                    // Cargar el driver JDBC
                    Class.forName("org.postgresql.Driver");
                    
                    // Establecer conexión
                    connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                    
                    // Consulta para obtener las alertas recientes
                    String query = "SELECT id, message, created_at, alert_type FROM alerts ORDER BY created_at DESC LIMIT 10";
                    statement = connection.prepareStatement(query);
                    resultSet = statement.executeQuery();
                    
                    while (resultSet.next()) {
                        int id = resultSet.getInt("id");
                        String message = resultSet.getString("message");
                        String timestamp = resultSet.getTimestamp("created_at").toString();
                        String type = resultSet.getString("alert_type");
                        
                        alerts.add(new Alert(id, message, timestamp, type));
                    }
                    
                    // Si no hay alertas, crear algunas de ejemplo
                    if (alerts.isEmpty()) {
                        for (int i = 0; i < 10; i++) {
                            alerts.add(new Alert(i, "Item " + i, "Sin fecha", "info"));
                        }
                    }
                    
                    return alerts;
                    
                } catch (Exception e) {
                    Log.e(TAG, "Error al obtener alertas", e);
                    errorMessage = e.getMessage();
                    return null;
                } finally {
                    // Cerrar recursos
                    try {
                        if (resultSet != null) resultSet.close();
                        if (statement != null) statement.close();
                        if (connection != null) connection.close();
                    } catch (SQLException e) {
                        Log.e(TAG, "Error al cerrar conexión", e);
                    }
                }
            }
            
            @Override
            protected void onPostExecute(List<Alert> alerts) {
                if (alerts != null) {
                    callback.onSuccess(alerts);
                } else {
                    callback.onError(errorMessage != null ? errorMessage : "Error desconocido");
                }
            }
        }.execute();
    }
    
    /**
     * Inserta una nueva lectura de sensor
     */
    public void insertSensorReading(double temperature, double humidity, double gas) {
        new AsyncTask<Void, Void, Boolean>() {
            @Override
            protected Boolean doInBackground(Void... voids) {
                Connection connection = null;
                PreparedStatement statement = null;
                
                try {
                    Class.forName("org.postgresql.Driver");
                    connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                    
                    String query = "INSERT INTO sensor_readings (temperature, humidity, gas, created_at) VALUES (?, ?, ?, NOW())";
                    statement = connection.prepareStatement(query);
                    statement.setDouble(1, temperature);
                    statement.setDouble(2, humidity);
                    statement.setDouble(3, gas);
                    
                    int result = statement.executeUpdate();
                    return result > 0;
                    
                } catch (Exception e) {
                    Log.e(TAG, "Error al insertar lectura de sensor", e);
                    return false;
                } finally {
                    try {
                        if (statement != null) statement.close();
                        if (connection != null) connection.close();
                    } catch (SQLException e) {
                        Log.e(TAG, "Error al cerrar conexión", e);
                    }
                }
            }
        }.execute();
    }
}
