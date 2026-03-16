package com.example.ecommecer_project.data.repository;

import com.example.ecommecer_project.model.Product;

import java.util.List;

/**
 * Product repository interface for data operations
 */
public interface ProductRepository {
    /**
     * Get all products
     * @param callback Callback with list of products
     */
    void getAllProducts(DataCallback<List<Product>> callback);

    /**
     * Get product by ID
     * @param productId Product ID
     * @param callback Callback with product
     */
    void getProductById(String productId, DataCallback<Product> callback);

    /**
     * Get products by category
     * @param category Category name
     * @param callback Callback with list of products
     */
    void getProductsByCategory(String category, DataCallback<List<Product>> callback);

    /**
     * Search products
     * @param query Search query
     * @param callback Callback with list of products
     */
    void searchProducts(String query, DataCallback<List<Product>> callback);

    /**
     * Generic callback interface for data operations
     * @param <T> Data type
     */
    interface DataCallback<T> {
        void onSuccess(T data);
        void onError(String error);
    }
}
