package com.example.ecommecer_project.presenter.login;

import com.example.ecommecer_project.base.BasePresenterImpl;
import com.example.ecommecer_project.data.repository.ProductRepository;
import com.example.ecommecer_project.data.repository.UserRepository;
import com.example.ecommecer_project.model.User;
import com.example.ecommecer_project.util.ValidationUtils;
import com.example.ecommecer_project.view.login.LoginView;

/**
 * Implementation of LoginPresenter
 */
public class LoginPresenterImpl extends BasePresenterImpl<LoginView> implements LoginPresenter {
    private final UserRepository userRepository;

    public LoginPresenterImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void login(String email, String password) {
        if (!validateInput(email, password)) {
            return;
        }

        ifViewAttached(view -> view.showLoading());

        userRepository.login(email, password, new UserRepository.DataCallback<User>() {
            @Override
            public void onSuccess(User data) {
                ifViewAttached(view -> {
                    view.hideLoading();
                    view.showMessage("Login successful");
                    view.onLoginSuccess(data);
                    view.navigateToHome();
                });
            }

            @Override
            public void onError(String error) {
                ifViewAttached(view -> {
                    view.hideLoading();
                    view.showError(error);
                });
            }
        });
    }

    @Override
    public void onRegisterClicked() {
        ifViewAttached(LoginView::navigateToRegister);
    }

    @Override
    public boolean validateInput(String email, String password) {
        boolean isValid = true;

        // Validate email
        String emailError = ValidationUtils.getEmailError(email);
        if (emailError != null) {
            ifViewAttached(view -> view.showEmailError(emailError));
            isValid = false;
        }

        // Validate password
        String passwordError = ValidationUtils.getPasswordError(password);
        if (passwordError != null) {
            ifViewAttached(view -> view.showPasswordError(passwordError));
            isValid = false;
        }

        return isValid;
    }
}
