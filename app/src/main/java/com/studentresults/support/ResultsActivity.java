package com.studentresults.support;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.List;
import java.util.Locale;

public class ResultsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.sara_activity_results);

        String email = getIntent().getStringExtra(firas_LoginActivity.EXTRA_EMAIL);
        String average = String.format(Locale.FRANCE, "%.1f", AppRepository.average());

        TextView tvAverage = findViewById(R.id.tvAverage);
        tvAverage.setText(getString(R.string.grade_format, average));

        LinearProgressIndicator progress = findViewById(R.id.progressAcademic);
        progress.setProgress((int) Math.round(AppRepository.average() * 5));

        RecyclerView recyclerView = findViewById(R.id.rvResults);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(new GradeAdapter(AppRepository.grades()));

        findViewById(R.id.btnRequestSupport).setOnClickListener(v -> {
            Intent intent = new Intent(this, SupportRequestActivity.class);
            if (email != null) {
                intent.putExtra(firas_LoginActivity.EXTRA_EMAIL, email);
            }
            startActivity(intent);
        });
    }

    private static final class GradeAdapter extends RecyclerView.Adapter<GradeAdapter.ViewHolder> {
        private final List<AppRepository.Grade> grades;

        GradeAdapter(List<AppRepository.Grade> grades) {
            this.grades = grades;
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.sara_item_result, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            AppRepository.Grade grade = grades.get(position);
            String value = String.format(Locale.FRANCE, "%.1f", grade.value);
            holder.subject.setText(grade.subject);
            holder.grade.setText(holder.itemView.getContext()
                    .getString(R.string.grade_format, value));
            holder.progress.setProgress((int) Math.round(grade.value));
        }

        @Override
        public int getItemCount() {
            return grades.size();
        }

        static final class ViewHolder extends RecyclerView.ViewHolder {
            final TextView subject;
            final TextView grade;
            final LinearProgressIndicator progress;

            ViewHolder(View itemView) {
                super(itemView);
                subject = itemView.findViewById(R.id.tvSubject);
                grade = itemView.findViewById(R.id.tvGrade);
                progress = itemView.findViewById(R.id.pbGrade);
            }
        }
    }
}

