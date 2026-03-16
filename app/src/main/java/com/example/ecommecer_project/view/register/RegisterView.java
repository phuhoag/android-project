package com.example.ecommecer_project.view.register;

import com.example.ecommecer_project.base.BaseView;
import com.example.ecommecer_project.model.User;

/**
 * Register View interface
 */
public interface RegisterView extends BaseView {
    void showLoading();
    void hideLoading();
    void showMessage(String message);
    void showError(String error);
    void onRegisterSuccess(User user);
    void navigateToLogin();
}
