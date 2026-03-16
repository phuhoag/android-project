package com.example.ecommecer_project.util;

import android.text.Editable;
import android.text.TextWatcher;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Helper class for input validation with TextInputLayout
 */
public class InputValidationHelper {
    
    /**
     * Validator interface for custom validation logic
     */
    public interface Validator {
        /**
         * Validate input and return error message
         * @param input Input text to validate
         * @return Error message or null if valid
         */
        String validate(String input);
    }
    
    /**
     * Add real-time validation to TextInputEditText
     * @param editText Input field
     * @param inputLayout Layout wrapper
     * @param validator Validation logic
     */
    public static void addRealTimeValidation(
            TextInputEditText editText, 
            TextInputLayout inputLayout, 
            Validator validator) {
        
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Clear error when user starts typing
                if (inputLayout.getError() != null) {
                    inputLayout.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                String input = s.toString();
                if (!input.trim().isEmpty()) {
                    String error = validator.validate(input.trim());
                    inputLayout.setError(error);
                }
            }
        });
    }
    
    /**
     * Add email validation
     * @param editText Email input field
     * @param inputLayout Layout wrapper
     */
    public static void addEmailValidation(
            TextInputEditText editText, 
            TextInputLayout inputLayout) {
        addRealTimeValidation(editText, inputLayout, ValidationUtils::getEmailError);
    }
    
    /**
     * Add password validation
     * @param editText Password input field
     * @param inputLayout Layout wrapper
     */
    public static void addPasswordValidation(
            TextInputEditText editText, 
            TextInputLayout inputLayout) {
        addRealTimeValidation(editText, inputLayout, ValidationUtils::getPasswordError);
    }
    
    /**
     * Add password validation with strong requirement
     * @param editText Password input field
     * @param inputLayout Layout wrapper
     * @param requireStrong Require strong password
     */
    public static void addPasswordValidation(
            TextInputEditText editText, 
            TextInputLayout inputLayout,
            boolean requireStrong) {
        addRealTimeValidation(editText, inputLayout, 
            input -> ValidationUtils.getPasswordError(input, requireStrong));
    }
    
    /**
     * Add phone validation
     * @param editText Phone input field
     * @param inputLayout Layout wrapper
     */
    public static void addPhoneValidation(
            TextInputEditText editText, 
            TextInputLayout inputLayout) {
        addRealTimeValidation(editText, inputLayout, ValidationUtils::getPhoneError);
    }
    
    /**
     * Add name validation
     * @param editText Name input field
     * @param inputLayout Layout wrapper
     */
    public static void addNameValidation(
            TextInputEditText editText, 
            TextInputLayout inputLayout) {
        addRealTimeValidation(editText, inputLayout, ValidationUtils::getNameError);
    }
    
    /**
     * Add confirm password validation
     * @param passwordEditText Original password field
     * @param confirmEditText Confirm password field
     * @param confirmLayout Confirm password layout
     */
    public static void addConfirmPasswordValidation(
            TextInputEditText passwordEditText,
            TextInputEditText confirmEditText,
            TextInputLayout confirmLayout) {
        
        confirmEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (confirmLayout.getError() != null) {
                    confirmLayout.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                String password = passwordEditText.getText() != null ? 
                        passwordEditText.getText().toString() : "";
                String confirm = s.toString();
                
                if (!confirm.isEmpty() && !ValidationUtils.passwordsMatch(password, confirm)) {
                    confirmLayout.setError("Passwords do not match");
                }
            }
        });
    }
    
    /**
     * Clear all errors
     * @param layouts TextInputLayouts to clear
     */
    public static void clearErrors(TextInputLayout... layouts) {
        for (TextInputLayout layout : layouts) {
            if (layout != null) {
                layout.setError(null);
            }
        }
    }
    
    /**
     * Check if any layout has error
     * @param layouts TextInputLayouts to check
     * @return true if any has error
     */
    public static boolean hasErrors(TextInputLayout... layouts) {
        for (TextInputLayout layout : layouts) {
            if (layout != null && layout.getError() != null) {
                return true;
            }
        }
        return false;
    }
}
