package com.example.spoonful;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.spoonful.Model.User;
import com.example.spoonful.persistance.UserPersistant;

public class RegisterActivity extends AppCompatActivity {
    private UserPersistant userPersistant;
    private EditText etNom, etPrenom, etEmail, etPassword, etConfirm;
    private Button btnRegister;
    private TextView tvGoLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etNom       = findViewById(R.id.etNom);
        etPrenom    = findViewById(R.id.etPrenom);
        etEmail     = findViewById(R.id.etEmail);
        etPassword  = findViewById(R.id.etPassword);
        etConfirm   = findViewById(R.id.etConfirm);
        btnRegister = findViewById(R.id.btnRegister);
        tvGoLogin   = findViewById(R.id.tvGoLogin);

        userPersistant = new UserPersistant(this);

        btnRegister.setOnClickListener(v -> {
            String nom     = etNom.getText().toString().trim();
            String prenom  = etPrenom.getText().toString().trim();
            String mail    = etEmail.getText().toString().trim();
            String pass    = etPassword.getText().toString().trim();
            String confirm = etConfirm.getText().toString().trim();

            if (nom.isEmpty() || prenom.isEmpty() || mail.isEmpty()
                    || pass.isEmpty() || confirm.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }


            if (!Patterns.EMAIL_ADDRESS.matcher(mail).matches()) {
                Toast.makeText(this, "Adresse e-mail invalide", Toast.LENGTH_SHORT).show();
                return;
            }

            if (userPersistant.emailExiste(mail)) {
                Toast.makeText(this, "Email existe déjà", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!pass.equals(confirm)) {
                Toast.makeText(this, "Les mots de passe ne correspondent pas", Toast.LENGTH_SHORT).show();
                return;
            }

            long id = userPersistant.ajouterUser(new User(nom, prenom, mail, pass));

            if (id > 0) {
                // Save session so user stays logged in
                SessionManager sessionManager = new SessionManager(this);
                sessionManager.createSession(mail);

                Toast.makeText(this, "Inscription réussie.", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(RegisterActivity.this, LocationActivity.class);
                intent.putExtra("email", mail);
                intent.putExtra("prenom", prenom);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Echec de l'ajout d'un utilisateur", Toast.LENGTH_SHORT).show();
            }
        });

        tvGoLogin.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }
}
