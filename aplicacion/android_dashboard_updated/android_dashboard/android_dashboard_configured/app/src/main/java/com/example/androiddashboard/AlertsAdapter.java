package com.example.androiddashboard;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

/**
 * Adaptador para mostrar las alertas en el RecyclerView
 */
public class AlertsAdapter extends RecyclerView.Adapter<AlertsAdapter.AlertViewHolder> {
    
    private List<SupabaseRestClient.Alert> alerts;
    
    public AlertsAdapter(List<SupabaseRestClient.Alert> alerts) {
        this.alerts = alerts;
    }
    
    @NonNull
    @Override
    public AlertViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_alert_simple, parent, false);
        return new AlertViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull AlertViewHolder holder, int position) {
        SupabaseRestClient.Alert alert = alerts.get(position);
        holder.alertText.setText(alert.message);
    }
    
    @Override
    public int getItemCount() {
        return alerts != null ? alerts.size() : 0;
    }
    
    public void updateAlerts(List<SupabaseRestClient.Alert> newAlerts) {
        this.alerts = newAlerts;
        notifyDataSetChanged();
    }
    
    static class AlertViewHolder extends RecyclerView.ViewHolder {
        TextView alertText;
        
        public AlertViewHolder(@NonNull View itemView) {
            super(itemView);
            alertText = itemView.findViewById(R.id.alertText);
        }
    }
}
