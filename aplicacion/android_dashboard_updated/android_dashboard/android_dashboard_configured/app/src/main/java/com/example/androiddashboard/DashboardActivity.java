package com.example.androiddashboard;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity implements FirebaseManager.SensorDataListener {
    
    private TextView welcomeTextView;
    private TextView temperatureTextView;
    private TextView humidityTextView;
    private TextView gasTextView;
    private TextView statusTextView;
    private TextView lastUpdateTextView;
    private Button historyButton;
    private Button alertsButton;
    private Button reportsButton;
    private Button logoutButton;
    
    private SupabaseClient supabaseClient;
    private SessionManager sessionManager;
    private FirebaseManager firebaseManager;
    private boolean isConnectedToFirebase = false;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        
        initializeViews();
        setupActionBar();
        setupClickListeners();
        
        supabaseClient = SupabaseClient.getInstance();
        sessionManager = new SessionManager(this);
        firebaseManager = FirebaseManager.getInstance();
        firebaseManager.setSensorDataListener(this);
        
        // Verificar si hay sesión activa
        if (!sessionManager.isLoggedIn()) {
            navigateToLogin();
            return;
        }
        
        // Mostrar información del usuario
        displayUserInfo();
        
        // Iniciar escucha de datos en tiempo real
        firebaseManager.startListeningToSensorData();
    }
    
    private void initializeViews() {
        welcomeTextView = findViewById(R.id.welcomeTextView);
        historyButton = findViewById(R.id.historyButton);
        alertsButton = findViewById(R.id.alertsButton);
        reportsButton = findViewById(R.id.reportsButton);
        logoutButton = findViewById(R.id.logoutButton);
        
        // Buscar TextViews de temperatura, humedad y gas en el layout
        temperatureTextView = findViewById(R.id.temperatureValue);
        humidityTextView = findViewById(R.id.humidityValue);
        gasTextView = findViewById(R.id.gasValue);
        statusTextView = findViewById(R.id.statusText);
        lastUpdateTextView = findViewById(R.id.lastUpdateText);
        
        welcomeTextView.setText("¡Bienvenido al Dashboard IoT!");
        
        // Valores iniciales
        if (temperatureTextView != null) temperatureTextView.setText("--°C");
        if (humidityTextView != null) humidityTextView.setText("--%");
        if (gasTextView != null) gasTextView.setText("-- ppm");
        if (statusTextView != null) statusTextView.setText("Conectando a Firebase...");
        if (lastUpdateTextView != null) lastUpdateTextView.setText("Última actualización: --");
    }
    
    private void setupActionBar() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Dashboard IoT");
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        }
    }
    
    private void setupClickListeners() {
        historyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoryActivity();
            }
        });
        
        alertsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openAlertsActivity();
            }
        });
        
        reportsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openReportsActivity();
            }
        });
        
        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performLogout();
            }
        });
    }
    
    // Implementación de FirebaseManager.SensorDataListener
    @Override
    public void onTemperatureUpdate(double temperature) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (temperatureTextView != null) {
                    temperatureTextView.setText(String.format(Locale.getDefault(), "%.1f°C", temperature));
                }
                updateLastUpdateTime();
            }
        });
    }
    
    @Override
    public void onHumidityUpdate(double humidity) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (humidityTextView != null) {
                    humidityTextView.setText(String.format(Locale.getDefault(), "%.0f%%", humidity));
                }
                updateLastUpdateTime();
            }
        });
    }
    
    @Override
    public void onGasUpdate(double gas) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (gasTextView != null) {
                    gasTextView.setText(String.format(Locale.getDefault(), "%.0f ppm", gas));
                }
                updateLastUpdateTime();
            }
        });
    }
    
    @Override
    public void onConnectionStatusChanged(boolean isConnected) {
        isConnectedToFirebase = isConnected;
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (statusTextView != null) {
                    if (isConnected) {
                        statusTextView.setText("Conectado a Firebase");
                        statusTextView.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                    } else {
                        statusTextView.setText("Desconectado de Firebase");
                        statusTextView.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                    }
                }
            }
        });
    }
    
    @Override
    public void onError(String error) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(DashboardActivity.this, "Error: " + error, Toast.LENGTH_LONG).show();
                if (statusTextView != null) {
                    statusTextView.setText("Error de conexión");
                    statusTextView.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                }
            }
        });
    }
    
    private void updateLastUpdateTime() {
        if (lastUpdateTextView != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
            String currentTime = sdf.format(new Date());
            lastUpdateTextView.setText("Última actualización: " + currentTime);
        }
    }
    
    private void openHistoryActivity() {
        Intent intent = new Intent(this, HistoryActivity.class);
        startActivity(intent);
    }
    
    private void openAlertsActivity() {
        Intent intent = new Intent(this, AlertsActivity.class);
        startActivity(intent);
    }
    
    private void openReportsActivity() {
        Intent intent = new Intent(this, ReportsActivity.class);
        startActivity(intent);
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.dashboard_menu, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.action_logout) {
            performLogout();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
    
    private void performLogout() {
        // Detener escucha de Firebase
        firebaseManager.stopListeningToSensorData();
        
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
    
    private void displayUserInfo() {
        String userEmail = sessionManager.getUserEmail();
        if (userEmail != null) {
            welcomeTextView.setText("Bienvenido, " + userEmail);
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Detener escucha de Firebase al destruir la actividad
        if (firebaseManager != null) {
            firebaseManager.stopListeningToSensorData();
        }
    }
    
    @Override
    public void onBackPressed() {
        // Prevent going back to login after successful login
        // User must use logout to exit
        moveTaskToBack(true);
        super.onBackPressed();
    }
}

