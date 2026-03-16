package com.example.ecommecer_project.view.login;

import com.example.ecommecer_project.base.BaseView;
import com.example.ecommecer_project.model.User;

/**
 * Login view interface
 */
public interface LoginView extends BaseView {
    /**
     * Show login success and navigate to home
     * @param user Logged in user
     */
    void onLoginSuccess(User user);

    /**
     * Show email validation error
     * @param error Error message
     */
    void showEmailError(String error);

    /**
     * Show password validation error
     * @param error Error message
     */
    void showPasswordError(String error);

    /**
     * Navigate to registration screen
     */
    void navigateToRegister();

    /**
     * Navigate to home screen
     */
    void navigateToHome();
}
