package com.example.ecommecer_project.presenter.register;

import com.example.ecommecer_project.base.BasePresenterImpl;
import com.example.ecommecer_project.data.repository.ProductRepository;
import com.example.ecommecer_project.data.repository.UserRepository;
import com.example.ecommecer_project.model.User;
import com.example.ecommecer_project.util.ValidationUtils;
import com.example.ecommecer_project.view.register.RegisterView;

/**
 * Implementation of RegisterPresenter
 */
public class RegisterPresenterImpl extends BasePresenterImpl<RegisterView> implements RegisterPresenter {
    private final UserRepository userRepository;

    public RegisterPresenterImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void register(String fullName, String email, String phone, String password, String confirmPassword) {
        if (!validateInput(fullName, email, phone, password, confirmPassword)) {
            return;
        }

        ifViewAttached(view -> view.showLoading());

        // Create new user
        User newUser = new User();
        newUser.setName(fullName);
        newUser.setEmail(email);
        newUser.setPhone(phone);
        newUser.setPassword(password);
        newUser.setRole("USER"); // Set default role

        userRepository.register(newUser, new UserRepository.DataCallback<User>() {
            @Override
            public void onSuccess(User data) {
                ifViewAttached(view -> {
                    view.hideLoading();
                    view.showMessage("Registration successful! Please login.");
                    view.onRegisterSuccess(data);
                    view.navigateToLogin();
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
    public boolean validateInput(String fullName, String email, String phone, String password, String confirmPassword) {
        boolean isValid = true;

        // Validate full name
        String nameError = ValidationUtils.getNameError(fullName);
        if (nameError != null) {
            ifViewAttached(view -> view.showError(nameError));
            isValid = false;
        }

        // Validate email
        String emailError = ValidationUtils.getEmailError(email);
        if (emailError != null) {
            ifViewAttached(view -> view.showError(emailError));
            isValid = false;
        }

        // Validate password
        String passwordError = ValidationUtils.getPasswordError(password);
        if (passwordError != null) {
            ifViewAttached(view -> view.showError(passwordError));
            isValid = false;
        }

        // Validate confirm password
        if (!password.equals(confirmPassword)) {
            ifViewAttached(view -> view.showError("Passwords do not match"));
            isValid = false;
        }

        return isValid;
    }
}
