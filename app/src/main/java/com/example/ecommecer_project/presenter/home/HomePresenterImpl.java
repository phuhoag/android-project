package com.example.ecommecer_project.presenter.home;

import com.example.ecommecer_project.base.BasePresenterImpl;
import com.example.ecommecer_project.data.repository.CategoryRepository;
import com.example.ecommecer_project.data.repository.ProductRepository;
import com.example.ecommecer_project.model.Category;
import com.example.ecommecer_project.model.Product;
import com.example.ecommecer_project.view.home.HomeView;

import java.util.List;

/**
 * Implementation of HomePresenter
 */
public class HomePresenterImpl extends BasePresenterImpl<HomeView> implements HomePresenter {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public HomePresenterImpl(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void loadCategories() {
        categoryRepository.getAllCategories(new CategoryRepository.DataCallback<List<Category>>() {
            @Override
            public void onSuccess(List<Category> data) {
                ifViewAttached(view -> {
                    if (data != null && !data.isEmpty()) {
                        view.showCategories(data);
                    }
                });
            }

            @Override
            public void onError(String error) {
                ifViewAttached(view -> {
                    // Don't show error for categories, just log it
                    android.util.Log.e("HomePresenter", "Error loading categories: " + error);
                });
            }
        });
    }

    @Override
    public void loadProducts() {
        ifViewAttached(view -> view.showLoading());

        productRepository.getAllProducts(new ProductRepository.DataCallback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> data) {
                ifViewAttached(view -> {
                    view.hideLoading();
                    if (data != null && !data.isEmpty()) {
                        view.showProducts(data);
                    } else {
                        view.showEmptyState();
                    }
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
    public void loadProductsByCategory(String category) {
        ifViewAttached(view -> view.showLoading());

        productRepository.getProductsByCategory(category, new ProductRepository.DataCallback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> data) {
                ifViewAttached(view -> {
                    view.hideLoading();
                    if (data != null && !data.isEmpty()) {
                        view.showProducts(data);
                    } else {
                        view.showEmptyState();
                    }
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
    public void searchProducts(String query) {
        ifViewAttached(view -> view.showLoading());

        productRepository.searchProducts(query, new ProductRepository.DataCallback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> data) {
                ifViewAttached(view -> {
                    view.hideLoading();
                    if (data != null && !data.isEmpty()) {
                        view.showProducts(data);
                    } else {
                        view.showEmptyState();
                    }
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
    public void onProductClicked(String productId) {
        productRepository.getProductById(productId, new ProductRepository.DataCallback<Product>() {
            @Override
            public void onSuccess(Product data) {
                ifViewAttached(view -> view.navigateToProductDetail(data));
            }

            @Override
            public void onError(String error) {
                ifViewAttached(view -> view.showError(error));
            }
        });
    }
}
