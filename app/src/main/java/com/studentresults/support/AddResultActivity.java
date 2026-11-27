package com.studentresults.support;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class AddResultActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.malak_activity_add_result);

        AutoCompleteTextView actvStudent = findViewById(R.id.actvStudent);
        actvStudent.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, AppRepository.STUDENTS));
        actvStudent.setThreshold(1);

        AutoCompleteTextView actvSubject = findViewById(R.id.actvSubject);
        actvSubject.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, AppRepository.SUBJECTS));
        actvSubject.setThreshold(1);

        EditText etGrade = findViewById(R.id.etGrade);

        RecyclerView recyclerView = findViewById(R.id.rvAddedResults);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        AddedResultAdapter adapter = new AddedResultAdapter(AppRepository.grades());
        recyclerView.setAdapter(adapter);

        findViewById(R.id.btnSave).setOnClickListener(v -> {
            String student = actvStudent.getText().toString().trim();
            String subject = actvSubject.getText().toString().trim();
            String gradeText = etGrade.getText().toString().trim().replace(',', '.');

            if (TextUtils.isEmpty(student)) {
                actvStudent.setError(getString(R.string.error_field_required));
                return;
            }
            if (TextUtils.isEmpty(subject)) {
                actvSubject.setError(getString(R.string.error_field_required));
                return;
            }
            if (TextUtils.isEmpty(gradeText)) {
                etGrade.setError(getString(R.string.error_field_required));
                return;
            }

            double value;
            try {
                value = Double.parseDouble(gradeText);
            } catch (NumberFormatException e) {
                etGrade.setError(getString(R.string.error_grade_range));
                return;
            }
            if (value < 0 || value > 20) {
                etGrade.setError(getString(R.string.error_grade_range));
                return;
            }

            AppRepository.addGrade(new AppRepository.Grade(student, subject, value));
            adapter.notifyItemInserted(AppRepository.grades().size() - 1);
            finish();
        });
    }

    private static final class AddedResultAdapter extends RecyclerView.Adapter<AddedResultAdapter.ViewHolder> {
        private final List<AppRepository.Grade> grades;

        AddedResultAdapter(List<AppRepository.Grade> grades) {
            this.grades = grades;
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.malak_item_added_result, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            AppRepository.Grade grade = grades.get(position);
            String value = String.format(Locale.FRANCE, "%.1f", grade.value);
            holder.student.setText(grade.student);
            holder.subject.setText(grade.subject);
            holder.grade.setText(holder.itemView.getContext()
                    .getString(R.string.grade_format, value));
        }

        @Override
        public int getItemCount() {
            return grades.size();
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
