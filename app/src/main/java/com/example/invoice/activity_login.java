package com.example.invoice;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.GoogleAuthProvider;

@SuppressWarnings("ALL")
public class activity_login extends AppCompatActivity {

    private GoogleSignInClient googleSignInClient;
    private ActivityResultLauncher<Intent> googleSignInLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        CompatHelper.enableEdgeToEdge(this);
        setContentView(R.layout.activity_login);
        CompatHelper.applySafeInsets(findViewById(R.id.main), true);

        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnGoogleSignIn = findViewById(R.id.btnGoogleSignIn);
        TextView tvForgotPassword = findViewById(R.id.tvForgotPassword);
        TextView tvSignUp = findViewById(R.id.tvSignUp);

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, gso);

        googleSignInLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getData() != null) {
                        Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                        try {
                            GoogleSignInAccount account = task.getResult(ApiException.class);
                            if (account != null && account.getIdToken() != null) {
                                firebaseAuthWithGoogle(account.getIdToken(), account.getDisplayName(), account.getEmail());
                            } else {
                                Toast.makeText(this, "Google Sign-In did not return an ID token.", Toast.LENGTH_LONG).show();
                            }
                        } catch (ApiException e) {
                            String msg = e.getStatusCode() == 10
                                    ? "Google Sign-In setup error (code 10): add app SHA-1 to Firebase Console."
                                    : "Google Sign-In failed (" + e.getStatusCode() + "): " + e.getMessage();
                            Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                        }
                    } else if (result.getResultCode() != RESULT_CANCELED) {
                        Toast.makeText(this, "Google Sign-In was interrupted. Please try again.", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        if (btnGoogleSignIn != null) {
            btnGoogleSignIn.setOnClickListener(v -> googleSignInLauncher.launch(googleSignInClient.getSignInIntent()));
        }

        // Firebase email/password login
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

    private void firebaseAuthWithGoogle(String idToken, String displayName, String email) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        FirebaseHelper.getInstance().loginWithCredential(credential, task -> {
            if (task.isSuccessful()) {
                FirebaseHelper.getInstance().getUserProfile(profileTask -> {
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
                        Toast.makeText(activity_login.this, "Welcome back!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(activity_login.this, activity_dashboard.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        Intent intent = new Intent(activity_login.this, activity_business_registration.class);
                        intent.putExtra("IS_GOOGLE_SIGNUP", true);
                        intent.putExtra("SIGNUP_NAME", displayName != null ? displayName : "");
                        intent.putExtra("SIGNUP_EMAIL", email != null ? email : "");
                        startActivity(intent);
                    }
                });
            } else {
                String msg = task.getException() != null ? task.getException().getMessage() : "Google login failed.";
                Toast.makeText(activity_login.this, msg, Toast.LENGTH_LONG).show();
            }
        });
    }
}
