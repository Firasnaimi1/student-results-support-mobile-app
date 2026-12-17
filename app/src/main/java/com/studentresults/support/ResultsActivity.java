package com.studentresults.support;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.Locale;

/**
 * F2 - Consultation des résultats scolaires (interface étudiant).
 *
 * Contraintes du chapitre SQLite respectées :
 *  - SQLiteDatabase obtenu via firas_DatabaseHelper.getReadableDatabase() ;
 *  - Cursor pour parcourir les résultats ;
 *  - SimpleCursorAdapter (+ ViewBinder) pour alimenter la ListView ;
 *  - ProgressBar affichée pendant le chargement dans un Thread séparé.
 */
public class ResultsActivity extends AppCompatActivity {

    /** Clé prévue par le design document (LoginActivity -> ResultsActivity). */
    private static final String EXTRA_STUDENT_ID = "student_id";
    /** Clé conservée pour rester compatible avec la connexion actuelle. */
    private static final String EXTRA_EMAIL = "email";

    /*
     * Table des résultats de F2.
     * firas_DatabaseHelper (F1) ne crée encore que la table "utilisateur".
     * On crée donc "resultat" de façon défensive dans la même base, sans
     * modifier firas_DatabaseHelper.java. Si Firas ajoute cette table plus
     * tard, le "CREATE TABLE IF NOT EXISTS" restera sans effet.
     */
    private static final String TABLE_RESULTAT = "resultat";
    private static final String COL_ID = "id";
    private static final String COL_STUDENT_ID = "student_id";
    private static final String COL_MATIERE = "matiere";
    private static final String COL_NOTE = "note";

    /** SimpleCursorAdapter exige une colonne nommée exactement "_id". */
    private static final String COL_ID_ALIAS = "_id";

    private static final String[] FROM = {COL_MATIERE, COL_NOTE};
    private static final int[] TO = {R.id.tvSubject, R.id.tvGrade};

    private firas_DatabaseHelper databaseHelper;
    private Cursor resultsCursor;
    private SimpleCursorAdapter adapter;

    private ListView listView;
    private ProgressBar progressLoading;
    private TextView tvAverage;
    private LinearProgressIndicator progressAcademic;

    private String studentKey;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.sara_activity_results);

        // 1) Récupération de l'identifiant étudiant envoyé par LoginActivity.
        studentKey = getIntent().getStringExtra(EXTRA_STUDENT_ID);
        email = getIntent().getStringExtra(EXTRA_EMAIL);
        if (TextUtils.isEmpty(studentKey)) {
            // Compatibilité avec la connexion actuelle qui envoie encore l'email.
            studentKey = email;
        }
        if (TextUtils.isEmpty(studentKey)) {
            studentKey = "etudiant_demo";
        }

        tvAverage = findViewById(R.id.tvAverage);
        progressAcademic = findViewById(R.id.progressAcademic);
        listView = findViewById(R.id.lvResults);
        progressLoading = findViewById(R.id.progressLoading);

        findViewById(R.id.btnRequestSupport).setOnClickListener(v -> {
            Intent intent = new Intent(this, SupportRequestActivity.class);
            intent.putExtra(EXTRA_STUDENT_ID, studentKey);
            if (!TextUtils.isEmpty(email)) {
                intent.putExtra(EXTRA_EMAIL, email);
            }
            startActivity(intent);
        });

        loadResults();
    }

    /** Charge les résultats dans un Thread (multithreading) avec ProgressBar visible. */
    private void loadResults() {
        progressLoading.setVisibility(View.VISIBLE);
        listView.setVisibility(View.INVISIBLE);

        new Thread(() -> {
            Cursor cursor = null;
            double average = 0;
            try {
                // 2) Accès à la base SQLite gérée par firas_DatabaseHelper.
                databaseHelper = new firas_DatabaseHelper(getApplicationContext());
                SQLiteDatabase db = databaseHelper.getReadableDatabase();

                ensureResultsTable(db);
                seedResultsIfEmpty(db, studentKey);

                // 3) Cursor filtré sur l'étudiant connecté.
                cursor = db.query(
                        TABLE_RESULTAT,
                        new String[]{COL_ID + " AS " + COL_ID_ALIAS, COL_MATIERE, COL_NOTE},
                        COL_STUDENT_ID + " = ?",
                        new String[]{studentKey},
                        null,
                        null,
                        COL_ID + " ASC");

                average = computeAverage(cursor);

                final Cursor loadedCursor = cursor;
                final double loadedAverage = average;
                runOnUiThread(() -> showResults(loadedCursor, loadedAverage));
            } catch (Exception e) {
                if (cursor != null) {
                    cursor.close();
                }
                runOnUiThread(() -> showError(e));
            }
        }, "results-loader").start();
    }

    /** Retour sur le thread UI : mise à jour de la moyenne et de la ListView. */
    private void showResults(Cursor cursor, double average) {
        if (isFinishing() || isDestroyed()) {
            cursor.close();
            return;
        }

        resultsCursor = cursor;

        String averageText = String.format(Locale.FRANCE, "%.1f", average);
        tvAverage.setText(getString(R.string.grade_format, averageText));

        // Barre de progression académique : moyenne sur 20 ramenée sur 100.
        progressAcademic.setProgress((int) Math.round(average * 5));

        // 4) SimpleCursorAdapter : matiere -> tvSubject, note -> tvGrade.
        adapter = new SimpleCursorAdapter(this, R.layout.sara_item_result,
                resultsCursor, FROM, TO, 0);
        adapter.setViewBinder(new SimpleCursorAdapter.ViewBinder() {
            @Override
            public boolean setViewValue(View view, Cursor cursor, int columnIndex) {
                if (columnIndex != cursor.getColumnIndexOrThrow(COL_NOTE)) {
                    return false;
                }

                // Formatage de la note et mise à jour de la barre de la ligne.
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

        listView.setAdapter(adapter);
        progressLoading.setVisibility(View.GONE);
        listView.setVisibility(View.VISIBLE);
    }

    private void showError(Exception e) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        Log.e("ResultsActivity", "Erreur lors du chargement des résultats", e);
        progressLoading.setVisibility(View.GONE);
        listView.setVisibility(View.VISIBLE);
        tvAverage.setText(getString(R.string.grade_format, "0,0"));
        progressAcademic.setProgress(0);
        Toast.makeText(this, "Impossible de charger les résultats", Toast.LENGTH_LONG).show();
    }

    /** Crée la table des résultats si elle n'existe pas encore dans la base Firas. */
    private static void ensureResultsTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_RESULTAT + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_STUDENT_ID + " TEXT NOT NULL, "
                + COL_MATIERE + " TEXT NOT NULL, "
                + COL_NOTE + " REAL NOT NULL)");
    }

    /** Insère quelques notes de démonstration pour un étudiant qui n'en a aucune. */
    private static void seedResultsIfEmpty(SQLiteDatabase db, String studentKey) {
        Cursor count = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_RESULTAT
                        + " WHERE " + COL_STUDENT_ID + " = ?",
                new String[]{studentKey});
        boolean empty;
        try {
            empty = count.moveToFirst() && count.getLong(0) == 0;
        } finally {
            count.close();
        }
        if (!empty) {
            return;
        }

        insertResult(db, studentKey, "Mathématiques", 15.5);
        insertResult(db, studentKey, "Français", 13.0);
        insertResult(db, studentKey, "Physique-Chimie", 14.5);
    }

    private static void insertResult(SQLiteDatabase db, String studentKey,
                                     String matiere, double note) {
        ContentValues values = new ContentValues();
        values.put(COL_STUDENT_ID, studentKey);
        values.put(COL_MATIERE, matiere);
        values.put(COL_NOTE, note);
        db.insert(TABLE_RESULTAT, null, values);
    }

    /** Calcule la moyenne sur 20 à partir du Cursor, puis le replace au début. */
    private static double computeAverage(Cursor cursor) {
        if (cursor == null || cursor.getCount() == 0) {
            return 0;
        }

        int noteIndex = cursor.getColumnIndexOrThrow(COL_NOTE);
        double total = 0;
        int count = 0;
        while (cursor.moveToNext()) {
            total += cursor.getDouble(noteIndex);
            count++;
        }
        cursor.moveToFirst();
        return count == 0 ? 0 : total / count;
    }

    @Override
    protected void onDestroy() {
        if (adapter != null) {
            adapter.changeCursor(null);
        }
        if (resultsCursor != null) {
            resultsCursor.close();
        }
        if (databaseHelper != null) {
            databaseHelper.close();
        }
        super.onDestroy();
    }
}
