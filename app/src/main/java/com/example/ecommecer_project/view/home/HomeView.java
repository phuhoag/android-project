package com.example.ecommecer_project.view.home;

import com.example.ecommecer_project.base.BaseView;
import com.example.ecommecer_project.model.Category;
import com.example.ecommecer_project.model.Product;

import java.util.List;

/**
 * Home view interface
 */
public interface HomeView extends BaseView {
    /**
     * Display list of categories
     * @param categories List of categories to display
     */
    void showCategories(List<Category> categories);
    
    /**
     * Display list of products
     * @param products List of products to display
     */
    void showProducts(List<Product> products);

    /**
     * Navigate to product detail screen
     * @param product Product to view
     */
    void navigateToProductDetail(Product product);

    /**
     * Show empty state when no products available
     */
    void showEmptyState();
}
