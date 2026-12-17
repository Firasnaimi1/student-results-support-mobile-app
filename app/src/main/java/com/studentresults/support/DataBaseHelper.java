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
    private static final int DB_VERSION = 3;

    public static final String TABLE_UTILISATEUR = "utilisateur";
    public static final String COL_USER_ID = "id";
    public static final String COL_NOM = "nom";
    public static final String COL_EMAIL = "email";
    public static final String COL_MOT_DE_PASSE = "mot_de_passe";
    public static final String COL_ROLE = "role";

    public static final String ROLE_STUDENT = "student";
    public static final String ROLE_TEACHER = "teacher";
    public static final String DEMO_TEACHER_EMAIL = "prof@demo.com";
    public static final String DEMO_TEACHER_PASSWORD = "prof123";
    public static final String DEMO_STUDENT_NAME = "Amine Benali";
    public static final String DEMO_STUDENT_EMAIL = "amine@demo.com";
    public static final String DEMO_STUDENT_PASSWORD = "amine123";

    public static final String TABLE_RESULTAT = "resultat";
    public static final String COL_RESULT_ID = "id";
    public static final String COL_ETUDIANT = "etudiant";
    public static final String COL_MATIERE = "matiere";
    public static final String COL_NOTE = "note";
    public static final String COL_RESULT_EMAIL = "email_utilisateur";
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
                + COL_MOT_DE_PASSE + " TEXT NOT NULL, "
                + COL_ROLE + " TEXT NOT NULL DEFAULT '" + ROLE_STUDENT + "')");

        db.execSQL("CREATE TABLE " + TABLE_RESULTAT + " ("
                + COL_RESULT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_ETUDIANT + " TEXT NOT NULL, "
                + COL_MATIERE + " TEXT NOT NULL, "
                + COL_NOTE + " REAL NOT NULL, "
                + COL_RESULT_EMAIL + " TEXT)");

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
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_UTILISATEUR + " ADD COLUMN "
                    + COL_ROLE + " TEXT NOT NULL DEFAULT '" + ROLE_STUDENT + "'");
        }
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE " + TABLE_RESULTAT + " ADD COLUMN "
                    + COL_RESULT_EMAIL + " TEXT");
            db.execSQL("UPDATE " + TABLE_RESULTAT + " SET " + COL_RESULT_EMAIL + " = ? WHERE "
                    + COL_ETUDIANT + " = ?",
                    new Object[]{DEMO_STUDENT_EMAIL, DEMO_STUDENT_NAME});
            db.execSQL("UPDATE " + TABLE_RESULTAT + " SET " + COL_RESULT_EMAIL + " = '' WHERE "
                    + COL_RESULT_EMAIL + " IS NULL");
        }
        seedDemoUsers(db);
    }

    private void seedDemoData(SQLiteDatabase db) {
        insertResult(db, DEMO_STUDENT_NAME, "Mathématiques", 15.5, DEMO_STUDENT_EMAIL);
        insertResult(db, DEMO_STUDENT_NAME, "Français", 13.0, DEMO_STUDENT_EMAIL);
        insertResult(db, DEMO_STUDENT_NAME, "Physique-Chimie", 14.5, DEMO_STUDENT_EMAIL);
        seedDemoUsers(db);
    }

    private void seedDemoUsers(SQLiteDatabase db) {
        seedDemoUser(db, "Enseignant Demo", DEMO_TEACHER_EMAIL,
                DEMO_TEACHER_PASSWORD, ROLE_TEACHER);
        seedDemoUser(db, DEMO_STUDENT_NAME, DEMO_STUDENT_EMAIL,
                DEMO_STUDENT_PASSWORD, ROLE_STUDENT);
    }

    private void seedDemoUser(SQLiteDatabase db, String nom, String email,
                              String motDePasse, String role) {
        Cursor cursor = db.query(TABLE_UTILISATEUR,
                new String[]{COL_USER_ID},
                COL_EMAIL + " = ?",
                new String[]{email},
                null, null, null);
        boolean exists = cursor.moveToFirst();
        cursor.close();
        if (exists) {
            return;
        }
        ContentValues values = new ContentValues();
        values.put(COL_NOM, nom);
        values.put(COL_EMAIL, email);
        values.put(COL_MOT_DE_PASSE, motDePasse);
        values.put(COL_ROLE, role);
        db.insert(TABLE_UTILISATEUR, null, values);
    }

    public long ajouterUtilisateur(String nom, String email, String motDePasse, String role) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NOM, nom);
        values.put(COL_EMAIL, email);
        values.put(COL_MOT_DE_PASSE, motDePasse);
        values.put(COL_ROLE, role);
        return db.insert(TABLE_UTILISATEUR, null, values);
    }

    public String getRole(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_UTILISATEUR,
                new String[]{COL_ROLE},
                COL_EMAIL + " = ?",
                new String[]{email},
                null, null, null);
        String role = null;
        if (cursor.moveToFirst()) {
            role = cursor.getString(cursor.getColumnIndexOrThrow(COL_ROLE));
        }
        cursor.close();
        return role;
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

    public long ajouterResultat(String etudiant, String matiere, double note,
                                String emailUtilisateur) {
        SQLiteDatabase db = getWritableDatabase();
        return insertResult(db, etudiant, matiere, note, emailUtilisateur);
    }

    private long insertResult(SQLiteDatabase db, String etudiant, String matiere, double note,
                              String emailUtilisateur) {
        ContentValues values = new ContentValues();
        values.put(COL_ETUDIANT, etudiant);
        values.put(COL_MATIERE, matiere);
        values.put(COL_NOTE, note);
        values.put(COL_RESULT_EMAIL, emailUtilisateur);
        return db.insert(TABLE_RESULTAT, null, values);
    }

    public Cursor listeResultats() {
        return listeResultats(null);
    }

    public Cursor listeResultats(String emailUtilisateur) {
        SQLiteDatabase db = getReadableDatabase();
        String where = emailUtilisateur == null ? null : COL_RESULT_EMAIL + " = ?";
        String[] args = emailUtilisateur == null ? null : new String[]{emailUtilisateur};
        return db.query(
                TABLE_RESULTAT,
                new String[]{COL_RESULT_ID + " AS " + COL_ID_ALIAS, COL_ETUDIANT, COL_MATIERE, COL_NOTE},
                where, args, null, null,
                COL_RESULT_ID + " ASC");
    }

    public List<Result> getResults() {
        return getResults(null);
    }

    public List<Result> getResults(String emailUtilisateur) {
        List<Result> results = new ArrayList<>();
        Cursor cursor = listeResultats(emailUtilisateur);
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
        return moyenneGenerale(null);
    }

    public double moyenneGenerale(String emailUtilisateur) {
        double total = 0;
        int nombre = 0;
        Cursor cursor = listeResultats(emailUtilisateur);
        int noteIndex = cursor.getColumnIndexOrThrow(COL_NOTE);
        while (cursor.moveToNext()) {
            total += cursor.getDouble(noteIndex);
            nombre++;
        }
        cursor.close();
        return nombre == 0 ? 0 : total / nombre;
    }

    public List<Utilisateur> getEtudiants() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_UTILISATEUR,
                new String[]{COL_USER_ID, COL_NOM, COL_EMAIL},
                COL_ROLE + " = ?",
                new String[]{ROLE_STUDENT}, null, null, COL_NOM + " ASC");
        List<Utilisateur> utilisateurs = new ArrayList<>();
        while (cursor.moveToNext()) {
            Utilisateur utilisateur = new Utilisateur();
            utilisateur.id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_USER_ID));
            utilisateur.nom = cursor.getString(cursor.getColumnIndexOrThrow(COL_NOM));
            utilisateur.email = cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL));
            utilisateurs.add(utilisateur);
        }
        cursor.close();
        return utilisateurs;
    }

    public static class Utilisateur {
        public long id;
        public String nom;
        public String email;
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

    public List<Demande> getDemandesParEtudiant(String etudiant) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_DEMANDE, null,
                COL_DEMANDE_ETUDIANT + " = ?",
                new String[]{etudiant}, null, null, COL_DEMANDE_ID + " DESC");
        return lireDemandes(cursor);
    }

    public List<Demande> getToutesLesDemandes() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_DEMANDE, null, null, null, null, null, COL_DEMANDE_ID + " DESC");
        return lireDemandes(cursor);
    }

    private List<Demande> lireDemandes(Cursor cursor) {
        List<Demande> demandes = new ArrayList<>();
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
