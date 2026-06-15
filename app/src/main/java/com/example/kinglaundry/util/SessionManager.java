package com.example.kinglaundry.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.kinglaundry.model.User;

public class SessionManager {
    private static final String PREF_NAME = "KingLaundrySession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_FULL_NAME = "fullName";

    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Context context;

    public SessionManager(Context context) {
        this.context = context;
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void createLoginSession(User user) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putInt(KEY_USER_ID, user.id);
        editor.putString(KEY_USERNAME, user.username);
        editor.putString(KEY_FULL_NAME, user.fullName);
        editor.commit();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public void logout() {
        editor.clear();
        editor.commit();
    }

    public String getFullName() {
        return pref.getString(KEY_FULL_NAME, "");
    }
}
