package com.example.androiddashboard;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Gestor de sesión para manejar el estado de autenticación del usuario
 */
public class SessionManager {
    private static final String PREF_NAME = "SupabaseSession";
    private static final String KEY_ACCESS_TOKEN = "access_token";
    private static final String KEY_REFRESH_TOKEN = "refresh_token";
    private static final String KEY_USER_DATA = "user_data";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    
    private SharedPreferences preferences;
    private SharedPreferences.Editor editor;
    private Context context;
    
    public SessionManager(Context context) {
        this.context = context;
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = preferences.edit();
    }
    
    /**
     * Guarda la sesión del usuario después del login exitoso
     */
    public void createSession(String accessToken, String refreshToken, JsonObject user) {
        editor.putString(KEY_ACCESS_TOKEN, accessToken);
        editor.putString(KEY_REFRESH_TOKEN, refreshToken);
        editor.putString(KEY_USER_DATA, user.toString());
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
        
        // También actualizar el token en SupabaseClient
        SupabaseClient.getInstance().setAccessToken(accessToken);
    }
    
    /**
     * Verifica si el usuario está logueado
     */
    public boolean isLoggedIn() {
        return preferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }
    
    /**
     * Obtiene el token de acceso guardado
     */
    public String getAccessToken() {
        return preferences.getString(KEY_ACCESS_TOKEN, null);
    }
    
    /**
     * Obtiene el token de actualización guardado
     */
    public String getRefreshToken() {
        return preferences.getString(KEY_REFRESH_TOKEN, null);
    }
    
    /**
     * Obtiene los datos del usuario guardados
     */
    public JsonObject getUserData() {
        String userData = preferences.getString(KEY_USER_DATA, null);
        if (userData != null) {
            try {
                return JsonParser.parseString(userData).getAsJsonObject();
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }
    
    /**
     * Obtiene el email del usuario
     */
    public String getUserEmail() {
        JsonObject user = getUserData();
        if (user != null && user.has("email")) {
            return user.get("email").getAsString();
        }
        return null;
    }
    
    /**
     * Obtiene el ID del usuario
     */
    public String getUserId() {
        JsonObject user = getUserData();
        if (user != null && user.has("id")) {
            return user.get("id").getAsString();
        }
        return null;
    }
    
    /**
     * Cierra la sesión del usuario
     */
    public void logout() {
        editor.clear();
        editor.apply();
        
        // También limpiar el token en SupabaseClient
        SupabaseClient.getInstance().signOut();
    }
    
    /**
     * Restaura la sesión al iniciar la aplicación
     */
    public void restoreSession() {
        if (isLoggedIn()) {
            String accessToken = getAccessToken();
            if (accessToken != null) {
                SupabaseClient.getInstance().setAccessToken(accessToken);
            }
        }
    }
}
