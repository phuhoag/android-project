package com.example.ecommecer_project.util;

import android.util.Patterns;

import java.util.regex.Pattern;

/**
 * Utility class for input validation
 */
public class ValidationUtils {
    
    // Password pattern: at least 6 characters
    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final int MAX_PASSWORD_LENGTH = 50;
    
    // Name validation
    private static final int MIN_NAME_LENGTH = 2;
    private static final int MAX_NAME_LENGTH = 50;
    
    // Phone validation
    private static final int MIN_PHONE_LENGTH = 10;
    private static final int MAX_PHONE_LENGTH = 15;
    
    // Strong password pattern (optional): at least 1 uppercase, 1 lowercase, 1 digit
    private static final Pattern STRONG_PASSWORD_PATTERN = 
            Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$");
    
    /**
     * Check if string is empty or null
     * @param text String to check
     * @return true if empty or null, false otherwise
     */
    public static boolean isEmpty(String text) {
        return text == null || text.trim().isEmpty();
    }
    
    /**
     * Validate email format
     * @param email Email to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidEmail(String email) {
        if (isEmpty(email)) {
            return false;
        }
        return Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches();
    }
    
    /**
     * Get email validation error message
     * @param email Email to validate
     * @return Error message or null if valid
     */
    public static String getEmailError(String email) {
        if (isEmpty(email)) {
            return "Email is required";
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            return "Invalid email format";
        }
        return null;
    }

    /**
     * Validate password strength (basic)
     * @param password Password to validate
     * @return true if valid (at least 6 characters), false otherwise
     */
    public static boolean isValidPassword(String password) {
        if (isEmpty(password)) {
            return false;
        }
        return password.length() >= MIN_PASSWORD_LENGTH && 
               password.length() <= MAX_PASSWORD_LENGTH;
    }
    
    /**
     * Validate strong password (with uppercase, lowercase, digit)
     * @param password Password to validate
     * @return true if strong, false otherwise
     */
    public static boolean isStrongPassword(String password) {
        if (isEmpty(password)) {
            return false;
        }
        return STRONG_PASSWORD_PATTERN.matcher(password).matches();
    }
    
    /**
     * Get password validation error message
     * @param password Password to validate
     * @param requireStrong Require strong password
     * @return Error message or null if valid
     */
    public static String getPasswordError(String password, boolean requireStrong) {
        if (isEmpty(password)) {
            return "Password is required";
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            return "Password must be at least " + MIN_PASSWORD_LENGTH + " characters";
        }
        if (password.length() > MAX_PASSWORD_LENGTH) {
            return "Password must be less than " + MAX_PASSWORD_LENGTH + " characters";
        }
        if (requireStrong && !isStrongPassword(password)) {
            return "Password must contain uppercase, lowercase, and digit";
        }
        return null;
    }
    
    /**
     * Get password validation error message (basic)
     * @param password Password to validate
     * @return Error message or null if valid
     */
    public static String getPasswordError(String password) {
        return getPasswordError(password, false);
    }
    
    /**
     * Validate if passwords match
     * @param password Password
     * @param confirmPassword Confirm password
     * @return true if match, false otherwise
     */
    public static boolean passwordsMatch(String password, String confirmPassword) {
        return password != null && password.equals(confirmPassword);
    }

    /**
     * Validate phone number
     * @param phone Phone number to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidPhone(String phone) {
        if (isEmpty(phone)) {
            return false;
        }
        String cleanPhone = phone.replaceAll("[^0-9]", "");
        return cleanPhone.length() >= MIN_PHONE_LENGTH && 
               cleanPhone.length() <= MAX_PHONE_LENGTH;
    }
    
    /**
     * Get phone validation error message
     * @param phone Phone to validate
     * @return Error message or null if valid
     */
    public static String getPhoneError(String phone) {
        if (isEmpty(phone)) {
            return "Phone number is required";
        }
        String cleanPhone = phone.replaceAll("[^0-9]", "");
        if (cleanPhone.length() < MIN_PHONE_LENGTH) {
            return "Phone number must be at least " + MIN_PHONE_LENGTH + " digits";
        }
        if (cleanPhone.length() > MAX_PHONE_LENGTH) {
            return "Phone number is too long";
        }
        return null;
    }
    
    /**
     * Validate name
     * @param name Name to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidName(String name) {
        if (isEmpty(name)) {
            return false;
        }
        String trimmedName = name.trim();
        return trimmedName.length() >= MIN_NAME_LENGTH && 
               trimmedName.length() <= MAX_NAME_LENGTH;
    }
    
    /**
     * Get name validation error message
     * @param name Name to validate
     * @return Error message or null if valid
     */
    public static String getNameError(String name) {
        if (isEmpty(name)) {
            return "Name is required";
        }
        String trimmedName = name.trim();
        if (trimmedName.length() < MIN_NAME_LENGTH) {
            return "Name must be at least " + MIN_NAME_LENGTH + " characters";
        }
        if (trimmedName.length() > MAX_NAME_LENGTH) {
            return "Name is too long";
        }
        return null;
    }
    
    /**
     * Validate address
     * @param address Address to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidAddress(String address) {
        return !isEmpty(address) && address.trim().length() >= 10;
    }
    
    /**
     * Get address validation error message
     * @param address Address to validate
     * @return Error message or null if valid
     */
    public static String getAddressError(String address) {
        if (isEmpty(address)) {
            return "Address is required";
        }
        if (address.trim().length() < 10) {
            return "Address must be at least 10 characters";
        }
        return null;
    }
}
