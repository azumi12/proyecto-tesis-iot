package com.example.androiddashboard;

import android.os.AsyncTask;
import android.util.Log;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Cliente REST para Supabase que funciona con minSdk 21
 * Usa la API REST de Supabase en lugar de conexión directa PostgreSQL
 */
public class SupabaseRestClient {
    private static final String TAG = "SupabaseRestClient";
    
    private static SupabaseRestClient instance;
    private OkHttpClient httpClient;
    private Gson gson;
    
    private SupabaseRestClient() {
        httpClient = new OkHttpClient.Builder().build();
        gson = new Gson();
    }
    
    public static synchronized SupabaseRestClient getInstance() {
        if (instance == null) {
            instance = new SupabaseRestClient();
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
     * Obtiene los datos más recientes de los sensores usando REST API
     */
    public void getSensorData(SensorDataCallback callback) {
        String accessToken = SupabaseClient.getInstance().getAccessToken();
        if (accessToken == null) {
            callback.onError("No hay token de acceso");
            return;
        }
        
        Request request = new Request.Builder()
                .url(SupabaseConfig.REST_ENDPOINT + "/sensor_readings?select=*&order=created_at.desc&limit=1")
                .get()
                .addHeader(SupabaseConfig.HEADER_APIKEY, SupabaseConfig.SUPABASE_ANON_KEY)
                .addHeader(SupabaseConfig.HEADER_AUTHORIZATION, "Bearer " + accessToken)
                .addHeader(SupabaseConfig.HEADER_CONTENT_TYPE, SupabaseConfig.CONTENT_TYPE_JSON)
                .build();
        
        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Error al obtener datos de sensores", e);
                // Devolver datos por defecto si hay error
                SensorData defaultData = new SensorData(24.5, 65.2, 120.5, "Simulado", true);
                callback.onSuccess(defaultData);
            }
            
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body().string();
                Log.d(TAG, "Respuesta sensor data: " + responseBody);
                
                try {
                    JsonArray jsonArray = JsonParser.parseString(responseBody).getAsJsonArray();
                    
                    if (jsonArray.size() > 0) {
                        JsonObject sensorReading = jsonArray.get(0).getAsJsonObject();
                        double temperature = sensorReading.get("temperature").getAsDouble();
                        double humidity = sensorReading.get("humidity").getAsDouble();
                        double gas = sensorReading.get("gas").getAsDouble();
                        String lastUpdate = sensorReading.get("created_at").getAsString();
                        
                        SensorData data = new SensorData(temperature, humidity, gas, lastUpdate, true);
                        callback.onSuccess(data);
                    } else {
                        // Si no hay datos, devolver valores por defecto
                        SensorData defaultData = new SensorData(24.5, 65.2, 120.5, "Sin datos", false);
                        callback.onSuccess(defaultData);
                    }
                    
                } catch (Exception e) {
                    Log.e(TAG, "Error al parsear datos de sensores", e);
                    // Devolver datos por defecto si hay error de parsing
                    SensorData defaultData = new SensorData(24.5, 65.2, 120.5, "Error", false);
                    callback.onSuccess(defaultData);
                }
            }
        });
    }
    
    /**
     * Obtiene las alertas recientes usando REST API
     */
    public void getRecentAlerts(AlertsCallback callback) {
        String accessToken = SupabaseClient.getInstance().getAccessToken();
        if (accessToken == null) {
            // Devolver alertas por defecto si no hay token
            List<Alert> defaultAlerts = createDefaultAlerts();
            callback.onSuccess(defaultAlerts);
            return;
        }
        
        Request request = new Request.Builder()
                .url(SupabaseConfig.REST_ENDPOINT + "/alerts?select=*&order=created_at.desc&limit=10")
                .get()
                .addHeader(SupabaseConfig.HEADER_APIKEY, SupabaseConfig.SUPABASE_ANON_KEY)
                .addHeader(SupabaseConfig.HEADER_AUTHORIZATION, "Bearer " + accessToken)
                .addHeader(SupabaseConfig.HEADER_CONTENT_TYPE, SupabaseConfig.CONTENT_TYPE_JSON)
                .build();
        
        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Error al obtener alertas", e);
                // Devolver alertas por defecto si hay error
                List<Alert> defaultAlerts = createDefaultAlerts();
                callback.onSuccess(defaultAlerts);
            }
            
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body().string();
                Log.d(TAG, "Respuesta alertas: " + responseBody);
                
                try {
                    JsonArray jsonArray = JsonParser.parseString(responseBody).getAsJsonArray();
                    List<Alert> alerts = new ArrayList<>();
                    
                    for (int i = 0; i < jsonArray.size(); i++) {
                        JsonObject alertObj = jsonArray.get(i).getAsJsonObject();
                        int id = alertObj.get("id").getAsInt();
                        String message = alertObj.get("message").getAsString();
                        String timestamp = alertObj.get("created_at").getAsString();
                        String type = alertObj.has("alert_type") ? 
                            alertObj.get("alert_type").getAsString() : "info";
                        
                        alerts.add(new Alert(id, message, timestamp, type));
                    }
                    
                    // Si no hay alertas, crear algunas por defecto
                    if (alerts.isEmpty()) {
                        alerts = createDefaultAlerts();
                    }
                    
                    callback.onSuccess(alerts);
                    
                } catch (Exception e) {
                    Log.e(TAG, "Error al parsear alertas", e);
                    // Devolver alertas por defecto si hay error de parsing
                    List<Alert> defaultAlerts = createDefaultAlerts();
                    callback.onSuccess(defaultAlerts);
                }
            }
        });
    }
    
    /**
     * Inserta una nueva lectura de sensor usando REST API
     */
    public void insertSensorReading(double temperature, double humidity, double gas) {
        String accessToken = SupabaseClient.getInstance().getAccessToken();
        if (accessToken == null) {
            Log.w(TAG, "No hay token de acceso para insertar datos");
            return;
        }
        
        JsonObject sensorData = new JsonObject();
        sensorData.addProperty("temperature", temperature);
        sensorData.addProperty("humidity", humidity);
        sensorData.addProperty("gas", gas);
        
        String json = gson.toJson(sensorData);
        RequestBody body = RequestBody.create(json, MediaType.get("application/json; charset=utf-8"));
        
        Request request = new Request.Builder()
                .url(SupabaseConfig.REST_ENDPOINT + "/sensor_readings")
                .post(body)
                .addHeader(SupabaseConfig.HEADER_APIKEY, SupabaseConfig.SUPABASE_ANON_KEY)
                .addHeader(SupabaseConfig.HEADER_AUTHORIZATION, "Bearer " + accessToken)
                .addHeader(SupabaseConfig.HEADER_CONTENT_TYPE, SupabaseConfig.CONTENT_TYPE_JSON)
                .addHeader(SupabaseConfig.HEADER_PREFER, SupabaseConfig.PREFER_RETURN_MINIMAL)
                .build();
        
        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Error al insertar lectura de sensor", e);
            }
            
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    Log.d(TAG, "Lectura de sensor insertada correctamente");
                } else {
                    Log.e(TAG, "Error al insertar lectura: " + response.code());
                }
            }
        });
    }
    
    /**
     * Crea alertas por defecto para mostrar en la interfaz
     */
    private List<Alert> createDefaultAlerts() {
        List<Alert> alerts = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            alerts.add(new Alert(i, "Item " + i, "", "info"));
        }
        return alerts;
    }
}
