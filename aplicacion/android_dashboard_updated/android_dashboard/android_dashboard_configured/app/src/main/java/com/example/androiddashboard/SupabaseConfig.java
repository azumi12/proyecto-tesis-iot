package com.example.androiddashboard;

/**
 * Configuración centralizada para Supabase
 * Contiene las credenciales y URLs necesarias para la conexión
 */
public class SupabaseConfig {
    
    // URL de tu proyecto Supabase
    public static final String SUPABASE_URL = "https://imnbzmjzneppdhtahjvi.supabase.co";
    
    // Clave anónima de Supabase (pública)
    public static final String SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImltbmJ6bWp6bmVwcGRodGFoanZpIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTc0NTA2ODcsImV4cCI6MjA3MzAyNjY4N30.t2wQPOy6re-M8XJXwNHxw2169UUO8b4hepinhrE404M";
    
    // Endpoints de la API de Supabase
    public static final String AUTH_ENDPOINT = SUPABASE_URL + "/auth/v1";
    public static final String REST_ENDPOINT = SUPABASE_URL + "/rest/v1";
    
    // Nombres de las tablas
    public static final String USER_PROFILES_TABLE = "user_profiles";
    
    // Headers comunes
    public static final String HEADER_APIKEY = "apikey";
    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String HEADER_CONTENT_TYPE = "Content-Type";
    public static final String HEADER_PREFER = "Prefer";
    
    // Valores de headers
    public static final String CONTENT_TYPE_JSON = "application/json";
    public static final String PREFER_RETURN_MINIMAL = "return=minimal";
    
    private SupabaseConfig() {
        // Constructor privado para evitar instanciación
    }
}
