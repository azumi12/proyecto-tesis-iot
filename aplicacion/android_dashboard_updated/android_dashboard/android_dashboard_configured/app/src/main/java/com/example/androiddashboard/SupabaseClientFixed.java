package com.example.androiddashboard;

import android.content.Context;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class SupabaseClientFixed {
    private static final String TAG = "SupabaseClientFixed";

    private static SupabaseClientFixed instance;
    private OkHttpClient httpClient;
    private Gson gson;
    private String accessToken;

    private SupabaseClientFixed() {
        httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
        gson = new Gson();
    }

    public static synchronized SupabaseClientFixed getInstance() {
        if (instance == null) {
            instance = new SupabaseClientFixed();
        }
        return instance;
    }

    // Auth methods
    public interface AuthCallback {
        void onSuccess(String accessToken, String refreshToken, JsonObject user);
        void onError(String error);
    }

    public interface ProfileCallback {
        void onSuccess();
        void onError(String error);
    }

    /**
     * Registro de usuario mejorado con mejor manejo de errores
     */
    public void signUp(String email, String password, String fullName, String username, String role, AuthCallback callback) {
        Log.d(TAG, "Iniciando registro para: " + email);

        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("email", email);
        requestBody.addProperty("password", password);

        // Agregar metadata del usuario
        JsonObject userData = new JsonObject();
        userData.addProperty("full_name", fullName);
        userData.addProperty("username", username);
        userData.addProperty("role", role);
        requestBody.add("data", userData);

        String json = gson.toJson(requestBody);
        Log.d(TAG, "Request body: " + json);

        RequestBody body = RequestBody.create(json, MediaType.get("application/json; charset=utf-8"));

        Request request = new Request.Builder()
                .url(SupabaseConfig.AUTH_ENDPOINT + "/signup")
                .post(body)
                .addHeader(SupabaseConfig.HEADER_APIKEY, SupabaseConfig.SUPABASE_ANON_KEY)
                .addHeader(SupabaseConfig.HEADER_CONTENT_TYPE, SupabaseConfig.CONTENT_TYPE_JSON)
                .build();

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "SignUp request failed", e);
                callback.onError("Error de conexión: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body().string();
                Log.d(TAG, "SignUp response code: " + response.code());
                Log.d(TAG, "SignUp response body: " + responseBody);

                if (response.isSuccessful()) {
                    try {
                        JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();

                        // Verificar si la respuesta contiene los datos del usuario
                        if (jsonResponse.has("user")) {
                            JsonObject user = jsonResponse.getAsJsonObject("user");
                            String userId = user.get("id").getAsString();

                            // Obtener tokens si están disponibles
                            String accessToken = null;
                            String refreshToken = null;

                            if (jsonResponse.has("access_token")) {
                                accessToken = jsonResponse.get("access_token").getAsString();
                                SupabaseClientFixed.this.accessToken = accessToken;
                            }

                            if (jsonResponse.has("refresh_token")) {
                                refreshToken = jsonResponse.get("refresh_token").getAsString();
                            }

                            final String finalAccessToken = accessToken;
                            final String finalRefreshToken = refreshToken;
                            final JsonObject finalUser = user;

                            // Intentar crear el perfil de usuario
                            createUserProfileSafe(userId, fullName, username, role, email, new ProfileCallback() {
                                @Override
                                public void onSuccess() {
                                    Log.d(TAG, "Perfil creado exitosamente");
                                    callback.onSuccess(finalAccessToken, finalRefreshToken, finalUser);
                                }

                                @Override
                                public void onError(String error) {
                                    Log.w(TAG, "Error al crear perfil, pero usuario registrado: " + error);
                                    // Aún así consideramos el registro exitoso
                                    callback.onSuccess(finalAccessToken, finalRefreshToken, finalUser);
                                }
                            });

                        } else {
                            // Usuario registrado pero necesita confirmación por email
                            Log.d(TAG, "Usuario registrado, confirmación por email requerida");
                            callback.onSuccess(null, null, new JsonObject());
                        }

                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing signup response", e);
                        callback.onError("Error al procesar respuesta: " + e.getMessage());
                    }
                } else {
                    // Manejar errores de registro
                    try {
                        JsonObject errorResponse = JsonParser.parseString(responseBody).getAsJsonObject();
                        String errorMessage = "Error de registro";

                        if (errorResponse.has("msg")) {
                            errorMessage = errorResponse.get("msg").getAsString();
                        } else if (errorResponse.has("message")) {
                            errorMessage = errorResponse.get("message").getAsString();
                        } else if (errorResponse.has("error_description")) {
                            errorMessage = errorResponse.get("error_description").getAsString();
                        }

                        Log.e(TAG, "Registration error: " + errorMessage);
                        callback.onError(translateErrorMessage(errorMessage));

                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing error response", e);
                        callback.onError("Error de registro (código: " + response.code() + ")");
                    }
                }
            }
        });
    }

    /**
     * Crear perfil de usuario con manejo seguro de errores
     */
    private void createUserProfileSafe(String userId, String fullName, String username, String role, String email, ProfileCallback callback) {
        Log.d(TAG, "Creando perfil para usuario: " + userId);

        JsonObject profileData = new JsonObject();
        profileData.addProperty("id", userId);
        profileData.addProperty("full_name", fullName);
        profileData.addProperty("username", username);
        profileData.addProperty("role", role);
        profileData.addProperty("email", email);

        String json = gson.toJson(profileData);
        Log.d(TAG, "Profile data: " + json);

        RequestBody body = RequestBody.create(json, MediaType.get("application/json; charset=utf-8"));

        Request.Builder requestBuilder = new Request.Builder()
                .url(SupabaseConfig.REST_ENDPOINT + "/" + SupabaseConfig.USER_PROFILES_TABLE)
                .post(body)
                .addHeader(SupabaseConfig.HEADER_APIKEY, SupabaseConfig.SUPABASE_ANON_KEY)
                .addHeader(SupabaseConfig.HEADER_CONTENT_TYPE, SupabaseConfig.CONTENT_TYPE_JSON)
                .addHeader(SupabaseConfig.HEADER_PREFER, SupabaseConfig.PREFER_RETURN_MINIMAL);

        // Agregar token de autorización solo si está disponible
        if (accessToken != null) {
            requestBuilder.addHeader(SupabaseConfig.HEADER_AUTHORIZATION, "Bearer " + accessToken);
        }

        Request request = requestBuilder.build();

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Create profile request failed", e);
                callback.onError("Error de red al crear perfil: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body().string();
                Log.d(TAG, "Create profile response code: " + response.code());
                Log.d(TAG, "Create profile response body: " + responseBody);

                if (response.isSuccessful()) {
                    callback.onSuccess();
                } else {
                    String errorMessage = "Error al crear perfil (código: " + response.code() + ")";
                    try {
                        JsonObject errorResponse = JsonParser.parseString(responseBody).getAsJsonObject();
                        if (errorResponse.has("message")) {
                            errorMessage = errorResponse.get("message").getAsString();
                        }
                    } catch (Exception e) {
                        Log.w(TAG, "Could not parse error response", e);
                    }
                    callback.onError(errorMessage);
                }
            }
        });
    }

    /**
     * Traducir mensajes de error a español
     */
    private String translateErrorMessage(String error) {
        if (error.toLowerCase().contains("user already registered") ||
                error.toLowerCase().contains("already registered")) {
            return "Ya existe un usuario registrado con este email";
        } else if (error.toLowerCase().contains("password") && error.toLowerCase().contains("weak")) {
            return "La contraseña es muy débil. Debe tener al menos 6 caracteres";
        } else if (error.toLowerCase().contains("invalid email")) {
            return "El formato del email no es válido";
        } else if (error.toLowerCase().contains("rate limit")) {
            return "Demasiados intentos. Espera un momento e intenta de nuevo";
        } else {
            return error;
        }
    }

    /**
     * Login de usuario
     */
    public void signIn(String email, String password, AuthCallback callback) {
        Log.d(TAG, "Iniciando login para: " + email);

        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("email", email);
        requestBody.addProperty("password", password);

        String json = gson.toJson(requestBody);
        RequestBody body = RequestBody.create(json, MediaType.get("application/json; charset=utf-8"));

        Request request = new Request.Builder()
                .url(SupabaseConfig.AUTH_ENDPOINT + "/token?grant_type=password")
                .post(body)
                .addHeader(SupabaseConfig.HEADER_APIKEY, SupabaseConfig.SUPABASE_ANON_KEY)
                .addHeader(SupabaseConfig.HEADER_CONTENT_TYPE, SupabaseConfig.CONTENT_TYPE_JSON)
                .build();

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "SignIn request failed", e);
                callback.onError("Error de conexión: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body().string();
                Log.d(TAG, "SignIn response code: " + response.code());
                Log.d(TAG, "SignIn response body: " + responseBody);

                if (response.isSuccessful()) {
                    try {
                        JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();
                        String accessToken = jsonResponse.get("access_token").getAsString();
                        String refreshToken = jsonResponse.get("refresh_token").getAsString();
                        JsonObject user = jsonResponse.getAsJsonObject("user");

                        // Store access token
                        SupabaseClientFixed.this.accessToken = accessToken;

                        callback.onSuccess(accessToken, refreshToken, user);
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing signin response", e);
                        callback.onError("Error al procesar respuesta de login");
                    }
                } else {
                    try {
                        JsonObject errorResponse = JsonParser.parseString(responseBody).getAsJsonObject();
                        String errorMessage = errorResponse.has("error_description") ?
                                errorResponse.get("error_description").getAsString() :
                                "Credenciales incorrectas";
                        callback.onError(translateErrorMessage(errorMessage));
                    } catch (Exception e) {
                        callback.onError("Credenciales incorrectas");
                    }
                }
            }
        });
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String token) {
        this.accessToken = token;
    }
}