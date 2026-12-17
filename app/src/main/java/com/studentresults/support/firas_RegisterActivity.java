package com.studentresults.support;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class firas_RegisterActivity extends AppCompatActivity {

    private EditText etName;
    private EditText etEmail;
    private EditText etPassword;
    private RadioGroup rgRole;
    private DataBaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.firas_activity_register);

        dbHelper = new DataBaseHelper(this);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        rgRole = findViewById(R.id.rgRole);

        MaterialButton btnRegister = findViewById(R.id.btnRegister);
        btnRegister.setOnClickListener(v -> attemptRegister());
    }

    private void attemptRegister() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (TextUtils.isEmpty(name)) {
            etName.setError(getString(R.string.error_field_required));
            return;
        }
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
        if (dbHelper.emailExiste(email)) {
            etEmail.setError(getString(R.string.error_email_exists));
            return;
        }

        String role = rgRole.getCheckedRadioButtonId() == R.id.rbTeacher
                ? DataBaseHelper.ROLE_TEACHER : DataBaseHelper.ROLE_STUDENT;
        long resultat = dbHelper.ajouterUtilisateur(name, email, password, role);
        if (resultat == -1) {
            Toast.makeText(this, getString(R.string.error_register_failed), Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, firas_LoginActivity.class);
        intent.putExtra(firas_LoginActivity.EXTRA_EMAIL, email);
        startActivity(intent);
        finish();
    }
}
