package com.example.ecommecer_project.util;

import android.content.Context;

import com.example.ecommecer_project.model.User;

import android.content.SharedPreferences;

/**
 * Session Manager for handling user sessions
 */
public class SessionManager {
    private static SessionManager instance;
    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;
    private final Context context;

    private SessionManager(Context context) {
        this.context = context.getApplicationContext();
        prefs = context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    /**
     * Get singleton instance
     */
    public static synchronized SessionManager getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManager(context);
        }
        return instance;
    }

    /**
     * Save user session after login
     */
    public void createLoginSession(User user) {
        editor.putBoolean(Constants.KEY_IS_LOGGED_IN, true);
        editor.putInt(Constants.KEY_USER_ID, user.getId() != null ? user.getId() : -1);
        editor.putString(Constants.KEY_USER_EMAIL, user.getEmail());
        editor.putString(Constants.KEY_USER_NAME, user.getName());
        if (user.getPhoneNumber() != null) {
            editor.putString(Constants.KEY_USER_PHONE, user.getPhoneNumber());
        }
        editor.apply();
    }

    /**
     * Check if user is logged in
     */
    public boolean isLoggedIn() {
        return prefs.getBoolean(Constants.KEY_IS_LOGGED_IN, false);
    }

    /**
     * Get user ID from session
     */
    public int getUserId() {
        return prefs.getInt(Constants.KEY_USER_ID, -1);
    }

    /**
     * Get user email from session
     */
    public String getUserEmail() {
        return prefs.getString(Constants.KEY_USER_EMAIL, null);
    }

    /**
     * Get user name from session
     */
    public String getUserName() {
        return prefs.getString(Constants.KEY_USER_NAME, "User");
    }

    /**
     * Get user phone from session
     */
    public String getUserPhone() {
        return prefs.getString(Constants.KEY_USER_PHONE, null);
    }

    /**
     * Save auth token (deprecated - use saveJwtTokens instead)
     */
    @Deprecated
    public void saveAuthToken(String token) {
        editor.putString(Constants.KEY_AUTH_TOKEN, token);
        editor.apply();
    }

    /**
     * Get auth token (deprecated - use getAccessToken instead)
     */
    @Deprecated
    public String getAuthToken() {
        return prefs.getString(Constants.KEY_AUTH_TOKEN, null);
    }

    /**
     * Save JWT tokens after login/register
     */
    public void saveJwtTokens(String accessToken, String refreshToken) {
        editor.putString(Constants.KEY_ACCESS_TOKEN, accessToken);
        editor.putString(Constants.KEY_REFRESH_TOKEN, refreshToken);
        editor.apply();
    }

    /**
     * Get access token
     */
    public String getAccessToken() {
        return prefs.getString(Constants.KEY_ACCESS_TOKEN, null);
    }

    /**
     * Get token with Bearer prefix for API calls
     */
    public String getToken() {
        String accessToken = getAccessToken();
        return accessToken != null ? "Bearer " + accessToken : null;
    }

    /**
     * Get refresh token
     */
    public String getRefreshToken() {
        return prefs.getString(Constants.KEY_REFRESH_TOKEN, null);
    }

    /**
     * Save user role
     */
    public void saveUserRole(String role) {
        editor.putString(Constants.KEY_USER_ROLE, role);
        editor.apply();
    }

    /**
     * Get user role
     */
    public String getUserRole() {
        return prefs.getString(Constants.KEY_USER_ROLE, "USER");
    }

    /**
     * Update user name
     */
    public void updateUserName(String name) {
        editor.putString(Constants.KEY_USER_NAME, name);
        editor.apply();
    }

    /**
     * Update user phone
     */
    public void updateUserPhone(String phone) {
        editor.putString(Constants.KEY_USER_PHONE, phone);
        editor.apply();
    }

    /**
     * Clear session (logout)
     */
    public void logout() {
        editor.clear();
        editor.apply();
    }
}
