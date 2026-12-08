package com.studentresults.support;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class firas_DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "student_support.db";
    private static final int DB_VERSION = 1;
    public static final String TABLE_UTILISATEUR = "utilisateur";
    public static final String COL_ID = "id";
    public static final String COL_NOM = "nom";
    public static final String COL_EMAIL = "email";
    public static final String COL_MOT_DE_PASSE = "mot_de_passe";

    public firas_DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_UTILISATEUR + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NOM + " TEXT NOT NULL, "
                + COL_EMAIL + " TEXT NOT NULL UNIQUE, "
                + COL_MOT_DE_PASSE + " TEXT NOT NULL)";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_UTILISATEUR);
        onCreate(db);
    }

    public long ajouterUtilisateur(String nom, String email, String motDePasse) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NOM, nom);
        values.put(COL_EMAIL, email);
        values.put(COL_MOT_DE_PASSE, motDePasse);
        long resultat = db.insert(TABLE_UTILISATEUR, null, values);
        db.close();
        return resultat;
    }

    public boolean verifierUtilisateur(String email, String motDePasse) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_ID + " FROM " + TABLE_UTILISATEUR
                        + " WHERE " + COL_EMAIL + " = ? AND " + COL_MOT_DE_PASSE + " = ?",
                new String[]{email, motDePasse});
        boolean existe = cursor.moveToFirst();
        cursor.close();
        db.close();
        return existe;
    }

    public boolean emailExiste(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_ID + " FROM " + TABLE_UTILISATEUR + " WHERE " + COL_EMAIL + " = ?",
                new String[]{email});
        boolean existe = cursor.moveToFirst();
        cursor.close();
        db.close();
        return existe;
    }
}
