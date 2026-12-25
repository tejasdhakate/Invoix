package com.example.invoice;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class activity_login extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        CompatHelper.enableEdgeToEdge(this);
        setContentView(R.layout.activity_login);
        CompatHelper.applySafeInsets(findViewById(R.id.main), true);

        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvForgotPassword = findViewById(R.id.tvForgotPassword);
        TextView tvSignUp = findViewById(R.id.tvSignUp);

        // Firebase login implementation
        if (btnLogin != null) {
            btnLogin.setOnClickListener(v -> {
                String email = etEmail != null ? etEmail.getText().toString().trim() : "";
                String password = etPassword != null ? etPassword.getText().toString().trim() : "";

                if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    Toast.makeText(activity_login.this, "Please enter a valid email address", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (password.isEmpty()) {
                    Toast.makeText(activity_login.this, "Please enter your password", Toast.LENGTH_SHORT).show();
                    return;
                }

                btnLogin.setEnabled(false);
                btnLogin.setText("Logging in...");

                FirebaseHelper.getInstance().login(email, password, task -> {
                    if (task.isSuccessful()) {
                        FirebaseHelper.getInstance().getUserProfile(profileTask -> {
                            btnLogin.setEnabled(true);
                            btnLogin.setText("Login");
                            if (profileTask.isSuccessful() && profileTask.getResult() != null && profileTask.getResult().exists()) {
                                com.google.firebase.firestore.DocumentSnapshot doc = profileTask.getResult();
                                LocalDatabaseHelper.saveLocalProfile(
                                        activity_login.this,
                                        doc.getString("name"),
                                        doc.getString("email"),
                                        doc.getString("businessName"),
                                        doc.getString("taxId"),
                                        doc.getString("businessPhone"),
                                        doc.getString("businessAddress"),
                                        doc.getString("logoBase64")
                                );
                            }
                            Intent intent = new Intent(activity_login.this, activity_dashboard.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        });
                    } else {
                        btnLogin.setEnabled(true);
                        btnLogin.setText("Login");
                        String errorMsg = task.getException() != null ? task.getException().getMessage() : "Login failed.";
                        Toast.makeText(activity_login.this, "Error: " + errorMsg, Toast.LENGTH_LONG).show();
                    }
                });
            });
        }

        if (tvForgotPassword != null) {
            tvForgotPassword.setOnClickListener(v -> {
                Intent intent = new Intent(activity_login.this, activity_forgot_password.class);
                startActivity(intent);
            });
        }

        if (tvSignUp != null) {
            tvSignUp.setOnClickListener(v -> {
                Intent intent = new Intent(activity_login.this, activity_signup.class);
                startActivity(intent);
            });
        }
    }
}