package com.canteengo.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "CanteenGoSession";
    private static final String KEY_STUDENT_ID = "student_id";

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void saveStudentId(String studentId) {
        editor.putString(KEY_STUDENT_ID, studentId);
        editor.apply();
    }

    public String getStudentId() {
        return pref.getString(KEY_STUDENT_ID, "anonymous");
    }

    public void logout() {
        editor.clear();
        editor.apply();
    }
}
