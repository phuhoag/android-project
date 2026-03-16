package com.example.ecommecer_project.presenter.register;

import com.example.ecommecer_project.base.BasePresenter;
import com.example.ecommecer_project.view.register.RegisterView;

/**
 * Register Presenter interface
 */
public interface RegisterPresenter extends BasePresenter<RegisterView> {
    void register(String fullName, String email, String phone, String password, String confirmPassword);
    boolean validateInput(String fullName, String email, String phone, String password, String confirmPassword);
}
