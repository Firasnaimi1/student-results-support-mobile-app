package com.studentresults.support;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.Locale;

public class ResultsActivity extends AppCompatActivity {

    private sara_DatabaseHelper databaseHelper;
    private Cursor resultsCursor;
    private SimpleCursorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.sara_activity_results);

        String email = getIntent().getStringExtra(firas_LoginActivity.EXTRA_EMAIL);

        databaseHelper = new sara_DatabaseHelper(this);

        double average = databaseHelper.moyenneGenerale();
        String averageText = String.format(Locale.FRANCE, "%.1f", average);
        TextView tvAverage = findViewById(R.id.tvAverage);
        tvAverage.setText(getString(R.string.grade_format, averageText));

        LinearProgressIndicator progress = findViewById(R.id.progressAcademic);
        progress.setProgress((int) Math.round(average * 5));

        resultsCursor = databaseHelper.listeResultats();
        String[] from = {sara_DatabaseHelper.COL_MATIERE, sara_DatabaseHelper.COL_NOTE};
        int[] to = {R.id.tvSubject, R.id.tvGrade};

        adapter = new SimpleCursorAdapter(this, R.layout.sara_item_result,
                resultsCursor, from, to, 0);

        adapter.setViewBinder(new SimpleCursorAdapter.ViewBinder() {
            @Override
            public boolean setViewValue(View view, Cursor cursor, int columnIndex) {
                if (columnIndex != cursor.getColumnIndexOrThrow(sara_DatabaseHelper.COL_NOTE)) {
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

        findViewById(R.id.btnRequestSupport).setOnClickListener(v -> {
            Intent intent = new Intent(this, bilal_SupportRequestActivity.class);
            if (email != null) {
                intent.putExtra(firas_LoginActivity.EXTRA_EMAIL, email);
            }
            startActivity(intent);
        });
    }

    @Override
    protected void onDestroy() {
        if (resultsCursor != null) resultsCursor.close();
        if (databaseHelper != null) databaseHelper.close();
        super.onDestroy();
    }
}
