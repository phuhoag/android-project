package com.example.ecommecer_project.view.profile;

import com.example.ecommecer_project.base.BaseView;
import com.example.ecommecer_project.model.User;

/**
 * Profile View interface
 */
public interface ProfileView extends BaseView {
    /**
     * Display user profile information
     */
    void showUserProfile(User user);

    /**
     * Display user statistics
     */
    void showUserStats(int ordersCount, int favoritesCount, int addressesCount);

    /**
     * Navigate to login screen after logout
     */
    void navigateToLogin();

    /**
     * Show logout confirmation dialog
     */
    void showLogoutDialog();
}
