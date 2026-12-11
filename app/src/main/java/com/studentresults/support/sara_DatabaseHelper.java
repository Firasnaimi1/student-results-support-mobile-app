package com.studentresults.support;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class sara_DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "results.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE_RESULTAT = "resultat";
    public static final String COL_ID = "id";
    public static final String COL_ETUDIANT = "etudiant";
    public static final String COL_MATIERE = "matiere";
    public static final String COL_NOTE = "note";

    /** SimpleCursorAdapter exige une colonne nommée exactement "_id". */
    public static final String COL_ID_ALIAS = "_id";

    public sara_DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_RESULTAT + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_ETUDIANT + " TEXT NOT NULL, "
                + COL_MATIERE + " TEXT NOT NULL, "
                + COL_NOTE + " REAL NOT NULL)";
        db.execSQL(sql);
        seedDemoData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESULTAT);
        onCreate(db);
    }

    private void seedDemoData(SQLiteDatabase db) {
        ajouterResultat(db, "Amine Benali", "Mathématiques", 15.5);
        ajouterResultat(db, "Amine Benali", "Français", 13.0);
        ajouterResultat(db, "Amine Benali", "Physique-Chimie", 14.5);
    }

    public long ajouterResultat(String etudiant, String matiere, double note) {
        SQLiteDatabase db = this.getWritableDatabase();
        return ajouterResultat(db, etudiant, matiere, note);
    }

    private long ajouterResultat(SQLiteDatabase db, String etudiant, String matiere, double note) {
        ContentValues values = new ContentValues();
        values.put(COL_ETUDIANT, etudiant);
        values.put(COL_MATIERE, matiere);
        values.put(COL_NOTE, note);
        return db.insert(TABLE_RESULTAT, null, values);
    }

    public Cursor listeResultats() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(
                TABLE_RESULTAT,
                new String[]{
                        COL_ID + " AS " + COL_ID_ALIAS,
                        COL_ETUDIANT,
                        COL_MATIERE,
                        COL_NOTE
                },
                null, null, null, null,
                COL_ID + " ASC");
    }

    public double moyenneGenerale() {
        double total = 0;
        int nombre = 0;
        Cursor cursor = listeResultats();
        int noteIndex = cursor.getColumnIndexOrThrow(COL_NOTE);
        while (cursor.moveToNext()) {
            total += cursor.getDouble(noteIndex);
            nombre++;
        }
        cursor.close();
        return nombre == 0 ? 0 : total / nombre;
    }
}
