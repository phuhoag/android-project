package com.example.ecommecer_project.view.search;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommecer_project.R;
import com.example.ecommecer_project.adapter.CategoryAdapter;
import com.example.ecommecer_project.adapter.ProductAdapter;
import com.example.ecommecer_project.data.api.RetrofitClient;
import com.example.ecommecer_project.model.Category;
import com.example.ecommecer_project.model.Product;
import com.example.ecommecer_project.util.AccentUtils;
import com.example.ecommecer_project.util.FavoritesManager;
import com.example.ecommecer_project.view.product.ProductDetailActivity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Search Activity - Product search functionality
 */
public class SearchActivity extends AppCompatActivity {

    private ImageView ivBack, ivClearSearch;
    private EditText etSearch;
    private TextView tvClearHistory, tvResultsCount;
    private RecyclerView rvRecentSearches, rvPopularSearches, rvSearchResults, rvCategoryResults;
    private LinearLayout llRecentSearches, llPopularSearches, llSearchResults, llEmptyState, llCategoryResults;
    private ProgressBar progressBar;

    private ProductAdapter productAdapter;
    private List<Product> filteredProducts;
    private List<Category> filteredCategories;  // NEW
    private List<String> recentSearches;
    private List<String> popularSearches;
    
    private CategoryAdapter categoryAdapter;  // NEW
    private FavoritesManager favoritesManager;  // NEW

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        favoritesManager = FavoritesManager.getInstance(this);
        
        initViews();
        setupRecyclerViews();
        setupListeners();
        loadData();
    }

    private void initViews() {
        ivBack = findViewById(R.id.ivBack);
        ivClearSearch = findViewById(R.id.ivClearSearch);
        etSearch = findViewById(R.id.etSearch);
        tvClearHistory = findViewById(R.id.tvClearHistory);
        tvResultsCount = findViewById(R.id.tvResultsCount);
        rvRecentSearches = findViewById(R.id.rvRecentSearches);
        rvPopularSearches = findViewById(R.id.rvPopularSearches);
        rvSearchResults = findViewById(R.id.rvSearchResults);
        rvCategoryResults = findViewById(R.id.rvCategoryResults);  // NEW
        llRecentSearches = findViewById(R.id.llRecentSearches);
        llPopularSearches = findViewById(R.id.llPopularSearches);
        llSearchResults = findViewById(R.id.llSearchResults);
        llEmptyState = findViewById(R.id.llEmptyState);
        llCategoryResults = findViewById(R.id.llCategoryResults);  // NEW
        progressBar = findViewById(R.id.progressBar);

        // Focus on search field
        etSearch.requestFocus();
    }

    private void setupRecyclerViews() {
        // Category Results RecyclerView - Horizontal (NEW)
        LinearLayoutManager categoryLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        rvCategoryResults.setLayoutManager(categoryLayoutManager);
        
        filteredCategories = new ArrayList<>();
        categoryAdapter = new CategoryAdapter(new CategoryAdapter.OnCategoryClickListener() {
            @Override
            public void onCategoryClick(Category category) {
                // When category is clicked in search, navigate to Collections with category filter
                Intent intent = new Intent(SearchActivity.this, com.example.ecommecer_project.view.collections.CollectionsActivity.class);
                intent.putExtra("category_id", category.getId());
                intent.putExtra("category_name", category.getName());
                startActivity(intent);
            }
        });
        rvCategoryResults.setAdapter(categoryAdapter);
        
        // Search Results RecyclerView - Grid
        GridLayoutManager resultLayoutManager = new GridLayoutManager(this, 2);
        rvSearchResults.setLayoutManager(resultLayoutManager);
        
        filteredProducts = new ArrayList<>();
        productAdapter = new ProductAdapter(new ProductAdapter.OnProductClickListener() {
            @Override
            public void onProductClick(Product product) {
                // Navigate to product details
                Intent intent = new Intent(SearchActivity.this, ProductDetailActivity.class);
                intent.putExtra(ProductDetailActivity.EXTRA_PRODUCT, product);
                startActivity(intent);
            }

            @Override
            public void onFavoriteClick(Product product) {
                // Toggle favorite using FavoritesManager
                favoritesManager.toggleFavorite(product);
                productAdapter.notifyDataSetChanged();
                Toast.makeText(SearchActivity.this, product.isFavorite() ? "Added to favorites" : "Removed from favorites", Toast.LENGTH_SHORT).show();
            }
        });
        rvSearchResults.setAdapter(productAdapter);

        // Recent Searches RecyclerView
        LinearLayoutManager recentLayoutManager = new LinearLayoutManager(this);
        rvRecentSearches.setLayoutManager(recentLayoutManager);

        // Popular Searches RecyclerView
        LinearLayoutManager popularLayoutManager = new LinearLayoutManager(this);
        rvPopularSearches.setLayoutManager(popularLayoutManager);
    }

    private void setupListeners() {
        // Back button
        ivBack.setOnClickListener(v -> finish());

        // Search text change listener
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                
                // Show/hide clear button
                ivClearSearch.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE);
                
                if (query.isEmpty()) {
                    showDefaultState();
                } else {
                    performSearch(query);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Clear search button
        ivClearSearch.setOnClickListener(v -> {
            etSearch.setText("");
            showDefaultState();
        });

        // Clear history button
        tvClearHistory.setOnClickListener(v -> {
            recentSearches.clear();
            // TODO: Update recent searches adapter
        });
    }

    private void loadData() {
        // Load popular searches
        popularSearches = Arrays.asList(
            "Đầm", "Áo Thun", "Quần Jean", "Áo Khoác", "Phụ Kiện"
        );

        // Load recent searches
        recentSearches = new ArrayList<>(Arrays.asList(
            "Black dress", "Running shoes"
        ));

        showDefaultState();
    }

    private void performSearch(String query) {
        // Show loading
        progressBar.setVisibility(View.VISIBLE);
        
        // Log the search query
        android.util.Log.d("SearchActivity", "🔍 Searching for: '" + query + "'");
        
        // Trim and validate query
        String trimmedQuery = query.trim();
        if (trimmedQuery.isEmpty()) {
            progressBar.setVisibility(View.GONE);
            filteredProducts = new ArrayList<>();
            filteredCategories = new ArrayList<>();
            showSearchResults();
            return;
        }
        
        // Search BOTH categories and products
        searchCategories(trimmedQuery);
        searchProducts(trimmedQuery);
    }
    
    /**
     * Search categories by name
     */
    private void searchCategories(String query) {
        String trimmedQuery = query.trim();
        android.util.Log.d("SearchActivity", "🔍 [Categories] Searching for: '" + trimmedQuery + "'");
        
        RetrofitClient.getClient()
            .create(com.example.ecommecer_project.data.api.ApiService.class)
            .searchCategories(trimmedQuery)
            .enqueue(new Callback<List<Category>>() {
                @Override
                public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        List<Category> allResults = response.body();
                        android.util.Log.d("SearchActivity", "✅ [Categories] Backend returned " + allResults.size() + " categories");
                        
                        // Client-side filtering with accent-insensitive search
                        filteredCategories = new ArrayList<>();
                        String normalizedQuery = AccentUtils.normalizeForSearch(trimmedQuery);
                        
                        for (Category c : allResults) {
                            String normalizedName = AccentUtils.normalizeForSearch(c.getName());
                            
                            // Check if normalized name contains normalized query
                            if (normalizedName.contains(normalizedQuery)) {
                                filteredCategories.add(c);
                                android.util.Log.d("SearchActivity", "   ✅ Category: " + c.getName());
                            }
                        }
                        
                        android.util.Log.d("SearchActivity", "✅ [Categories] Filtered: " + filteredCategories.size() + " categories match");
                        showSearchResults(); // Update UI after both searches complete
                    } else {
                        android.util.Log.e("SearchActivity", "❌ [Categories] Search failed: " + response.code());
                        filteredCategories = new ArrayList<>();
                    }
                }
                
                @Override
                public void onFailure(Call<List<Category>> call, Throwable t) {
                    android.util.Log.e("SearchActivity", "❌ [Categories] Search error: " + t.getMessage(), t);
                    filteredCategories = new ArrayList<>();
                }
            });
    }
    
    /**
     * Search products by name
     */
    private void searchProducts(String query) {
        String trimmedQuery = query.trim();
        
        // Call backend API to search products
        RetrofitClient.getClient()
            .create(com.example.ecommecer_project.data.api.ApiService.class)
            .searchProducts(trimmedQuery)
            .enqueue(new Callback<List<Product>>() {
                @Override
                public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                    progressBar.setVisibility(View.GONE);
                    
                    if (response.isSuccessful() && response.body() != null) {
                        List<Product> allResults = response.body();
                        android.util.Log.d("SearchActivity", "✅ Backend returned " + allResults.size() + " products");
                        
                        // Client-side filtering with accent-insensitive search
                        filteredProducts = new ArrayList<>();
                        String normalizedQuery = AccentUtils.normalizeForSearch(trimmedQuery);
                        
                        android.util.Log.d("SearchActivity", "🔎 Normalized query: '" + normalizedQuery + "'");
                        
                        for (Product p : allResults) {
                            String normalizedName = AccentUtils.normalizeForSearch(p.getName());
                            
                            // Check if normalized name contains normalized query
                            if (normalizedName.contains(normalizedQuery)) {
                                filteredProducts.add(p);
                                android.util.Log.d("SearchActivity", "   ✅ - " + p.getId() + ": " + p.getName());
                            } else {
                                android.util.Log.d("SearchActivity", "   ❌ - " + p.getId() + ": " + p.getName() + 
                                    " (normalized: '" + normalizedName + "' does NOT contain '" + normalizedQuery + "')");
                            }
                        }
                        
                        android.util.Log.d("SearchActivity", "✅ Final results: " + filteredProducts.size() + " products match");
                        showSearchResults();
                    } else {
                        android.util.Log.e("SearchActivity", "❌ Search failed: " + response.code());
                        if (response.errorBody() != null) {
                            try {
                                android.util.Log.e("SearchActivity", "Error: " + response.errorBody().string());
                            } catch (Exception e) {
                                android.util.Log.e("SearchActivity", "Error reading error body", e);
                            }
                        }
                        filteredProducts = new ArrayList<>();
                        showSearchResults();
                    }
                }
                
                @Override
                public void onFailure(Call<List<Product>> call, Throwable t) {
                    progressBar.setVisibility(View.GONE);
                    android.util.Log.e("SearchActivity", "❌ Search error: " + t.getMessage(), t);
                    android.util.Log.e("SearchActivity", "Request URL: " + call.request().url());
                    filteredProducts = new ArrayList<>();
                    showSearchResults();
                }
            });
    }

    private void showDefaultState() {
        llRecentSearches.setVisibility(View.VISIBLE);
        llPopularSearches.setVisibility(View.VISIBLE);
        llSearchResults.setVisibility(View.GONE);
        llEmptyState.setVisibility(View.GONE);
    }

    private void showSearchResults() {
        llRecentSearches.setVisibility(View.GONE);
        llPopularSearches.setVisibility(View.GONE);

        // Check if we have any results (categories or products)
        boolean hasCategories = !filteredCategories.isEmpty();
        boolean hasProducts = !filteredProducts.isEmpty();

        if (!hasCategories && !hasProducts) {
            // No results at all
            llSearchResults.setVisibility(View.GONE);
            llEmptyState.setVisibility(View.VISIBLE);
        } else {
            // Show search results
            llSearchResults.setVisibility(View.VISIBLE);
            llEmptyState.setVisibility(View.GONE);
            
            // Show/hide category results section
            if (hasCategories) {
                llCategoryResults.setVisibility(View.VISIBLE);
                categoryAdapter.setCategories(filteredCategories);
                android.util.Log.d("SearchActivity", "🏷️ Showing " + filteredCategories.size() + " categories");
            } else {
                llCategoryResults.setVisibility(View.GONE);
            }
            
            // Show/hide product results section and update count
            if (hasProducts) {
                tvResultsCount.setText(filteredProducts.size() + " products found");
                productAdapter.setProducts(filteredProducts);
                android.util.Log.d("SearchActivity", "📦 Showing " + filteredProducts.size() + " products");
            } else {
                tvResultsCount.setText("0 products found");
                productAdapter.setProducts(new ArrayList<>());
            }
        }
    }
}
