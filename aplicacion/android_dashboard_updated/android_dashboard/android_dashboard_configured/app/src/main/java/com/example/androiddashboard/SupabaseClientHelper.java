package com.example.androiddashboard;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Helper para SupabaseClient que maneja tokens de acceso
 */
public class SupabaseClientHelper {
    private static final String PREFS_NAME = "supabase_prefs";
    private static final String KEY_ACCESS_TOKEN = "access_token";
    
    private Context context;
    
    public SupabaseClientHelper(Context context) {
        this.context = context;
    }
    
    public void saveAccessToken(String token) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_ACCESS_TOKEN, token).apply();
    }
    
    public String getAccessToken() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_ACCESS_TOKEN, null);
    }
    
    public void clearAccessToken() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().remove(KEY_ACCESS_TOKEN).apply();
    }
}
