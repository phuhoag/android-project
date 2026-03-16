package com.example.ecommecer_project.data.local;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Manager class for SharedPreferences operations
 */
public class SharedPreferencesManager {
    private static final String PREF_NAME = "EcommerceAppPrefs";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_PHONE = "user_phone";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_ACCESS_TOKEN = "access_token";
    private static final String KEY_REFRESH_TOKEN = "refresh_token";

    private static SharedPreferencesManager instance;
    private final SharedPreferences sharedPreferences;

    private SharedPreferencesManager(Context context) {
        sharedPreferences = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized SharedPreferencesManager getInstance(Context context) {
        if (instance == null) {
            instance = new SharedPreferencesManager(context);
        }
        return instance;
    }

    public void saveUserId(Integer userId) {
        if (userId != null) {
            sharedPreferences.edit().putInt(KEY_USER_ID, userId).apply();
        }
    }
    
    public void saveUserId(String userId) {
        if (userId != null && !userId.isEmpty()) {
            try {
                sharedPreferences.edit().putInt(KEY_USER_ID, Integer.parseInt(userId)).apply();
            } catch (NumberFormatException e) {
                sharedPreferences.edit().putString(KEY_USER_ID, userId).apply();
            }
        }
    }

    public String getUserId() {
        // Try to get as int first
        int userId = sharedPreferences.getInt(KEY_USER_ID, -1);
        if (userId != -1) {
            return String.valueOf(userId);
        }
        return sharedPreferences.getString(KEY_USER_ID, null);
    }

    public void saveUserEmail(String email) {
        sharedPreferences.edit().putString(KEY_USER_EMAIL, email).apply();
    }

    public String getUserEmail() {
        return sharedPreferences.getString(KEY_USER_EMAIL, null);
    }

    public void saveUserName(String name) {
        sharedPreferences.edit().putString(KEY_USER_NAME, name).apply();
    }

    public String getUserName() {
        return sharedPreferences.getString(KEY_USER_NAME, null);
    }

    public void saveUserPhone(String phone) {
        sharedPreferences.edit().putString(KEY_USER_PHONE, phone).apply();
    }

    public String getUserPhone() {
        return sharedPreferences.getString(KEY_USER_PHONE, null);
    }

    public void setLoggedIn(boolean isLoggedIn) {
        sharedPreferences.edit().putBoolean(KEY_IS_LOGGED_IN, isLoggedIn).apply();
    }

    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public void saveAccessToken(String token) {
        sharedPreferences.edit().putString(KEY_ACCESS_TOKEN, token).apply();
    }

    public String getAccessToken() {
        return sharedPreferences.getString(KEY_ACCESS_TOKEN, null);
    }

    public void saveRefreshToken(String token) {
        sharedPreferences.edit().putString(KEY_REFRESH_TOKEN, token).apply();
    }

    public String getRefreshToken() {
        return sharedPreferences.getString(KEY_REFRESH_TOKEN, null);
    }

    public void clear() {
        sharedPreferences.edit().clear().apply();
    }
}
