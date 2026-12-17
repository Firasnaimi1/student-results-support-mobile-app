package com.studentresults.support;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class bilal_SupportRequestActivity extends AppCompatActivity {

    private DataBaseHelper dbHelper;
    private SessionManager session;
    private AutoCompleteTextView actvSubject;
    private EditText etRemark;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.bilal_activity_support_request);

        session = new SessionManager(this);
        if (!session.guard(this, false)) {
            return;
        }

        dbHelper = new DataBaseHelper(this);

        actvSubject = findViewById(R.id.actvSubject);
        actvSubject.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, AppRepository.SUBJECTS));
        actvSubject.setThreshold(1);

        etRemark = findViewById(R.id.etRemark);
        email = session.email();

        findViewById(R.id.btnSendRequest).setOnClickListener(v -> envoyerDemande());
        findViewById(R.id.btnMySchedule).setOnClickListener(v -> {
            startActivity(new Intent(this, bilal_SupportScheduleActivity.class));
            finish();
        });
        findViewById(R.id.btnLogout).setOnClickListener(v -> session.logout(this));
    }

    private void envoyerDemande() {
        String subject = actvSubject.getText().toString().trim();
        String remark = etRemark.getText().toString().trim();

        if (TextUtils.isEmpty(subject)) {
            actvSubject.setError(getString(R.string.error_field_required));
            return;
        }
        if (TextUtils.isEmpty(remark)) {
            etRemark.setError(getString(R.string.error_field_required));
            return;
        }

        String etudiant = TextUtils.isEmpty(email) ? getString(R.string.hint_student) : email;
        long resultat = dbHelper.ajouterDemande(etudiant, subject, remark);
        if (resultat == -1) {
            Toast.makeText(this, getString(R.string.error_register_failed), Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, bilal_SupportScheduleActivity.class);
        if (email != null) {
            intent.putExtra(firas_LoginActivity.EXTRA_EMAIL, email);
        }
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }
}
