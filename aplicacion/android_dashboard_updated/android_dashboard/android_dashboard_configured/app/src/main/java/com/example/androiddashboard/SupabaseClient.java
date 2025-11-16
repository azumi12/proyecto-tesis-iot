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

public class SupabaseClient {
    private static final String TAG = "SupabaseClient";
    
    private static SupabaseClient instance;
    private OkHttpClient httpClient;
    private Gson gson;
    private String accessToken;
    
    private SupabaseClient() {
        httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
        gson = new Gson();
    }
    
    public static synchronized SupabaseClient getInstance() {
        if (instance == null) {
            instance = new SupabaseClient();
        }
        return instance;
    }
    
    // Auth methods
    public interface AuthCallback {
        void onSuccess(String accessToken, String refreshToken, JsonObject user);
        void onError(String error);
    }
    
    public void signUp(String email, String password, String fullName, String username, String role, AuthCallback callback) {
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("email", email);
        requestBody.addProperty("password", password);
        
        JsonObject userData = new JsonObject();
        userData.addProperty("full_name", fullName);
        userData.addProperty("username", username);
        userData.addProperty("role", role);
        requestBody.add("data", userData);
        
        String json = gson.toJson(requestBody);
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
                callback.onError("Network error: " + e.getMessage());
            }
            
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body().string();
                Log.d(TAG, "SignUp response: " + responseBody);
                
                if (response.isSuccessful()) {
                    try {
                        JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();
                        if (jsonResponse.has("access_token")) {
                            String accessToken = jsonResponse.get("access_token").getAsString();
                            String refreshToken = jsonResponse.get("refresh_token").getAsString();
                            JsonObject user = jsonResponse.getAsJsonObject("user");
                            
                            // Store access token
                            SupabaseClient.this.accessToken = accessToken;
                            
                            // Create user profile
                            createUserProfile(user.get("id").getAsString(), fullName, username, role, email, new ProfileCallback() {
                                @Override
                                public void onSuccess() {
                                    callback.onSuccess(accessToken, refreshToken, user);
                                }
                                
                                @Override
                                public void onError(String error) {
                                    // Still call success since user was created, profile creation is secondary
                                    Log.e(TAG, "Profile creation failed: " + error);
                                    callback.onError("Profile creation failed: " + error);
                                }
                            });
                        } else {
                            callback.onError("Invalid response format");
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing signup response", e);
                        callback.onError("Error parsing response: " + e.getMessage());
                    }
                } else {
                    try {
                        JsonObject errorResponse = JsonParser.parseString(responseBody).getAsJsonObject();
                        String errorMessage = errorResponse.has("msg") ? 
                            errorResponse.get("msg").getAsString() : 
                            "Registration failed";
                        callback.onError(errorMessage);
                    } catch (Exception e) {
                        callback.onError("Registration failed: " + response.code());
                    }
                }
            }
        });
    }
    
    public void signIn(String email, String password, AuthCallback callback) {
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
                callback.onError("Network error: " + e.getMessage());
            }
            
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body().string();
                Log.d(TAG, "SignIn response: " + responseBody);
                
                if (response.isSuccessful()) {
                    try {
                        JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();
                        if (jsonResponse.has("access_token")) {
                            String accessToken = jsonResponse.get("access_token").getAsString();
                            String refreshToken = jsonResponse.get("refresh_token").getAsString();
                            JsonObject user = jsonResponse.getAsJsonObject("user");
                            
                            // Store access token
                            SupabaseClient.this.accessToken = accessToken;
                            
                            callback.onSuccess(accessToken, refreshToken, user);
                        } else {
                            callback.onError("Invalid response format");
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing signin response", e);
                        callback.onError("Error parsing response: " + e.getMessage());
                    }
                } else {
                    try {
                        JsonObject errorResponse = JsonParser.parseString(responseBody).getAsJsonObject();
                        String errorMessage = errorResponse.has("msg") ? 
                            errorResponse.get("msg").getAsString() : 
                            "Login failed";
                        callback.onError(errorMessage);
                    } catch (Exception e) {
                        callback.onError("Login failed: " + response.code());
                    }
                }
            }
        });
    }
    
    public void signOut() {
        this.accessToken = null;
        // Additional cleanup if needed
    }
    
    // Database methods
    public interface ProfileCallback {
        void onSuccess();
        void onError(String error);
    }
    
    private void createUserProfile(String userId, String fullName, String username, String role, String email, ProfileCallback callback) {
        if (accessToken == null) {
            callback.onError("No access token available");
            return;
        }
        
        JsonObject profileData = new JsonObject();
        profileData.addProperty("id", userId);
        profileData.addProperty("full_name", fullName);
        profileData.addProperty("username", username);
        profileData.addProperty("role", role);
        profileData.addProperty("email", email);
        
        String json = gson.toJson(profileData);
        RequestBody body = RequestBody.create(json, MediaType.get("application/json; charset=utf-8"));
        
        Request request = new Request.Builder()
                .url(SupabaseConfig.REST_ENDPOINT + "/" + SupabaseConfig.USER_PROFILES_TABLE)
                .post(body)
                .addHeader(SupabaseConfig.HEADER_APIKEY, SupabaseConfig.SUPABASE_ANON_KEY)
                .addHeader(SupabaseConfig.HEADER_AUTHORIZATION, "Bearer " + accessToken)
                .addHeader(SupabaseConfig.HEADER_CONTENT_TYPE, SupabaseConfig.CONTENT_TYPE_JSON)
                .addHeader(SupabaseConfig.HEADER_PREFER, SupabaseConfig.PREFER_RETURN_MINIMAL)
                .build();
        
        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Create profile request failed", e);
                callback.onError("Network error: " + e.getMessage());
            }
            
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body().string();
                Log.d(TAG, "Create profile response: " + responseBody);
                
                if (response.isSuccessful()) {
                    callback.onSuccess();
                } else {
                    callback.onError("Failed to create profile: " + response.code());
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

