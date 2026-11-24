package com.example.spoonful;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.spoonful.Model.User;
import com.example.spoonful.persistance.UserPersistant;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private MaterialButton btnLogin, btnGoogle, tvForgotPassword, tvGoRegister;
    private TextInputLayout tilEmail, tilPassword;
    private EditText etEmail, etPassword;
    private LinearProgressIndicator progress;
    private UserPersistant userPersistant;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        userPersistant = new UserPersistant(this);

        tilEmail         = findViewById(R.id.tilEmail);
        tilPassword      = findViewById(R.id.tilPassword);
        etEmail          = findViewById(R.id.etEmail);
        etPassword       = findViewById(R.id.etPassword);
        btnLogin         = findViewById(R.id.btnLogin);
        btnGoogle        = findViewById(R.id.btnGoogle);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvGoRegister     = findViewById(R.id.tvGoRegister);
        progress         = findViewById(R.id.progress);

        TextWatcher clearErrorWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (tilEmail != null) tilEmail.setError(null);
                if (tilPassword != null) tilPassword.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };
        if (etEmail != null) etEmail.addTextChangedListener(clearErrorWatcher);
        if (etPassword != null) etPassword.addTextChangedListener(clearErrorWatcher);

        if (btnLogin != null) {
            btnLogin.setOnClickListener(v -> performLogin());
        }

        if (btnGoogle != null) {
            btnGoogle.setOnClickListener(v -> {
                // TODO: Integrate Google Sign-In
                Toast.makeText(this, "Connexion avec Google à venir", Toast.LENGTH_SHORT).show();
            });
        }

        if (tvForgotPassword != null) {
            tvForgotPassword.setOnClickListener(v -> {
                // TODO: Handle forgot password flow
                Toast.makeText(this, R.string.login_forgot, Toast.LENGTH_SHORT).show();
            });
        }

        if (tvGoRegister != null) {
            tvGoRegister.setOnClickListener(v -> {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }

    private void performLogin() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";

        if (tilEmail != null) tilEmail.setError(null);
        if (tilPassword != null) tilPassword.setError(null);

        boolean hasError = false;

        if (email.isEmpty()) {
            if (tilEmail != null) tilEmail.setError(getString(R.string.msg_champs_vides));
            hasError = true;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            if (tilEmail != null) tilEmail.setError(getString(R.string.msg_email_invalide));
            hasError = true;
        }

        if (password.isEmpty()) {
            if (tilPassword != null) tilPassword.setError(getString(R.string.msg_champs_vides));
            hasError = true;
        }

        if (hasError) {
            return;
        }

        if (progress != null) {
            progress.setVisibility(View.VISIBLE);
        }

        User user = userPersistant.findByEmail(email);
        if (user == null) {
            if (progress != null) progress.setVisibility(View.GONE);
            if (tilEmail != null) tilEmail.setError(getString(R.string.msg_email_inconnu));
            return;
        }

        if (!PasswordUtils.verifyPassword(password, user.getPassword())){
            if (progress != null) progress.setVisibility(View.GONE);
            if (tilPassword != null) tilPassword.setError(getString(R.string.msg_connexion_ko));
            return;
        }

        if (progress != null) {
            progress.setVisibility(View.GONE);
        }

        Toast.makeText(this, R.string.msg_connexion_ok, Toast.LENGTH_SHORT).show();
        SessionManager sessionManager = new SessionManager(this);
        sessionManager.createSession(email);
        String address = userPersistant.getUserAddress(user.getEmail());
        boolean onboardingDone = userPersistant.isOnboardingDone();

        Intent intent;
        if (address == null || address.isEmpty() || !onboardingDone) {
            intent = new Intent(LoginActivity.this, LocationActivity.class);
        } else {
            intent = new Intent(LoginActivity.this, HomeActivity.class);
        }
        intent.putExtra("prenom", user.getPrenom());
        intent.putExtra("email", user.getEmail());
        startActivity(intent);
        finish();
    }
}