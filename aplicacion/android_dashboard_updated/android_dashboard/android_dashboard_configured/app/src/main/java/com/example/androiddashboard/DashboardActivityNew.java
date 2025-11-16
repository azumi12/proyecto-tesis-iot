package com.example.androiddashboard;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DashboardActivityNew extends AppCompatActivity {
    
    private TextView statusText;
    private TextView lastUpdateText;
    private TextView temperatureValue;
    private TextView humidityValue;
    private TextView gasValue;
    private Button logoutButton;
    private RecyclerView alertsRecyclerView;
    private AlertsAdapter alertsAdapter;
    
    private SupabaseClient supabaseClient;
    private SessionManager sessionManager;
    private SupabaseRestClient supabaseRestClient;
    private Handler updateHandler;
    private Runnable updateRunnable;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard_new);
        
        initializeViews();
        setupClickListeners();
        
        supabaseClient = SupabaseClient.getInstance();
        sessionManager = new SessionManager(this);
        supabaseRestClient = SupabaseRestClient.getInstance();
        
        // Verificar si hay sesión activa
        if (!sessionManager.isLoggedIn()) {
            navigateToLogin();
            return;
        }
        
        setupRecyclerView();
        startDataUpdates();
    }
    
    private void initializeViews() {
        statusText = findViewById(R.id.statusText);
        lastUpdateText = findViewById(R.id.lastUpdateText);
        temperatureValue = findViewById(R.id.temperatureValue);
        humidityValue = findViewById(R.id.humidityValue);
        gasValue = findViewById(R.id.gasValue);
        logoutButton = findViewById(R.id.logoutButton);
        alertsRecyclerView = findViewById(R.id.alertsRecyclerView);
        
        // Valores iniciales
        temperatureValue.setText("--°C");
        humidityValue.setText("--%");
        gasValue.setText("-- ppm");
        statusText.setText("Conectando...");
        lastUpdateText.setText("Actualizado: --");
    }
    
    private void setupClickListeners() {
        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performLogout();
            }
        });
    }
    
    private void setupRecyclerView() {
        List<SupabaseRestClient.Alert> initialAlerts = new ArrayList<>();
        // Crear alertas de ejemplo iniciales
        for (int i = 0; i < 10; i++) {
            initialAlerts.add(new SupabaseRestClient.Alert(i, "Item " + i, "", "info"));
        }
        
        alertsAdapter = new AlertsAdapter(initialAlerts);
        alertsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        alertsRecyclerView.setAdapter(alertsAdapter);
    }
    
    private void startDataUpdates() {
        updateHandler = new Handler();
        updateRunnable = new Runnable() {
            @Override
            public void run() {
                updateSensorData();
                updateAlerts();
                // Actualizar cada 30 segundos
                updateHandler.postDelayed(this, 30000);
            }
        };
        
        // Ejecutar inmediatamente y luego cada 30 segundos
        updateHandler.post(updateRunnable);
    }
    
    private void updateSensorData() {
        supabaseRestClient.getSensorData(new SupabaseRestClient.SensorDataCallback() {
            @Override
            public void onSuccess(SupabaseRestClient.SensorData data) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        // Actualizar valores de sensores
                        temperatureValue.setText(String.format(Locale.getDefault(), "%.1f°C", data.temperature));
                        humidityValue.setText(String.format(Locale.getDefault(), "%.1f%%", data.humidity));
                        gasValue.setText(String.format(Locale.getDefault(), "%.0f ppm", data.gas));
                        
                        // Actualizar estado
                        if (data.isConnected) {
                            statusText.setText("Conectado");
                        } else {
                            statusText.setText("Sin datos");
                        }
                        
                        // Actualizar timestamp
                        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
                        lastUpdateText.setText("Actualizado: " + sdf.format(new Date()));
                    }
                });
            }
            
            @Override
            public void onError(String error) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        statusText.setText("Error de conexión");
                        // Mostrar valores por defecto si hay error
                        temperatureValue.setText("24.5°C");
                        humidityValue.setText("65%");
                        gasValue.setText("120 ppm");
                        
                        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
                        lastUpdateText.setText("Actualizado: " + sdf.format(new Date()));
                    }
                });
            }
        });
    }
    
    private void updateAlerts() {
        supabaseRestClient.getRecentAlerts(new SupabaseRestClient.AlertsCallback() {
            @Override
            public void onSuccess(List<SupabaseRestClient.Alert> alerts) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        alertsAdapter.updateAlerts(alerts);
                    }
                });
            }
            
            @Override
            public void onError(String error) {
                // Mantener las alertas actuales si hay error
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        // Crear alertas de ejemplo si hay error
                        List<SupabaseRestClient.Alert> defaultAlerts = new ArrayList<>();
                        for (int i = 0; i < 10; i++) {
                            defaultAlerts.add(new SupabaseRestClient.Alert(i, "Item " + i, "", "info"));
                        }
                        alertsAdapter.updateAlerts(defaultAlerts);
                    }
                });
            }
        });
    }
    
    private void performLogout() {
        // Detener actualizaciones
        if (updateHandler != null && updateRunnable != null) {
            updateHandler.removeCallbacks(updateRunnable);
        }
        
        // Cerrar sesión usando SessionManager
        sessionManager.logout();
        
        Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
        navigateToLogin();
    }
    
    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Detener actualizaciones al destruir la actividad
        if (updateHandler != null && updateRunnable != null) {
            updateHandler.removeCallbacks(updateRunnable);
        }
    }
    
    @Override
    public void onBackPressed() {
        // Prevenir volver al login después de un login exitoso
        // El usuario debe usar logout para salir
        moveTaskToBack(true);
        super.onBackPressed();
    }
}
