package com.example.ecommecer_project.base;

/**
 * Base interface for all Views in MVP architecture
 */
public interface BaseView {
    /**
     * Show loading indicator
     */
    void showLoading();

    /**
     * Hide loading indicator
     */
    void hideLoading();

    /**
     * Show error message
     * @param message Error message to display
     */
    void showError(String message);

    /**
     * Show success message
     * @param message Success message to display
     */
    void showMessage(String message);
}
