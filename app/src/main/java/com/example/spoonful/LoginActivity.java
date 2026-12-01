
package com.example.spoonful;

import android.content.Intent;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialException;
import androidx.credentials.exceptions.GetCredentialCancellationException;

import com.example.spoonful.Model.User;
import com.example.spoonful.persistance.UserPersistant;
import com.google.android.libraries.identity.googleid.GetGoogleIdOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

import java.util.UUID;

public class LoginActivity extends AppCompatActivity {

    private MaterialButton btnLogin, btnGoogle, tvForgotPassword, tvGoRegister;
    private TextInputLayout tilEmail, tilPassword;
    private EditText etEmail, etPassword;
    private LinearProgressIndicator progress;

    private UserPersistant userPersistant;
    private FirebaseAuth firebaseAuth;
    private CredentialManager credentialManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        userPersistant = new UserPersistant(this);
        firebaseAuth = FirebaseAuth.getInstance();
        credentialManager = CredentialManager.create(this);

        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoogle = findViewById(R.id.btnGoogle);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvGoRegister = findViewById(R.id.tvGoRegister);
        progress = findViewById(R.id.progress);

        TextWatcher clearErrorWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (tilEmail != null) tilEmail.setError(null);
                if (tilPassword != null) tilPassword.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        };

        if (etEmail != null) {
            etEmail.addTextChangedListener(clearErrorWatcher);
        }

        if (etPassword != null) {
            etPassword.addTextChangedListener(clearErrorWatcher);
        }

        if (btnLogin != null) {
            btnLogin.setOnClickListener(v -> performLogin());
        }

        if (btnGoogle != null) {
            btnGoogle.setOnClickListener(v -> signInWithGoogle());
        }

        if (tvForgotPassword != null) {
            tvForgotPassword.setOnClickListener(v -> {
                Toast.makeText(this, R.string.login_forgot,
                        Toast.LENGTH_SHORT).show();
            });
        }

        if (tvGoRegister != null) {
            tvGoRegister.setOnClickListener(v -> {
                Intent intent = new Intent(LoginActivity.this,
                        RegisterActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }

    // =========================================================
    // EXISTING EMAIL/PASSWORD LOGIN
    // =========================================================

    private void performLogin() {

        String email = etEmail.getText() != null
                ? etEmail.getText().toString().trim() : "";

        String password = etPassword.getText() != null
                ? etPassword.getText().toString() : "";

        if (tilEmail != null) tilEmail.setError(null);
        if (tilPassword != null) tilPassword.setError(null);

        boolean hasError = false;

        if (email.isEmpty()) {
            if (tilEmail != null) {
                tilEmail.setError(getString(R.string.msg_champs_vides));
            }
            hasError = true;

        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            if (tilEmail != null) {
                tilEmail.setError(getString(R.string.msg_email_invalide));
            }
            hasError = true;
        }

        if (password.isEmpty()) {
            if (tilPassword != null) {
                tilPassword.setError(getString(R.string.msg_champs_vides));
            }
            hasError = true;
        }

        if (hasError) return;

        showProgress(true);

        User user = userPersistant.findByEmail(email);

        if (user == null) {
            showProgress(false);

            if (tilEmail != null) {
                tilEmail.setError(getString(R.string.msg_email_inconnu));
            }
            return;
        }

        if (!PasswordUtils.verifyPassword(password, user.getPassword())) {
            showProgress(false);

            if (tilPassword != null) {
                tilPassword.setError(getString(R.string.msg_connexion_ko));
            }
            return;
        }

        showProgress(false);

        Toast.makeText(this, R.string.msg_connexion_ok,
                Toast.LENGTH_SHORT).show();

        openUserHome(user);
    }

    // =========================================================
    // GOOGLE SIGN-IN WITH CREDENTIAL MANAGER
    // =========================================================

    private void signInWithGoogle() {

        showProgress(true);

        GetGoogleIdOption googleIdOption =
                new GetGoogleIdOption.Builder()
                        .setFilterByAuthorizedAccounts(false)
                        .setServerClientId(
                                getString(R.string.google_web_client_id))
                        .setAutoSelectEnabled(false)
                        .build();

        GetCredentialRequest request =
                new GetCredentialRequest.Builder()
                        .addCredentialOption(googleIdOption)
                        .build();

        credentialManager.getCredentialAsync(
                this,
                request,
                new CancellationSignal(),
                ContextCompat.getMainExecutor(this),
                new CredentialManagerCallback<GetCredentialResponse,
                        GetCredentialException>() {

                    @Override
                    public void onResult(GetCredentialResponse result) {

                        Credential credential = result.getCredential();

                        if (credential instanceof CustomCredential
                                && GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                                .equals(credential.getType())) {

                            try {
                                CustomCredential customCredential =
                                        (CustomCredential) credential;

                                GoogleIdTokenCredential googleCredential =
                                        GoogleIdTokenCredential.createFrom(
                                                customCredential.getData());

                                String idToken = googleCredential.getIdToken();

                                authenticateWithFirebase(idToken);

                            } catch (Exception e) {
                                showProgress(false);

                                Toast.makeText(LoginActivity.this,
                                        "Erreur lors de la lecture du compte Google",
                                        Toast.LENGTH_LONG).show();
                            }

                        } else {
                            showProgress(false);

                            Toast.makeText(LoginActivity.this,
                                    "Type de compte non reconnu",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onError(GetCredentialException e) {

                        showProgress(false);

                        if (e instanceof GetCredentialCancellationException) {
                            Toast.makeText(LoginActivity.this,
                                    "Connexion annulée",
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(LoginActivity.this,
                                    "Impossible de se connecter avec Google : "
                                            + e.getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                }
        );
    }

    // =========================================================
    // FIREBASE AUTHENTICATION
    // =========================================================

    private void authenticateWithFirebase(String idToken) {

        AuthCredential firebaseCredential =
                GoogleAuthProvider.getCredential(idToken, null);

        firebaseAuth.signInWithCredential(firebaseCredential)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {

                        FirebaseUser firebaseUser =
                                firebaseAuth.getCurrentUser();

                        if (firebaseUser == null
                                || firebaseUser.getEmail() == null) {

                            showProgress(false);

                            Toast.makeText(this,
                                    "Impossible de récupérer votre compte Google",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        saveOrFindLocalUser(firebaseUser);

                    } else {

                        showProgress(false);

                        String message = task.getException() != null
                                ? task.getException().getMessage()
                                : "Erreur Firebase";

                        Toast.makeText(this,
                                "Échec de connexion : " + message,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    // =========================================================
    // SQLITE: FIND EXISTING USER OR CREATE A NEW ONE
    // =========================================================

    private void saveOrFindLocalUser(FirebaseUser firebaseUser) {

        String email = firebaseUser.getEmail();

        if (email == null || email.trim().isEmpty()) {
            showProgress(false);

            Toast.makeText(this,
                    "Adresse email Google introuvable",
                    Toast.LENGTH_LONG).show();
            return;
        }

        email = email.trim();

        // Check whether this Google email already exists in SQLite.
        User localUser = userPersistant.findByEmail(email);

        if (localUser == null) {

            String fullName = firebaseUser.getDisplayName();

            String prenom = "Google";
            String nom = "User";

            if (fullName != null && !fullName.trim().isEmpty()) {

                String[] nameParts = fullName.trim().split("\\s+", 2);

                prenom = nameParts[0];

                if (nameParts.length > 1) {
                    nom = nameParts[1];
                }
            }

            // SQLite requires a non-null password.
            // This random password is not known by the user.
            String temporaryPassword = UUID.randomUUID().toString();

            User newUser = new User(
                    nom,
                    prenom,
                    email,
                    temporaryPassword
            );

            // ajouterUser() hashes the password before saving it.
            long result = userPersistant.ajouterUser(newUser);

            if (result == -1) {
                showProgress(false);

                Toast.makeText(this,
                        "Impossible de créer votre profil local",
                        Toast.LENGTH_LONG).show();
                return;
            }

            // Retrieve the newly created SQLite user.
            localUser = userPersistant.findByEmail(email);
        }

        if (localUser == null) {
            showProgress(false);

            Toast.makeText(this,
                    "Impossible de récupérer votre profil",
                    Toast.LENGTH_LONG).show();
            return;
        }

        showProgress(false);

        Toast.makeText(this,
                "Connexion Google réussie",
                Toast.LENGTH_SHORT).show();

        openUserHome(localUser);
    }

    // =========================================================
    // COMMON NAVIGATION AFTER LOGIN
    // =========================================================

    private void openUserHome(User user) {

        String email = user.getEmail();

        SessionManager sessionManager = new SessionManager(this);
        sessionManager.createSession(email);

        String address = userPersistant.getUserAddress(email);

        // Check onboarding for this specific user.
        boolean onboardingDone =
                userPersistant.isOnboardingDone(email);

        Intent intent;

        if (address == null || address.trim().isEmpty()
                || !onboardingDone) {

            intent = new Intent(LoginActivity.this,
                    LocationActivity.class);

        } else {

            intent = new Intent(LoginActivity.this,
                    HomeActivity.class);
        }

        intent.putExtra("prenom", user.getPrenom());
        intent.putExtra("email", email);

        startActivity(intent);
        finish();
    }

    // =========================================================
    // PROGRESS INDICATOR
    // =========================================================

    private void showProgress(boolean visible) {

        if (progress != null) {
            progress.setVisibility(visible ? View.VISIBLE : View.GONE);
        }

        if (btnLogin != null) {
            btnLogin.setEnabled(!visible);
        }

        if (btnGoogle != null) {
            btnGoogle.setEnabled(!visible);
        }
    }
}
