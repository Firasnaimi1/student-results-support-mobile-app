package com.studentresults.support;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

final class AppRepository {
    static final String[] SUBJECTS = {
            "Mathématiques", "Français", "Physique-Chimie", "Histoire-Géographie", "Anglais"
    };

    static final String[] STUDENTS = {
            "Amine Benali", "Sofia Amrani", "Karim Idrissi", "Lina Berradi"
    };

    private static final List<SupportRequest> REQUESTS = new ArrayList<>(Arrays.asList(
            new SupportRequest("Amine Benali", "Mathématiques", "J'ai du mal avec les intégrales."),
            new SupportRequest("Sofia Amrani", "Anglais", "Je souhaite réviser la grammaire.")
    ));

    private AppRepository() {
    }

    static List<SupportRequest> requests() {
        return REQUESTS;
    }

    static void addRequest(SupportRequest request) {
        REQUESTS.add(request);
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
