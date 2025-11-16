package com.example.androiddashboard;

import androidx.appcompat.app.AppCompatActivity;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReportsActivity extends AppCompatActivity implements FirebaseManager.ReportCallback {
    
    private Spinner reportTypeSpinner;
    private Spinner sensorSpinner;
    private TextView startDateTextView;
    private TextView endDateTextView;
    private Button generateReportButton;
    private Button exportCsvButton;
    private ProgressBar progressBar;
    private TextView reportContentTextView;
    
    // Tarjetas de estadísticas en tiempo real
    private TextView tempAvgTextView;
    private TextView tempMinTextView;
    private TextView tempMaxTextView;
    private TextView humAvgTextView;
    private TextView humMinTextView;
    private TextView humMaxTextView;
    private TextView gasAvgTextView;
    private TextView gasMinTextView;
    private TextView gasMaxTextView;
    
    private FirebaseManager firebaseManager;
    private DatabaseReference realtimeStatsRef;
    
    private Calendar startDate;
    private Calendar endDate;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);
        
        initializeViews();
        setupActionBar();
        setupSpinners();
        setupClickListeners();
        
        firebaseManager = FirebaseManager.getInstance();
        realtimeStatsRef = FirebaseDatabase.getInstance().getReference();
        
        // Configurar fechas por defecto (última semana)
        endDate = Calendar.getInstance();
        startDate = Calendar.getInstance();
        startDate.add(Calendar.DAY_OF_MONTH, -7);
        
        updateDateDisplays();
        loadRealtimeStatistics();
    }
    
    private void initializeViews() {
        reportTypeSpinner = findViewById(R.id.reportTypeSpinner);
        sensorSpinner = findViewById(R.id.sensorSpinner);
        startDateTextView = findViewById(R.id.startDateText);
        endDateTextView = findViewById(R.id.endDateText);
        generateReportButton = findViewById(R.id.generateReportButton);
        exportCsvButton = findViewById(R.id.exportCsvButton);
        progressBar = findViewById(R.id.progressBar);
        reportContentTextView = findViewById(R.id.reportContentText);
        
        // Inicializar TextViews de estadísticas
        tempAvgTextView = findViewById(R.id.tempAvgText);
        tempMinTextView = findViewById(R.id.tempMinText);
        tempMaxTextView = findViewById(R.id.tempMaxText);
        humAvgTextView = findViewById(R.id.humAvgText);
        humMinTextView = findViewById(R.id.humMinText);
        humMaxTextView = findViewById(R.id.humMaxText);
        gasAvgTextView = findViewById(R.id.gasAvgText);
        gasMinTextView = findViewById(R.id.gasMinText);
        gasMaxTextView = findViewById(R.id.gasMaxText);
    }
    
    private void setupSpinners() {
        // Configurar Spinner de Tipo de Reporte
        String[] reportTypes = {"Reporte Diario", "Reporte Semanal", "Reporte Mensual", "Reporte Personalizado"};
        ArrayAdapter<String> reportTypeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, reportTypes);
        reportTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        reportTypeSpinner.setAdapter(reportTypeAdapter);
        
        // Configurar Spinner de Sensores
        String[] sensors = {"Todos los sensores", "Temperatura", "Humedad", "Gas"};
        ArrayAdapter<String> sensorAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sensors);
        sensorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sensorSpinner.setAdapter(sensorAdapter);
    }
    
    private void setupActionBar() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Reportes del Sistema");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }
    
    private void setupClickListeners() {
        findViewById(R.id.startDateButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker(true);
            }
        });
        
        findViewById(R.id.endDateButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker(false);
            }
        });
        
        generateReportButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                generateReport();
            }
        });
        
        exportCsvButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                exportReportToCSV();
            }
        });
    }
    
    private void loadRealtimeStatistics() {
        // Escuchar cambios en tiempo real para las estadísticas
        realtimeStatsRef.child("statistics").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // Temperatura
                    Double tempAvg = dataSnapshot.child("temperature").child("average").getValue(Double.class);
                    Double tempMin = dataSnapshot.child("temperature").child("minimum").getValue(Double.class);
                    Double tempMax = dataSnapshot.child("temperature").child("maximum").getValue(Double.class);
                    
                    // Humedad
                    Double humAvg = dataSnapshot.child("humidity").child("average").getValue(Double.class);
                    Double humMin = dataSnapshot.child("humidity").child("minimum").getValue(Double.class);
                    Double humMax = dataSnapshot.child("humidity").child("maximum").getValue(Double.class);
                    
                    // Gas
                    Double gasAvg = dataSnapshot.child("gas").child("average").getValue(Double.class);
                    Double gasMin = dataSnapshot.child("gas").child("minimum").getValue(Double.class);
                    Double gasMax = dataSnapshot.child("gas").child("maximum").getValue(Double.class);
                    
                    // Actualizar UI
                    updateStatisticsUI(tempAvg, tempMin, tempMax, humAvg, humMin, humMax, gasAvg, gasMin, gasMax);
                }
            }
            
            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(ReportsActivity.this, "Error al cargar estadísticas", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void updateStatisticsUI(Double tempAvg, Double tempMin, Double tempMax,
                                     Double humAvg, Double humMin, Double humMax,
                                     Double gasAvg, Double gasMin, Double gasMax) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                // Actualizar Temperatura
                if (tempAvg != null) tempAvgTextView.setText(String.format(Locale.getDefault(), "%.1f°C", tempAvg));
                if (tempMin != null) tempMinTextView.setText(String.format(Locale.getDefault(), "%.1f°C", tempMin));
                if (tempMax != null) tempMaxTextView.setText(String.format(Locale.getDefault(), "%.1f°C", tempMax));
                
                // Actualizar Humedad
                if (humAvg != null) humAvgTextView.setText(String.format(Locale.getDefault(), "%.1f%%", humAvg));
                if (humMin != null) humMinTextView.setText(String.format(Locale.getDefault(), "%.1f%%", humMin));
                if (humMax != null) humMaxTextView.setText(String.format(Locale.getDefault(), "%.1f%%", humMax));
                
                // Actualizar Gas
                if (gasAvg != null) gasAvgTextView.setText(String.format(Locale.getDefault(), "%.0f ppm", gasAvg));
                if (gasMin != null) gasMinTextView.setText(String.format(Locale.getDefault(), "%.0f ppm", gasMin));
                if (gasMax != null) gasMaxTextView.setText(String.format(Locale.getDefault(), "%.0f ppm", gasMax));
            }
        });
    }
    
    private void exportReportToCSV() {
        Toast.makeText(this, "Exportando reporte a CSV...", Toast.LENGTH_SHORT).show();
        // Aquí puedes implementar la lógica de exportación a CSV
    }
    
    private void showDatePicker(boolean isStartDate) {
        Calendar calendar = isStartDate ? startDate : endDate;
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            this,
            new DatePickerDialog.OnDateSetListener() {
                @Override
                public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(year, month, dayOfMonth);
                    
                    if (isStartDate) {
                        startDate = selectedDate;
                    } else {
                        endDate = selectedDate;
                    }
                    
                    updateDateDisplays();
                }
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        
        datePickerDialog.show();
    }
    
    private void updateDateDisplays() {
        startDateTextView.setText(dateFormat.format(startDate.getTime()));
        endDateTextView.setText(dateFormat.format(endDate.getTime()));
    }
    
    private void generateReport() {
        if (startDate.after(endDate)) {
            Toast.makeText(this, "La fecha de inicio debe ser anterior a la fecha de fin", Toast.LENGTH_SHORT).show();
            return;
        }
        
        showLoading(true);
        
        long startTimestamp = startDate.getTimeInMillis();
        long endTimestamp = endDate.getTimeInMillis() + (24 * 60 * 60 * 1000); // Incluir todo el día final
        
        firebaseManager.generateReport("sensor_data", startTimestamp, endTimestamp, this);
    }
    
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        generateReportButton.setEnabled(!show);
        
        if (show) {
            reportContentTextView.setText("Generando reporte...");
        }
    }
    
    @Override
    public void onReportGenerated(FirebaseManager.ReportSummary summary, List<FirebaseManager.SensorData> data) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                showLoading(false);
                displayReport(summary, data);
            }
        });
    }
    
    @Override
    public void onError(String error) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                showLoading(false);
                Toast.makeText(ReportsActivity.this, "Error: " + error, Toast.LENGTH_LONG).show();
                reportContentTextView.setText("Error al generar el reporte. Intenta nuevamente.");
            }
        });
    }
    
    private void displayReport(FirebaseManager.ReportSummary summary, List<FirebaseManager.SensorData> data) {
        StringBuilder reportBuilder = new StringBuilder();
        
        reportBuilder.append("📊 REPORTE DE SENSORES\n");
        reportBuilder.append("═══════════════════════════════\n\n");
        
        reportBuilder.append("📅 Período: ").append(dateFormat.format(startDate.getTime()))
                     .append(" - ").append(dateFormat.format(endDate.getTime())).append("\n\n");
        
        reportBuilder.append("📈 RESUMEN ESTADÍSTICO\n");
        reportBuilder.append("─────────────────────────────\n");
        reportBuilder.append("• Total de lecturas: ").append(summary.totalReadings).append("\n");
        reportBuilder.append("• Temperatura promedio: ").append(String.format(Locale.getDefault(), "%.1f°C", summary.avgTemperature)).append("\n");
        reportBuilder.append("• Humedad promedio: ").append(String.format(Locale.getDefault(), "%.1f%%", summary.avgHumidity)).append("\n\n");
        
        reportBuilder.append("🌡️ TEMPERATURA\n");
        reportBuilder.append("─────────────────────────────\n");
        reportBuilder.append("• Mínima: ").append(String.format(Locale.getDefault(), "%.1f°C", summary.minTemperature)).append("\n");
        reportBuilder.append("• Máxima: ").append(String.format(Locale.getDefault(), "%.1f°C", summary.maxTemperature)).append("\n");
        reportBuilder.append("• Promedio: ").append(String.format(Locale.getDefault(), "%.1f°C", summary.avgTemperature)).append("\n\n");
        
        reportBuilder.append("💧 HUMEDAD\n");
        reportBuilder.append("─────────────────────────────\n");
        reportBuilder.append("• Mínima: ").append(String.format(Locale.getDefault(), "%.1f%%", summary.minHumidity)).append("\n");
        reportBuilder.append("• Máxima: ").append(String.format(Locale.getDefault(), "%.1f%%", summary.maxHumidity)).append("\n");
        reportBuilder.append("• Promedio: ").append(String.format(Locale.getDefault(), "%.1f%%", summary.avgHumidity)).append("\n\n");
        
        if (data.isEmpty()) {
            reportBuilder.append("⚠️ No se encontraron datos para el período seleccionado.\n");
        } else {
            reportBuilder.append("📋 ANÁLISIS\n");
            reportBuilder.append("─────────────────────────────\n");
            
            // Análisis básico
            if (summary.avgTemperature > 30) {
                reportBuilder.append("🔥 Temperatura promedio alta detectada\n");
            } else if (summary.avgTemperature < 15) {
                reportBuilder.append("❄️ Temperatura promedio baja detectada\n");
            } else {
                reportBuilder.append("✅ Temperatura promedio en rango normal\n");
            }
            
            if (summary.avgHumidity > 70) {
                reportBuilder.append("💧 Humedad promedio alta detectada\n");
            } else if (summary.avgHumidity < 30) {
                reportBuilder.append("🏜️ Humedad promedio baja detectada\n");
            } else {
                reportBuilder.append("✅ Humedad promedio en rango normal\n");
            }
            
            reportBuilder.append("\n📊 Datos recopilados exitosamente\n");
            reportBuilder.append("Última actualización: ").append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(new Date()));
        }
        
        reportContentTextView.setText(reportBuilder.toString());
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

