package com.studentresults.support;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class bilal_DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "support.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE_DEMANDE = "demande_soutien";
    public static final String COL_ID = "id";
    public static final String COL_ETUDIANT = "etudiant";
    public static final String COL_MATIERE = "matiere";
    public static final String COL_REMARQUE = "remarque";
    public static final String COL_STATUT = "statut";
    public static final String COL_DATE_SEANCE = "date_seance";
    public static final String COL_HEURE_SEANCE = "heure_seance";

    public static final String STATUT_EN_ATTENTE = "en_attente";
    public static final String STATUT_ACCEPTEE = "acceptee";
    public static final String STATUT_REFUSEE = "refusee";

    public bilal_DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_DEMANDE + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_ETUDIANT + " TEXT NOT NULL, "
                + COL_MATIERE + " TEXT NOT NULL, "
                + COL_REMARQUE + " TEXT NOT NULL, "
                + COL_STATUT + " TEXT NOT NULL DEFAULT '" + STATUT_EN_ATTENTE + "', "
                + COL_DATE_SEANCE + " TEXT, "
                + COL_HEURE_SEANCE + " TEXT)";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DEMANDE);
        onCreate(db);
    }

    public long ajouterDemande(String etudiant, String matiere, String remarque) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ETUDIANT, etudiant);
        values.put(COL_MATIERE, matiere);
        values.put(COL_REMARQUE, remarque);
        values.put(COL_STATUT, STATUT_EN_ATTENTE);
        values.putNull(COL_DATE_SEANCE);
        values.putNull(COL_HEURE_SEANCE);
        long resultat = db.insert(TABLE_DEMANDE, null, values);
        db.close();
        return resultat;
    }

    public List<Demande> getToutesLesDemandes() {
        List<Demande> demandes = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_DEMANDE,
                null,
                null, null, null, null,
                COL_ID + " DESC");
        while (cursor.moveToNext()) {
            Demande d = new Demande();
            d.id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID));
            d.etudiant = cursor.getString(cursor.getColumnIndexOrThrow(COL_ETUDIANT));
            d.matiere = cursor.getString(cursor.getColumnIndexOrThrow(COL_MATIERE));
            d.remarque = cursor.getString(cursor.getColumnIndexOrThrow(COL_REMARQUE));
            d.statut = cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUT));
            d.dateSeance = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE_SEANCE));
            d.heureSeance = cursor.getString(cursor.getColumnIndexOrThrow(COL_HEURE_SEANCE));
            demandes.add(d);
        }
        cursor.close();
        db.close();
        return demandes;
    }

    public void mettreAJourStatut(long id, String statut, String dateSeance, String heureSeance) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_STATUT, statut);
        values.put(COL_DATE_SEANCE, dateSeance);
        values.put(COL_HEURE_SEANCE, heureSeance);
        db.update(TABLE_DEMANDE, values, COL_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public static class Demande {
        public long id;
        public String etudiant;
        public String matiere;
        public String remarque;
        public String statut;
        public String dateSeance;
        public String heureSeance;
    }
}
