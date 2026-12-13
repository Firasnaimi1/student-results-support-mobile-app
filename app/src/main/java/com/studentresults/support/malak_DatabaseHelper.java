package com.studentresults.support;

import android.content.Context;
import android.database.Cursor;

import java.util.ArrayList;
import java.util.List;

public class malak_DatabaseHelper extends sara_DatabaseHelper {

    public malak_DatabaseHelper(Context context) {
        super(context);
    }

    public long addResult(String student, String subject, double grade) {
        return ajouterResultat(student, subject, grade);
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
