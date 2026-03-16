package com.example.ecommecer_project.presenter.profile;

import android.content.Context;
import android.text.TextUtils;

import com.example.ecommecer_project.base.BasePresenterImpl;
import com.example.ecommecer_project.data.repository.UserRepository;
import com.example.ecommecer_project.data.repository.UserRepositoryImpl;
import com.example.ecommecer_project.model.User;
import com.example.ecommecer_project.util.SessionManager;
import com.example.ecommecer_project.view.profile.EditProfileView;

/**
 * Edit Profile Presenter Implementation
 */
public class EditProfilePresenterImpl extends BasePresenterImpl<EditProfileView> implements EditProfilePresenter {

    private final SessionManager sessionManager;
    private final UserRepository userRepository;

    public EditProfilePresenterImpl(Context context) {
        this.sessionManager = SessionManager.getInstance(context);
        this.userRepository = UserRepositoryImpl.getInstance(context);
    }

    @Override
    public void loadUserData() {
        if (!isViewAttached()) return;

        // Get user data from session
        int userId = sessionManager.getUserId();
        String email = sessionManager.getUserEmail();
        String name = sessionManager.getUserName();
        String phoneNumber = sessionManager.getUserPhone();

        // Create user object
        User user = new User();
        user.setId(userId);
        user.setEmail(email);
        user.setName(name);
        user.setPhoneNumber(phoneNumber);

        // Display user data
        getView().showUserData(user);
    }

    @Override
    public void updateProfile(String name, String phoneNumber) {
        if (!isViewAttached()) return;

        // Validate input
        if (!validateProfileData(name, phoneNumber)) {
            return;
        }

        getView().showLoading();

        // Get user ID
        int userId = sessionManager.getUserId();

        // Create user object with updated data
        User user = new User();
        user.setId(userId);
        user.setName(name.trim());
        user.setPhoneNumber(phoneNumber.trim());

        // Update profile via repository
        userRepository.updateProfile(user, new UserRepository.DataCallback<User>() {
            @Override
            public void onSuccess(User updatedUser) {
                if (!isViewAttached()) return;
                
                getView().hideLoading();
                
                // Update session with new data
                sessionManager.updateUserName(updatedUser.getName());
                sessionManager.updateUserPhone(updatedUser.getPhoneNumber());
                
                // Show success message
                getView().showUpdateSuccess();
                
                // Navigate back
                getView().navigateBack();
            }

            @Override
            public void onError(String error) {
                if (!isViewAttached()) return;
                
                getView().hideLoading();
                getView().showError(error);
            }
        });
    }

    @Override
    public void changePassword(String currentPassword, String newPassword, String confirmPassword) {
        if (!isViewAttached()) return;

        // Check if all password fields are empty (user doesn't want to change password)
        if (TextUtils.isEmpty(currentPassword) && TextUtils.isEmpty(newPassword) && TextUtils.isEmpty(confirmPassword)) {
            return; // No password change requested
        }

        // Validate password input
        if (!validatePasswordData(currentPassword, newPassword, confirmPassword)) {
            return;
        }

        getView().showLoading();

        // Get user ID
        int userId = sessionManager.getUserId();

        // Change password via repository
        userRepository.changePassword(userId, currentPassword, newPassword, new UserRepository.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean success) {
                if (!isViewAttached()) return;
                
                getView().hideLoading();
                
                if (success) {
                    getView().showPasswordChangeSuccess();
                } else {
                    getView().showError("Failed to change password");
                }
            }

            @Override
            public void onError(String error) {
                if (!isViewAttached()) return;
                
                getView().hideLoading();
                getView().showError(error);
            }
        });
    }

    @Override
    public boolean validateProfileData(String name, String phoneNumber) {
        if (!isViewAttached()) return false;

        // Validate name
        if (TextUtils.isEmpty(name) || name.trim().length() < 2) {
            getView().showFieldError("name", "Name must be at least 2 characters");
            return false;
        }

        // Phone number is optional, but if provided, validate format
        if (!TextUtils.isEmpty(phoneNumber)) {
            String phone = phoneNumber.trim();
            if (phone.length() < 10 || phone.length() > 15) {
                getView().showFieldError("phone", "Invalid phone number format");
                return false;
            }
        }

        return true;
    }

    @Override
    public boolean validatePasswordData(String currentPassword, String newPassword, String confirmPassword) {
        if (!isViewAttached()) return false;

        // Validate current password
        if (TextUtils.isEmpty(currentPassword)) {
            getView().showFieldError("currentPassword", "Please enter your current password");
            return false;
        }

        // Validate new password
        if (TextUtils.isEmpty(newPassword)) {
            getView().showFieldError("newPassword", "Please enter new password");
            return false;
        }

        if (newPassword.length() < 6) {
            getView().showFieldError("newPassword", "Password must be at least 6 characters");
            return false;
        }

        // Validate confirm password
        if (TextUtils.isEmpty(confirmPassword)) {
            getView().showFieldError("confirmPassword", "Please confirm your new password");
            return false;
        }

        if (!newPassword.equals(confirmPassword)) {
            getView().showFieldError("confirmPassword", "Passwords do not match");
            return false;
        }

        // Check if new password is different from current
        if (currentPassword.equals(newPassword)) {
            getView().showFieldError("newPassword", "New password must be different from current password");
            return false;
        }

        return true;
    }
}
