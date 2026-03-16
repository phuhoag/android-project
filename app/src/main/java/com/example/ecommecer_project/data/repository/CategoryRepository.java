package com.example.ecommecer_project.data.repository;

import com.example.ecommecer_project.model.Category;

import java.util.List;

/**
 * Category repository interface for data operations
 */
public interface CategoryRepository {
    /**
     * Get all active categories
     * @param callback Callback with list of categories
     */
    void getAllCategories(DataCallback<List<Category>> callback);

    /**
     * Get category by ID
     * @param categoryId Category ID
     * @param callback Callback with category
     */
    void getCategoryById(String categoryId, DataCallback<Category> callback);

    /**
     * Create new category (admin only)
     * @param category Category to create
     * @param callback Callback with created category
     */
    void createCategory(Category category, DataCallback<Category> callback);

    /**
     * Update category (admin only)
     * @param categoryId Category ID
     * @param category Category data
     * @param callback Callback with updated category
     */
    void updateCategory(String categoryId, Category category, DataCallback<Category> callback);

    /**
     * Delete category (admin only)
     * @param categoryId Category ID
     * @param callback Callback for delete result
     */
    void deleteCategory(String categoryId, DataCallback<Void> callback);

    /**
     * Generic callback interface for data operations
     * @param <T> Data type
     */
    interface DataCallback<T> {
        void onSuccess(T data);
        void onError(String error);
    }
}
