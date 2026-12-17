package com.studentresults.support;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AddResultActivity extends AppCompatActivity {

    private DataBaseHelper databaseHelper;
    private SessionManager session;
    private AddedResultAdapter adapter;
    private final List<DataBaseHelper.Utilisateur> students = new ArrayList<>();
    private final List<String> studentLabels = new ArrayList<>();
    private ArrayAdapter<String> studentAdapter;
    private AutoCompleteTextView actvStudent;
    private AutoCompleteTextView actvSubject;
    private EditText etGrade;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.malak_activity_add_result);

        session = new SessionManager(this);
        if (!session.guard(this, true)) {
            return;
        }

        databaseHelper = new DataBaseHelper(this);

        actvStudent = findViewById(R.id.actvStudent);
        studentAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, studentLabels);
        actvStudent.setAdapter(studentAdapter);
        actvStudent.setThreshold(1);
        loadStudents();

        actvSubject = findViewById(R.id.actvSubject);
        actvSubject.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, AppRepository.SUBJECTS));
        actvSubject.setThreshold(1);

        etGrade = findViewById(R.id.etGrade);

        RecyclerView recyclerView = findViewById(R.id.rvAddedResults);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AddedResultAdapter();
        recyclerView.setAdapter(adapter);
        refreshResults();

        findViewById(R.id.btnSave).setOnClickListener(v -> saveResult());
        findViewById(R.id.btnBackToRequests).setOnClickListener(v -> {
            startActivity(new Intent(this, ManageSupportActivity.class));
            finish();
        });
        findViewById(R.id.btnLogout).setOnClickListener(v -> session.logout(this));
    }

    private void loadStudents() {
        students.clear();
        studentLabels.clear();
        for (DataBaseHelper.Utilisateur utilisateur : databaseHelper.getEtudiants()) {
            students.add(utilisateur);
            studentLabels.add(utilisateur.nom + " (" + utilisateur.email + ")");
        }
        studentAdapter.notifyDataSetChanged();
    }

    private void saveResult() {
        String student = actvStudent.getText().toString().trim();
        String subject = actvSubject.getText().toString().trim();
        String gradeText = etGrade.getText().toString().trim().replace(',', '.');

        if (TextUtils.isEmpty(student)) {
            actvStudent.setError(getString(R.string.f3_error_required));
            return;
        }
        int studentIndex = studentLabels.indexOf(student);
        if (studentIndex < 0) {
            actvStudent.setError(getString(R.string.error_unknown_student));
            return;
        }
        if (TextUtils.isEmpty(subject)) {
            actvSubject.setError(getString(R.string.f3_error_required));
            return;
        }
        if (TextUtils.isEmpty(gradeText)) {
            etGrade.setError(getString(R.string.f3_error_required));
            return;
        }

        double value;
        try {
            value = Double.parseDouble(gradeText);
        } catch (NumberFormatException e) {
            etGrade.setError(getString(R.string.f3_error_grade_range));
            return;
        }
        if (value < 0 || value > 20) {
            etGrade.setError(getString(R.string.f3_error_grade_range));
            return;
        }

        DataBaseHelper.Utilisateur utilisateur = students.get(studentIndex);
        long id = databaseHelper.ajouterResultat(utilisateur.nom, subject, value, utilisateur.email);
        if (id == -1) {
            Toast.makeText(this, getString(R.string.f3_error_save), Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, getString(R.string.f3_success_saved), Toast.LENGTH_SHORT).show();
        finish();
    }

    private void refreshResults() {
        adapter.submit(databaseHelper.getResults());
    }

    @Override
    protected void onDestroy() {
        if (databaseHelper != null) {
            databaseHelper.close();
        }
        super.onDestroy();
    }

    private static final class AddedResultAdapter extends RecyclerView.Adapter<AddedResultAdapter.ViewHolder> {
        private final List<DataBaseHelper.Result> results = new ArrayList<>();

        void submit(List<DataBaseHelper.Result> newResults) {
            results.clear();
            results.addAll(newResults);
            notifyDataSetChanged();
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.malak_item_added_result, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            DataBaseHelper.Result result = results.get(position);
            String value = String.format(Locale.FRANCE, "%.1f", result.grade);
            holder.student.setText(result.student);
            holder.subject.setText(result.subject);
            holder.grade.setText(holder.itemView.getContext()
                    .getString(R.string.grade_format, value));
        }

        @Override
        public int getItemCount() {
            return results.size();
        }

        static final class ViewHolder extends RecyclerView.ViewHolder {
            final TextView student;
            final TextView subject;
            final TextView grade;

            ViewHolder(View itemView) {
                super(itemView);
                student = itemView.findViewById(R.id.tvStudentName);
                subject = itemView.findViewById(R.id.tvSubject);
                grade = itemView.findViewById(R.id.tvGrade);
            }
        }
    }
}
