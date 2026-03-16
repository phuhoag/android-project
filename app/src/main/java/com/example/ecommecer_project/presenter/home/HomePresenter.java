package com.example.ecommecer_project.presenter.home;

import com.example.ecommecer_project.base.BasePresenter;
import com.example.ecommecer_project.view.home.HomeView;

/**
 * Home presenter interface
 */
public interface HomePresenter extends BasePresenter<HomeView> {
    /**
     * Load all categories
     */
    void loadCategories();
    
    /**
     * Load all products
     */
    void loadProducts();

    /**
     * Load products by category
     * @param category Category to filter by
     */
    void loadProductsByCategory(String category);

    /**
     * Search products
     * @param query Search query
     */
    void searchProducts(String query);

    /**
     * Handle product click
     * @param productId Product ID
     */
    void onProductClicked(String productId);
}
