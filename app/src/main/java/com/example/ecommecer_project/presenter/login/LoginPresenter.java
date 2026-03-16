package com.example.ecommecer_project.presenter.login;

import com.example.ecommecer_project.base.BasePresenter;
import com.example.ecommecer_project.view.login.LoginView;

/**
 * Login presenter interface
 */
public interface LoginPresenter extends BasePresenter<LoginView> {
    /**
     * Handle login button click
     * @param email User email
     * @param password User password
     */
    void login(String email, String password);

    /**
     * Handle register link click
     */
    void onRegisterClicked();

    /**
     * Validate input fields
     * @param email User email
     * @param password User password
     * @return true if valid, false otherwise
     */
    boolean validateInput(String email, String password);
}
