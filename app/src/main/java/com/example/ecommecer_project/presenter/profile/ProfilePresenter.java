package com.example.ecommecer_project.presenter.profile;

import com.example.ecommecer_project.base.BasePresenter;
import com.example.ecommecer_project.view.profile.ProfileView;

/**
 * Profile Presenter interface
 */
public interface ProfilePresenter extends BasePresenter<ProfileView> {
    /**
     * Load user profile data
     */
    void loadUserProfile();

    /**
     * Load user statistics (orders, favorites, addresses)
     */
    void loadUserStats();

    /**
     * Handle logout action
     */
    void logout();
}
