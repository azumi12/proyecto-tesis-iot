package com.example.androiddashboard;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity implements FirebaseManager.HistoricalDataCallback {
    
    private RecyclerView historyRecyclerView;
    private ProgressBar progressBar;
    private TextView emptyTextView;
    private HistoryAdapter historyAdapter;
    private FirebaseManager firebaseManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        
        initializeViews();
        setupActionBar();
        setupRecyclerView();
        
        firebaseManager = FirebaseManager.getInstance();
        loadHistoricalData();
    }
    
    private void initializeViews() {
        historyRecyclerView = findViewById(R.id.historyRecyclerView);
        progressBar = findViewById(R.id.progressBar);
        emptyTextView = findViewById(R.id.emptyTextView);
    }
    
    private void setupActionBar() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Historial de Sensores");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }
    
    private void setupRecyclerView() {
        historyAdapter = new HistoryAdapter(new ArrayList<>());
        historyRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        historyRecyclerView.setAdapter(historyAdapter);
    }
    
    private void loadHistoricalData() {
        showLoading(true);
        firebaseManager.getHistoricalData(100, this); // Obtener últimos 100 registros
    }
    
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        historyRecyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
        emptyTextView.setVisibility(View.GONE);
    }
    
    @Override
    public void onHistoricalDataReceived(List<FirebaseManager.SensorData> data) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                showLoading(false);
                if (data.isEmpty()) {
                    emptyTextView.setVisibility(View.VISIBLE);
                    emptyTextView.setText("No hay datos históricos disponibles");
                } else {
                    historyAdapter.updateData(data);
                }
            }
        });
    }
    
    @Override
    public void onError(String error) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                showLoading(false);
                Toast.makeText(HistoryActivity.this, "Error: " + error, Toast.LENGTH_LONG).show();
                emptyTextView.setVisibility(View.VISIBLE);
                emptyTextView.setText("Error al cargar datos históricos");
            }
        });
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    // Adapter para el RecyclerView
    private static class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
        private List<FirebaseManager.SensorData> data;
        private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
        
        public HistoryAdapter(List<FirebaseManager.SensorData> data) {
            this.data = data;
        }
        
        public void updateData(List<FirebaseManager.SensorData> newData) {
            this.data = newData;
            notifyDataSetChanged();
        }
        
        @Override
        public ViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            View view = android.view.LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_history, parent, false);
            return new ViewHolder(view);
        }
        
        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            FirebaseManager.SensorData item = data.get(position);
            
            holder.temperatureTextView.setText(String.format(Locale.getDefault(), "%.1f°C", item.temperature));
            holder.humidityTextView.setText(String.format(Locale.getDefault(), "%.0f%%", item.humidity));
            holder.timestampTextView.setText(dateFormat.format(new Date(item.timestamp)));
            holder.deviceTextView.setText(item.deviceId != null ? item.deviceId : "ESP32-001");
        }
        
        @Override
        public int getItemCount() {
            return data.size();
        }
        
        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView temperatureTextView;
            TextView humidityTextView;
            TextView timestampTextView;
            TextView deviceTextView;
            
            ViewHolder(View itemView) {
                super(itemView);
                temperatureTextView = itemView.findViewById(R.id.temperatureText);
                humidityTextView = itemView.findViewById(R.id.humidityText);
                timestampTextView = itemView.findViewById(R.id.timestampText);
                deviceTextView = itemView.findViewById(R.id.deviceText);
            }
        }
    }
}

