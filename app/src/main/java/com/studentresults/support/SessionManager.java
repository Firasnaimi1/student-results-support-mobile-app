package com.studentresults.support;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

final class SessionManager {
    private static final String PREF_NAME = "student_results_session";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_ROLE = "role";

    private final SharedPreferences preferences;

    SessionManager(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    void save(String email, String role) {
        preferences.edit()
                .putString(KEY_EMAIL, email)
                .putString(KEY_ROLE, role)
                .apply();
    }

    void clear() {
        preferences.edit().clear().apply();
    }

    String email() {
        return preferences.getString(KEY_EMAIL, null);
    }

    String role() {
        return preferences.getString(KEY_ROLE, null);
    }

    boolean isLoggedIn() {
        String currentEmail = email();
        return currentEmail != null && !currentEmail.isEmpty();
    }

    boolean isTeacher() {
        return DataBaseHelper.ROLE_TEACHER.equals(role());
    }

    boolean guard(Activity activity, boolean teacherOnly) {
        if (!isLoggedIn()) {
            logout(activity);
            return false;
        }
        if (teacherOnly != isTeacher()) {
            Class<?> destination = teacherOnly ? ManageSupportActivity.class : ResultsActivity.class;
            activity.startActivity(new Intent(activity, destination));
            activity.finish();
            return false;
        }
        return true;
    }

    void logout(Context context) {
        clear();
        Intent intent = new Intent(context, firas_LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }
}
