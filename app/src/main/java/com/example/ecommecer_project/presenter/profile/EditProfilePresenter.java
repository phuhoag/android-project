package com.example.ecommecer_project.presenter.profile;

import com.example.ecommecer_project.base.BasePresenter;
import com.example.ecommecer_project.view.profile.EditProfileView;

/**
 * Edit Profile Presenter interface
 */
public interface EditProfilePresenter extends BasePresenter<EditProfileView> {
    /**
     * Load current user data
     */
    void loadUserData();

    /**
     * Update user profile
     */
    void updateProfile(String name, String phoneNumber);

    /**
     * Change user password
     */
    void changePassword(String currentPassword, String newPassword, String confirmPassword);

    /**
     * Validate input fields
     */
    boolean validateProfileData(String name, String phoneNumber);

    /**
     * Validate password fields
     */
    boolean validatePasswordData(String currentPassword, String newPassword, String confirmPassword);
}
