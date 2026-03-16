package com.example.ecommecer_project.data.repository;

import com.example.ecommecer_project.model.User;

/**
 * User repository interface for data operations
 */
public interface UserRepository {
    /**
     * Login user
     * @param email User email
     * @param password User password
     * @param callback Callback with user data
     */
    void login(String email, String password, DataCallback<User> callback);

    /**
     * Register new user
     * @param user User data (including password)
     * @param callback Callback with user data
     */
    void register(User user, DataCallback<User> callback);

    /**
     * Get current logged in user
     * @param callback Callback with user data
     */
    void getCurrentUser(DataCallback<User> callback);

    /**
     * Update user profile
     * @param user User data
     * @param callback Callback with updated user data
     */
    void updateProfile(User user, DataCallback<User> callback);

    /**
     * Change user password
     * @param userId User ID
     * @param currentPassword Current password
     * @param newPassword New password
     * @param callback Callback with result
     */
    void changePassword(int userId, String currentPassword, String newPassword, DataCallback<Boolean> callback);

    /**
     * Logout user
     */
    void logout();

    /**
     * Generic data callback interface
     */
    interface DataCallback<T> {
        void onSuccess(T data);
        void onError(String error);
    }
}
