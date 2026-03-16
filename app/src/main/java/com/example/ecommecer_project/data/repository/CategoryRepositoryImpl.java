package com.example.ecommecer_project.data.repository;

import android.util.Log;

import com.example.ecommecer_project.data.api.ApiService;
import com.example.ecommecer_project.data.api.RetrofitClient;
import com.example.ecommecer_project.model.Category;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Implementation of CategoryRepository using API service
 */
public class CategoryRepositoryImpl implements CategoryRepository {
    private static final String TAG = "CategoryRepository";
    private static CategoryRepositoryImpl instance;
    private final ApiService apiService;

    private CategoryRepositoryImpl() {
        apiService = RetrofitClient.getInstance().getApiService();
    }

    public static synchronized CategoryRepositoryImpl getInstance() {
        if (instance == null) {
            instance = new CategoryRepositoryImpl();
        }
        return instance;
    }

    @Override
    public void getAllCategories(DataCallback<List<Category>> callback) {
        Log.d(TAG, "Fetching all categories from API");
        
        Call<List<Category>> call = apiService.getAllCategories();
        call.enqueue(new Callback<List<Category>>() {
            @Override
            public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "Successfully fetched " + response.body().size() + " categories");
                    callback.onSuccess(response.body());
                } else {
                    String error = "Failed to fetch categories: " + response.code();
                    Log.e(TAG, error);
                    callback.onError(error);
                }
            }

            @Override
            public void onFailure(Call<List<Category>> call, Throwable t) {
                String error = "Network error: " + t.getMessage();
                Log.e(TAG, error, t);
                callback.onError(error);
            }
        });
    }

    @Override
    public void getCategoryById(String categoryId, DataCallback<Category> callback) {
        Log.d(TAG, "Fetching category by ID: " + categoryId);
        
        Call<Category> call = apiService.getCategoryById(categoryId);
        call.enqueue(new Callback<Category>() {
            @Override
            public void onResponse(Call<Category> call, Response<Category> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "Successfully fetched category: " + response.body().getName());
                    callback.onSuccess(response.body());
                } else {
                    String error = "Category not found: " + response.code();
                    Log.e(TAG, error);
                    callback.onError(error);
                }
            }

            @Override
            public void onFailure(Call<Category> call, Throwable t) {
                String error = "Network error: " + t.getMessage();
                Log.e(TAG, error, t);
                callback.onError(error);
            }
        });
    }

    @Override
    public void createCategory(Category category, DataCallback<Category> callback) {
        Log.d(TAG, "Creating category: " + category.getName());
        
        Call<Category> call = apiService.createCategory(category);
        call.enqueue(new Callback<Category>() {
            @Override
            public void onResponse(Call<Category> call, Response<Category> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "Successfully created category");
                    callback.onSuccess(response.body());
                } else {
                    String error = "Failed to create category: " + response.code();
                    Log.e(TAG, error);
                    callback.onError(error);
                }
            }

            @Override
            public void onFailure(Call<Category> call, Throwable t) {
                String error = "Network error: " + t.getMessage();
                Log.e(TAG, error, t);
                callback.onError(error);
            }
        });
    }

    @Override
    public void updateCategory(String categoryId, Category category, DataCallback<Category> callback) {
        Log.d(TAG, "Updating category: " + categoryId);
        
        Call<Category> call = apiService.updateCategory(categoryId, category);
        call.enqueue(new Callback<Category>() {
            @Override
            public void onResponse(Call<Category> call, Response<Category> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "Successfully updated category");
                    callback.onSuccess(response.body());
                } else {
                    String error = "Failed to update category: " + response.code();
                    Log.e(TAG, error);
                    callback.onError(error);
                }
            }

            @Override
            public void onFailure(Call<Category> call, Throwable t) {
                String error = "Network error: " + t.getMessage();
                Log.e(TAG, error, t);
                callback.onError(error);
            }
        });
    }

    @Override
    public void deleteCategory(String categoryId, DataCallback<Void> callback) {
        Log.d(TAG, "Deleting category: " + categoryId);
        
        Call<Void> call = apiService.deleteCategory(categoryId);
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Log.d(TAG, "Successfully deleted category");
                    callback.onSuccess(null);
                } else {
                    String error = "Failed to delete category: " + response.code();
                    Log.e(TAG, error);
                    callback.onError(error);
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                String error = "Network error: " + t.getMessage();
                Log.e(TAG, error, t);
                callback.onError(error);
            }
        });
    }
}
