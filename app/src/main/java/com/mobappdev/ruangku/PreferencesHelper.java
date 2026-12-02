package com.mobappdev.ruangku;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferencesHelper {

    private static final String PREF_NAME = "RuangKuPrefs";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_ROLE = "user_role";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_REMEMBER_EMAIL = "remember_email";

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static void saveUserSession(Context context, String name, String role, String email) {
        SharedPreferences.Editor editor = getPrefs(context).edit();
        editor.putString(KEY_USER_NAME, name);
        editor.putString(KEY_USER_ROLE, role);
        editor.putString(KEY_USER_EMAIL, email);
        editor.apply();
    }

    public static String getUserName(Context context) {
        return getPrefs(context).getString(KEY_USER_NAME, "User");
    }

    public static String getUserRole(Context context) {
        return getPrefs(context).getString(KEY_USER_ROLE, "Student");
    }

    public static String getUserEmail(Context context) {
        return getPrefs(context).getString(KEY_USER_EMAIL, "");
    }

    public static void setDarkMode(Context context, boolean enabled) {
        SharedPreferences.Editor editor = getPrefs(context).edit();
        editor.putBoolean(KEY_DARK_MODE, enabled);
        editor.apply();
    }

    public static boolean isDarkMode(Context context) {
        return getPrefs(context).getBoolean(KEY_DARK_MODE, false);
    }

    public static void setRememberEmail(Context context, boolean remember) {
        SharedPreferences.Editor editor = getPrefs(context).edit();
        editor.putBoolean(KEY_REMEMBER_EMAIL, remember);
        editor.apply();
    }

    public static boolean isRememberEmail(Context context) {
        return getPrefs(context).getBoolean(KEY_REMEMBER_EMAIL, true);
    }

    public static void clearSession(Context context) {
        SharedPreferences.Editor editor = getPrefs(context).edit();
        editor.remove(KEY_USER_NAME);
        editor.remove(KEY_USER_ROLE);
        if (!isRememberEmail(context)) {
            editor.remove(KEY_USER_EMAIL);
        }
        editor.apply();
    }

    public static void resetAllPreferences(Context context) {
        SharedPreferences.Editor editor = getPrefs(context).edit();
        editor.clear();
        editor.apply();
    }
}