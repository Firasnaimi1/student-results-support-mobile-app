package com.studentresults.support;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

final class AppRepository {
    static final String[] SUBJECTS = {
            "MathÃ©matiques", "FranÃ§ais", "Physique-Chimie", "Histoire-GÃ©ographie", "Anglais"
    };

    static final String[] STUDENTS = {
            "Amine Benali", "Sofia Amrani", "Karim Idrissi", "Lina Berradi"
    };

    private static final List<Grade> GRADES = new ArrayList<>(Arrays.asList(
            new Grade("Amine Benali", "MathÃ©matiques", 15.5),
            new Grade("Amine Benali", "FranÃ§ais", 13.0),
            new Grade("Amine Benali", "Physique-Chimie", 14.5)
    ));

    private static final List<SupportRequest> REQUESTS = new ArrayList<>(Arrays.asList(
            new SupportRequest("Amine Benali", "MathÃ©matiques", "J'ai du mal avec les intÃ©grales."),
            new SupportRequest("Sofia Amrani", "Anglais", "Je souhaite rÃ©viser la grammaire.")
    ));

    private AppRepository() {
    }

    static List<Grade> grades() {
        return GRADES;
    }

    static List<SupportRequest> requests() {
        return REQUESTS;
    }

    static void addGrade(Grade grade) {
        GRADES.add(grade);
    }

    static void addRequest(SupportRequest request) {
        REQUESTS.add(request);
    }

    static double average() {
        if (GRADES.isEmpty()) {
            return 0;
        }
        double total = 0;
        for (Grade grade : GRADES) {
            total += grade.value;
        }
        return total / GRADES.size();
    }

    static final class Grade {
        final String student;
        final String subject;
        final double value;

        Grade(String student, String subject, double value) {
            this.student = student;
            this.subject = subject;
            this.value = value;
        }
    }

    static final class SupportRequest {
        static final String PENDING = "pending";
        static final String ACCEPTED = "accepted";
        static final String REFUSED = "refused";

        final String student;
        final String subject;
        final String remark;
        String status = PENDING;
        String date = "";
        String time = "";

        SupportRequest(String student, String subject, String remark) {
            this.student = student;
            this.subject = subject;
            this.remark = remark;
        }
    }
}

