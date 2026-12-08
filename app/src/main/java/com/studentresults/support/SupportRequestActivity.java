package com.studentresults.support;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class SupportRequestActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.bilal_activity_support_request);

        AutoCompleteTextView actvSubject = findViewById(R.id.actvSubject);
        actvSubject.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, AppRepository.SUBJECTS));
        actvSubject.setThreshold(1);

        EditText etRemark = findViewById(R.id.etRemark);
        String email = getIntent().getStringExtra(firas_LoginActivity.EXTRA_EMAIL);

        findViewById(R.id.btnSendRequest).setOnClickListener(v -> {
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

            String student = TextUtils.isEmpty(email) ? getString(R.string.hint_student) : email;
            AppRepository.addRequest(new AppRepository.SupportRequest(student, subject, remark));

            Intent intent = new Intent(this, SupportScheduleActivity.class);
            if (email != null) {
                intent.putExtra(firas_LoginActivity.EXTRA_EMAIL, email);
            }
            startActivity(intent);
            finish();
        });
    }
}

