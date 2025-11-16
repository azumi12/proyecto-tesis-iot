package com.example.androiddashboard;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.JsonObject;

public class RegisterActivity extends AppCompatActivity {
    
    private EditText emailEditText;
    private EditText fullNameEditText;
    private EditText usernameEditText;
    private EditText passwordEditText;
    private EditText confirmPasswordEditText;
    private Spinner roleSpinner;
    private Button registerButton;
    private Button backToLoginButton;
    private ProgressBar progressBar;
    private TextView errorTextView;
    private TextView successTextView;
    
    private SupabaseClientFixed supabaseClient;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        
        initializeViews();
        setupSpinner();
        setupClickListeners();
        
        supabaseClient = SupabaseClientFixed.getInstance();
    }
    
    private void initializeViews() {
        emailEditText = findViewById(R.id.emailEditText);
        fullNameEditText = findViewById(R.id.fullNameEditText);
        usernameEditText = findViewById(R.id.usernameEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        roleSpinner = findViewById(R.id.roleSpinner);
        registerButton = findViewById(R.id.registerButton);
        backToLoginButton = findViewById(R.id.backToLoginButton);
        progressBar = findViewById(R.id.progressBar);
        errorTextView = findViewById(R.id.errorTextView);
        successTextView = findViewById(R.id.successTextView);
        
        // Hide progress bar and messages initially
        progressBar.setVisibility(View.GONE);
        errorTextView.setVisibility(View.GONE);
        successTextView.setVisibility(View.GONE);
    }
    
    private void setupSpinner() {
        String[] roles = {"user", "technician", "administrator"};
        String[] roleLabels = {"Usuario", "Técnico", "Administrador"};
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_spinner_item, roleLabels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roleSpinner.setAdapter(adapter);
    }
    
    private void setupClickListeners() {
        registerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performRegister();
            }
        });
        
        backToLoginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Go back to login
            }
        });
    }
    
    private void performRegister() {
        String email = emailEditText.getText().toString().trim();
        String fullName = fullNameEditText.getText().toString().trim();
        String username = usernameEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();
        
        // Get selected role
        String[] roles = {"user", "technician", "administrator"};
        String role = roles[roleSpinner.getSelectedItemPosition()];
        
        // Validate input
        if (email.isEmpty()) {
            showError("Por favor ingresa tu email");
            return;
        }
        
        if (fullName.isEmpty()) {
            showError("Por favor ingresa tu nombre completo");
            return;
        }
        
        if (username.isEmpty()) {
            showError("Por favor ingresa un nombre de usuario");
            return;
        }
        
        if (password.isEmpty()) {
            showError("Por favor ingresa una contraseña");
            return;
        }
        
        if (confirmPassword.isEmpty()) {
            showError("Por favor confirma tu contraseña");
            return;
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError("Por favor ingresa un email válido");
            return;
        }
        
        if (password.length() < 6) {
            showError("La contraseña debe tener al menos 6 caracteres");
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            showError("Las contraseñas no coinciden");
            return;
        }
        
        // Show loading state
        setLoadingState(true);
        hideMessages();
        
        // Perform registration
        supabaseClient.signUp(email, password, fullName, username, role, new SupabaseClientFixed.AuthCallback() {
            @Override
            public void onSuccess(String accessToken, String refreshToken, JsonObject user) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        setLoadingState(false);
                        showSuccess("¡Usuario registrado exitosamente! Revisa tu email para confirmar tu cuenta.");
                        
                        // Auto redirect to login after 3 seconds
                        new android.os.Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                navigateToLoginWithEmail(email);
                            }
                        }, 3000);
                    }
                });
            }
            
            @Override
            public void onError(String error) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        setLoadingState(false);
                        showError(getErrorMessage(error));
                    }
                });
            }
        });
    }
    
    private void navigateToLoginWithEmail(String email) {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.putExtra("email", email);
        startActivity(intent);
        finish();
    }
    
    private void setLoadingState(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        registerButton.setEnabled(!isLoading);
        backToLoginButton.setEnabled(!isLoading);
        
        // Disable all input fields
        emailEditText.setEnabled(!isLoading);
        fullNameEditText.setEnabled(!isLoading);
        usernameEditText.setEnabled(!isLoading);
        passwordEditText.setEnabled(!isLoading);
        confirmPasswordEditText.setEnabled(!isLoading);
        roleSpinner.setEnabled(!isLoading);
        
        if (isLoading) {
            registerButton.setText("Registrando usuario...");
        } else {
            registerButton.setText("Registrar Usuario");
        }
    }
    
    private void showError(String message) {
        errorTextView.setText(message);
        errorTextView.setVisibility(View.VISIBLE);
        successTextView.setVisibility(View.GONE);
    }
    
    private void showSuccess(String message) {
        successTextView.setText(message);
        successTextView.setVisibility(View.VISIBLE);
        errorTextView.setVisibility(View.GONE);
    }
    
    private void hideMessages() {
        errorTextView.setVisibility(View.GONE);
        successTextView.setVisibility(View.GONE);
    }
    
    private String getErrorMessage(String error) {
        if (error.contains("User already registered")) {
            return "Ya existe un usuario con este email";
        } else if (error.contains("Password should be at least")) {
            return "La contraseña debe tener al menos 6 caracteres";
        } else if (error.contains("Network error")) {
            return "Error de conexión. Verifica tu internet.";
        } else {
            return "Error al registrar usuario: " + error;
        }
    }
}

