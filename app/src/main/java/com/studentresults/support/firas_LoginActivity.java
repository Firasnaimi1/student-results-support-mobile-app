package com.studentresults.support;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class firas_LoginActivity extends AppCompatActivity {
    public static final String EXTRA_EMAIL = "email";

    private EditText etEmail;
    private EditText etPassword;
    private DataBaseHelper dbHelper;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.firas_activity_login);

        dbHelper = new DataBaseHelper(this);
        session = new SessionManager(this);
        if (session.isLoggedIn()) {
            redirectByRole();
            finish();
            return;
        }
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        String email = getIntent().getStringExtra(EXTRA_EMAIL);
        if (!TextUtils.isEmpty(email)) {
            etEmail.setText(email);
            etEmail.setSelection(email.length());
        }

        MaterialButton btnLogin = findViewById(R.id.btnLogin);
        btnLogin.setOnClickListener(v -> attemptLogin());

        findViewById(R.id.tvCreateAccount).setOnClickListener(v ->
                startActivity(new Intent(this, firas_RegisterActivity.class)));
    }

    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (TextUtils.isEmpty(email)) {
            etEmail.setError(getString(R.string.error_field_required));
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError(getString(R.string.error_invalid_email));
            return;
        }
        if (TextUtils.isEmpty(password)) {
            etPassword.setError(getString(R.string.error_field_required));
            return;
        }

        if (!dbHelper.verifierUtilisateur(email, password)) {
            Toast.makeText(this, getString(R.string.error_login_failed), Toast.LENGTH_SHORT).show();
            return;
        }

        String role = dbHelper.getRole(email);
        if (role == null) {
            role = DataBaseHelper.ROLE_STUDENT;
        }
        session.save(email, role);
        redirectByRole();
        finish();
    }

    private void redirectByRole() {
        Class<?> destination = session.isTeacher()
                ? ManageSupportActivity.class : ResultsActivity.class;
        Intent intent = new Intent(this, destination);
        intent.putExtra(EXTRA_EMAIL, session.email());
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }
}
