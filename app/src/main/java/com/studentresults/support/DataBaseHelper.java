package com.studentresults.support;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DataBaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "student_support.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE_UTILISATEUR = "utilisateur";
    public static final String COL_USER_ID = "id";
    public static final String COL_NOM = "nom";
    public static final String COL_EMAIL = "email";
    public static final String COL_MOT_DE_PASSE = "mot_de_passe";

    public static final String TABLE_RESULTAT = "resultat";
    public static final String COL_RESULT_ID = "id";
    public static final String COL_ETUDIANT = "etudiant";
    public static final String COL_MATIERE = "matiere";
    public static final String COL_NOTE = "note";
    public static final String COL_ID_ALIAS = "_id";

    public static final String TABLE_DEMANDE = "demande_soutien";
    public static final String COL_DEMANDE_ID = "id";
    public static final String COL_DEMANDE_ETUDIANT = "etudiant";
    public static final String COL_DEMANDE_MATIERE = "matiere";
    public static final String COL_REMARQUE = "remarque";
    public static final String COL_STATUT = "statut";
    public static final String COL_DATE_SEANCE = "date_seance";
    public static final String COL_HEURE_SEANCE = "heure_seance";

    public static final String STATUT_EN_ATTENTE = "en_attente";
    public static final String STATUT_ACCEPTEE = "acceptee";
    public static final String STATUT_REFUSEE = "refusee";

    public DataBaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_UTILISATEUR + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NOM + " TEXT NOT NULL, "
                + COL_EMAIL + " TEXT NOT NULL UNIQUE, "
                + COL_MOT_DE_PASSE + " TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_RESULTAT + " ("
                + COL_RESULT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_ETUDIANT + " TEXT NOT NULL, "
                + COL_MATIERE + " TEXT NOT NULL, "
                + COL_NOTE + " REAL NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_DEMANDE + " ("
                + COL_DEMANDE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_DEMANDE_ETUDIANT + " TEXT NOT NULL, "
                + COL_DEMANDE_MATIERE + " TEXT NOT NULL, "
                + COL_REMARQUE + " TEXT NOT NULL, "
                + COL_STATUT + " TEXT NOT NULL DEFAULT '" + STATUT_EN_ATTENTE + "', "
                + COL_DATE_SEANCE + " TEXT, "
                + COL_HEURE_SEANCE + " TEXT)");

        seedDemoData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_UTILISATEUR);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESULTAT);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DEMANDE);
        onCreate(db);
    }

    private void seedDemoData(SQLiteDatabase db) {
        insertResult(db, "Amine Benali", "Mathématiques", 15.5);
        insertResult(db, "Amine Benali", "Français", 13.0);
        insertResult(db, "Amine Benali", "Physique-Chimie", 14.5);
    }

    public long ajouterUtilisateur(String nom, String email, String motDePasse) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NOM, nom);
        values.put(COL_EMAIL, email);
        values.put(COL_MOT_DE_PASSE, motDePasse);
        return db.insert(TABLE_UTILISATEUR, null, values);
    }

    public boolean verifierUtilisateur(String email, String motDePasse) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_USER_ID + " FROM " + TABLE_UTILISATEUR
                        + " WHERE " + COL_EMAIL + " = ? AND " + COL_MOT_DE_PASSE + " = ?",
                new String[]{email, motDePasse});
        boolean existe = cursor.moveToFirst();
        cursor.close();
        return existe;
    }

    public boolean emailExiste(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_USER_ID + " FROM " + TABLE_UTILISATEUR + " WHERE " + COL_EMAIL + " = ?",
                new String[]{email});
        boolean existe = cursor.moveToFirst();
        cursor.close();
        return existe;
    }

    public long ajouterResultat(String etudiant, String matiere, double note) {
        SQLiteDatabase db = getWritableDatabase();
        return insertResult(db, etudiant, matiere, note);
    }

    private long insertResult(SQLiteDatabase db, String etudiant, String matiere, double note) {
        ContentValues values = new ContentValues();
        values.put(COL_ETUDIANT, etudiant);
        values.put(COL_MATIERE, matiere);
        values.put(COL_NOTE, note);
        return db.insert(TABLE_RESULTAT, null, values);
    }

    public Cursor listeResultats() {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(
                TABLE_RESULTAT,
                new String[]{COL_RESULT_ID + " AS " + COL_ID_ALIAS, COL_ETUDIANT, COL_MATIERE, COL_NOTE},
                null, null, null, null,
                COL_RESULT_ID + " ASC");
    }

    public List<Result> getResults() {
        List<Result> results = new ArrayList<>();
        Cursor cursor = listeResultats();
        int idIndex = cursor.getColumnIndexOrThrow(COL_ID_ALIAS);
        int studentIndex = cursor.getColumnIndexOrThrow(COL_ETUDIANT);
        int subjectIndex = cursor.getColumnIndexOrThrow(COL_MATIERE);
        int gradeIndex = cursor.getColumnIndexOrThrow(COL_NOTE);
        while (cursor.moveToNext()) {
            results.add(new Result(
                    cursor.getLong(idIndex),
                    cursor.getString(studentIndex),
                    cursor.getString(subjectIndex),
                    cursor.getDouble(gradeIndex)));
        }
        cursor.close();
        return results;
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

    public long ajouterDemande(String etudiant, String matiere, String remarque) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_DEMANDE_ETUDIANT, etudiant);
        values.put(COL_DEMANDE_MATIERE, matiere);
        values.put(COL_REMARQUE, remarque);
        values.put(COL_STATUT, STATUT_EN_ATTENTE);
        values.putNull(COL_DATE_SEANCE);
        values.putNull(COL_HEURE_SEANCE);
        return db.insert(TABLE_DEMANDE, null, values);
    }

    public List<Demande> getToutesLesDemandes() {
        List<Demande> demandes = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_DEMANDE, null, null, null, null, null, COL_DEMANDE_ID + " DESC");
        while (cursor.moveToNext()) {
            Demande d = new Demande();
            d.id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_DEMANDE_ID));
            d.etudiant = cursor.getString(cursor.getColumnIndexOrThrow(COL_DEMANDE_ETUDIANT));
            d.matiere = cursor.getString(cursor.getColumnIndexOrThrow(COL_DEMANDE_MATIERE));
            d.remarque = cursor.getString(cursor.getColumnIndexOrThrow(COL_REMARQUE));
            d.statut = cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUT));
            d.dateSeance = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE_SEANCE));
            d.heureSeance = cursor.getString(cursor.getColumnIndexOrThrow(COL_HEURE_SEANCE));
            demandes.add(d);
        }
        cursor.close();
        return demandes;
    }

    public void mettreAJourStatut(long id, String statut, String dateSeance, String heureSeance) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_STATUT, statut);
        values.put(COL_DATE_SEANCE, dateSeance);
        values.put(COL_HEURE_SEANCE, heureSeance);
        db.update(TABLE_DEMANDE, values, COL_DEMANDE_ID + " = ?", new String[]{String.valueOf(id)});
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

    public static final class Result {
        public final long id;
        public final String student;
        public final String subject;
        public final double grade;

        public Result(long id, String student, String subject, double grade) {
            this.id = id;
            this.student = student;
            this.subject = subject;
            this.grade = grade;
        }
    }
}
