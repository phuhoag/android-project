package com.example.ecommecer_project.presenter.profile;

import android.content.Context;

import com.example.ecommecer_project.base.BasePresenterImpl;
import com.example.ecommecer_project.model.User;
import com.example.ecommecer_project.util.FavoritesManager;
import com.example.ecommecer_project.util.SessionManager;
import com.example.ecommecer_project.view.profile.ProfileView;

/**
 * Profile Presenter Implementation
 */
public class ProfilePresenterImpl extends BasePresenterImpl<ProfileView> implements ProfilePresenter {

    private final SessionManager sessionManager;
    private final FavoritesManager favoritesManager;

    public ProfilePresenterImpl(Context context) {
        this.sessionManager = SessionManager.getInstance(context);
        this.favoritesManager = FavoritesManager.getInstance(context);
    }

    @Override
    public void loadUserProfile() {
        if (!isViewAttached()) return;

        // Get user data from session
        int userId = sessionManager.getUserId();
        String email = sessionManager.getUserEmail();
        String name = sessionManager.getUserName();

        // Create user object
        User user = new User();
        user.setId(userId);
        user.setEmail(email);
        user.setName(name);

        // Display user profile
        getView().showUserProfile(user);
    }

    @Override
    public void loadUserStats() {
        if (!isViewAttached()) return;

        // Get statistics
        int ordersCount = 0; // TODO: Implement orders count from repository
        int favoritesCount = favoritesManager.getFavoriteProducts().size();
        int addressesCount = 0; // TODO: Implement addresses count from repository

        // Display statistics
        getView().showUserStats(ordersCount, favoritesCount, addressesCount);
    }

    @Override
    public void logout() {
        if (!isViewAttached()) return;

        // Show confirmation dialog
        getView().showLogoutDialog();
    }

    /**
     * Perform actual logout after confirmation
     */
    public void performLogout() {
        if (!isViewAttached()) return;

        // Clear session
        sessionManager.logout();

        // Clear favorites
        favoritesManager.clearAllFavorites();

        // Navigate to login
        getView().navigateToLogin();
    }
}
