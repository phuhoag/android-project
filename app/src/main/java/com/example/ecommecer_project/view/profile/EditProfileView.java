package com.example.ecommecer_project.view.profile;

import com.example.ecommecer_project.base.BaseView;
import com.example.ecommecer_project.model.User;

/**
 * Edit Profile View interface
 */
public interface EditProfileView extends BaseView {
    /**
     * Display current user data
     */
    void showUserData(User user);

    /**
     * Show profile update success
     */
    void showUpdateSuccess();

    /**
     * Show password change success
     */
    void showPasswordChangeSuccess();

    /**
     * Navigate back to profile screen
     */
    void navigateBack();

    /**
     * Show validation error for specific field
     */
    void showFieldError(String field, String error);
}
