package com.studentresults.support;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.Locale;

public class ResultsActivity extends AppCompatActivity {

    /** Clé de navigation (fiche de conception): identifiant de l'étudiant. */
    public static final String EXTRA_STUDENT_ID = "student_id";
    /** Clé de navigation (fiche de conception): matière choisie pour la demande de soutien. */
    public static final String EXTRA_SUBJECT = "matiere";

    private DataBaseHelper databaseHelper;
    private SessionManager session;
    private Cursor resultsCursor;
    private SimpleCursorAdapter adapter;
    private String selectedSubject;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.sara_activity_results);

        session = new SessionManager(this);
        if (!session.guard(this, false)) {
            return;
        }

        // Identifiant étudiant: extra "student_id" (fiche) > extra email > session.
        String email = getIntent().getStringExtra(firas_LoginActivity.EXTRA_EMAIL);
        if (TextUtils.isEmpty(email)) {
            email = session.email();
        }
        String studentId = getIntent().getStringExtra(EXTRA_STUDENT_ID);
        if (TextUtils.isEmpty(studentId)) {
            studentId = email;
        }
        final String studentIdentifier = studentId;
        final String studentEmail = email;

        databaseHelper = new DataBaseHelper(this);

        double average = databaseHelper.moyenneGenerale(email);
        String averageText = String.format(Locale.FRANCE, "%.1f", average);
        TextView tvAverage = findViewById(R.id.tvAverage);
        tvAverage.setText(getString(R.string.grade_format, averageText));

        LinearProgressIndicator progress = findViewById(R.id.progressAcademic);
        progress.setProgress((int) Math.round(average * 5));

        resultsCursor = databaseHelper.listeResultats(email);
        String[] from = {DataBaseHelper.COL_MATIERE, DataBaseHelper.COL_NOTE};
        int[] to = {R.id.tvSubject, R.id.tvGrade};

        adapter = new SimpleCursorAdapter(this, R.layout.sara_item_result,
                resultsCursor, from, to, 0);

        adapter.setViewBinder(new SimpleCursorAdapter.ViewBinder() {
            @Override
            public boolean setViewValue(View view, Cursor cursor, int columnIndex) {
                if (columnIndex != cursor.getColumnIndexOrThrow(DataBaseHelper.COL_NOTE)) {
                    return false;
                }
                double note = cursor.getDouble(columnIndex);
                String value = String.format(Locale.FRANCE, "%.1f", note);
                ((TextView) view).setText(getString(R.string.grade_format, value));

                View row = view;
                while (row != null) {
                    View bar = row.findViewById(R.id.pbGrade);
                    if (bar instanceof LinearProgressIndicator) {
                        ((LinearProgressIndicator) bar).setProgress((int) Math.round(note));
                        break;
                    }
                    row = row.getParent() instanceof View ? (View) row.getParent() : null;
                }
                return true;
            }
        });

        ListView listView = findViewById(R.id.lvResults);
        listView.setAdapter(adapter);
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Cursor cursor = (Cursor) parent.getItemAtPosition(position);
            if (cursor != null) {
                selectedSubject = cursor.getString(
                        cursor.getColumnIndexOrThrow(DataBaseHelper.COL_MATIERE));
                Toast.makeText(this, selectedSubject, Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.btnRequestSupport).setOnClickListener(v -> {
            if (TextUtils.isEmpty(selectedSubject)) {
                Toast.makeText(this, "Veuillez sélectionner une matière", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(this, bilal_SupportRequestActivity.class);
            if (!TextUtils.isEmpty(studentIdentifier)) {
                intent.putExtra(EXTRA_STUDENT_ID, studentIdentifier);
            }
            if (!TextUtils.isEmpty(studentEmail)) {
                intent.putExtra(firas_LoginActivity.EXTRA_EMAIL, studentEmail);
            }
            intent.putExtra(EXTRA_SUBJECT, selectedSubject);
            startActivity(intent);
        });

        findViewById(R.id.btnMySchedule).setOnClickListener(v -> {
            Intent intent = new Intent(this, bilal_SupportScheduleActivity.class);
            if (!TextUtils.isEmpty(studentEmail)) {
                intent.putExtra(firas_LoginActivity.EXTRA_EMAIL, studentEmail);
            }
            if (!TextUtils.isEmpty(studentIdentifier)) {
                intent.putExtra(EXTRA_STUDENT_ID, studentIdentifier);
            }
            startActivity(intent);
        });

        findViewById(R.id.btnLogout).setOnClickListener(v -> session.logout(this));
    }

    @Override
    protected void onDestroy() {
        if (resultsCursor != null) resultsCursor.close();
        if (databaseHelper != null) databaseHelper.close();
        super.onDestroy();
    }
}
