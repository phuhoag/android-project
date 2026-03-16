package com.example.ecommecer_project.data.repository;

import android.util.Log;

import com.example.ecommecer_project.data.api.ApiService;
import com.example.ecommecer_project.data.api.RetrofitClient;
import com.example.ecommecer_project.model.Product;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Implementation of ProductRepository with real API calls
 */
public class ProductRepositoryImpl implements ProductRepository {
    private static final String TAG = "ProductRepositoryImpl";
    private static ProductRepositoryImpl instance;
    private final ApiService apiService;

    private ProductRepositoryImpl() {
        apiService = RetrofitClient.getInstance().getApiService();
    }

    public static synchronized ProductRepositoryImpl getInstance() {
        if (instance == null) {
            instance = new ProductRepositoryImpl();
        }
        return instance;
    }

    @Override
    public void getAllProducts(DataCallback<List<Product>> callback) {
        Log.d(TAG, "Fetching all products from API...");
        
        Call<List<Product>> call = apiService.getAllProducts();
        call.enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Product> products = response.body();
                    Log.d(TAG, "Successfully fetched " + products.size() + " products");
                    
                    // Convert Integer ID to String for Android compatibility
                    for (Product product : products) {
                        if (product.getId() == null || product.getId().isEmpty()) {
                            // Backend returns Integer, we may need to handle this
                            Log.w(TAG, "Product with null/empty ID found");
                        }
                    }
                    
                    callback.onSuccess(products);
                } else {
                    String error = "Failed to load products. Error code: " + response.code();
                    Log.e(TAG, error);
                    callback.onError(error);
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                String error = "Network error: " + t.getMessage();
                Log.e(TAG, error, t);
                callback.onError(error);
            }
        });
    }

    @Override
    public void getProductById(String productId, DataCallback<Product> callback) {
        Log.d(TAG, "Fetching product by ID: " + productId);
        
        Call<Product> call = apiService.getProductById(productId);
        call.enqueue(new Callback<Product>() {
            @Override
            public void onResponse(Call<Product> call, Response<Product> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Product product = response.body();
                    Log.d(TAG, "Successfully fetched product: " + product.getName());
                    callback.onSuccess(product);
                } else if (response.code() == 404) {
                    String error = "Product not found";
                    Log.e(TAG, error);
                    callback.onError(error);
                } else {
                    String error = "Failed to load product. Error code: " + response.code();
                    Log.e(TAG, error);
                    callback.onError(error);
                }
            }

            @Override
            public void onFailure(Call<Product> call, Throwable t) {
                String error = "Network error: " + t.getMessage();
                Log.e(TAG, error, t);
                callback.onError(error);
            }
        });
    }

    @Override
    public void getProductsByCategory(String category, DataCallback<List<Product>> callback) {
        Log.d(TAG, "Fetching products by category: " + category);
        
        Call<List<Product>> call = apiService.getProductsByCategory(category);
        call.enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Product> products = response.body();
                    Log.d(TAG, "Successfully fetched " + products.size() + " products in category: " + category);
                    callback.onSuccess(products);
                } else {
                    String error = "Failed to load products by category. Error code: " + response.code();
                    Log.e(TAG, error);
                    callback.onError(error);
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                String error = "Network error: " + t.getMessage();
                Log.e(TAG, error, t);
                callback.onError(error);
            }
        });
    }

    @Override
    public void searchProducts(String query, DataCallback<List<Product>> callback) {
        Log.d(TAG, "Searching products with query: " + query);
        
        Call<List<Product>> call = apiService.searchProducts(query);
        call.enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Product> products = response.body();
                    Log.d(TAG, "Search returned " + products.size() + " products");
                    callback.onSuccess(products);
                } else {
                    String error = "Failed to search products. Error code: " + response.code();
                    Log.e(TAG, error);
                    callback.onError(error);
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                String error = "Network error: " + t.getMessage();
                Log.e(TAG, error, t);
                callback.onError(error);
            }
        });
    }
}
