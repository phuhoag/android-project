package com.example.ecommecer_project.view.collections;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommecer_project.R;
import com.example.ecommecer_project.adapter.CategoryAdapter;
import com.example.ecommecer_project.adapter.ProductAdapter;
import com.example.ecommecer_project.data.api.RetrofitClient;
import com.example.ecommecer_project.data.repository.EcommerceRepository;
import com.example.ecommecer_project.model.Category;
import com.example.ecommecer_project.model.PageResponse;
import com.example.ecommecer_project.model.Product;
import com.example.ecommecer_project.util.CategoryImageMapper;
import com.example.ecommecer_project.util.FavoritesManager;
import com.example.ecommecer_project.view.home.HomeActivity;
import com.example.ecommecer_project.view.search.SearchActivity;
import com.example.ecommecer_project.view.product.ProductDetailActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CollectionsActivity extends AppCompatActivity {

    private static final String TAG = "CollectionsActivity";
    private static final int PAGE_SIZE = 10; // Number of items per page
    
    private MaterialToolbar toolbar;
    private ImageView ivSearch;
    private RecyclerView rvCategories;  // NEW: Category RecyclerView
    private RecyclerView rvCollections;
    private BottomNavigationView bottomNavigation;
    private ProgressBar progressBar;
    private ProductAdapter productAdapter;
    private CategoryAdapter categoryAdapter;  // NEW
    private EcommerceRepository repository;
    private FavoritesManager favoritesManager;
    private List<Product> allProducts = new ArrayList<>();
    private List<Category> categories = new ArrayList<>();  // NEW
    private Integer selectedCategoryId = null;  // NEW: Track selected category
    
    // Pagination variables
    private int currentPage = 0;
    private boolean isLoading = false;
    private boolean isLastPage = false;
    private int totalPages = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_collections);

        repository = EcommerceRepository.getInstance();
        favoritesManager = FavoritesManager.getInstance(this);
        
        initViews();
        setupToolbar();
        setupCategoryRecyclerView();  // NEW
        setupRecyclerView();
        setupBottomNavigation();
        loadCategories();  // NEW
        loadProducts();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        ivSearch = findViewById(R.id.ivSearch);
        rvCategories = findViewById(R.id.rvCategories);  // NEW
        rvCollections = findViewById(R.id.rvProducts); // Using same ID from layout
        bottomNavigation = findViewById(R.id.bottomNavigation);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
        
        ivSearch.setOnClickListener(v -> startActivity(new Intent(this, SearchActivity.class)));
    }

    /**
     * Setup category RecyclerView with horizontal layout
     */
    private void setupCategoryRecyclerView() {
        LinearLayoutManager categoryLayoutManager = new LinearLayoutManager(
            this, LinearLayoutManager.HORIZONTAL, false);
        rvCategories.setLayoutManager(categoryLayoutManager);
        
        categoryAdapter = new CategoryAdapter(category -> {
            // Handle category selection
            selectedCategoryId = Integer.parseInt(category.getId());
            Log.d(TAG, "Selected category: " + category.getName() + " (ID: " + selectedCategoryId + ")");
            
            // Reload products filtered by category
            currentPage = 0;
            allProducts.clear();
            isLastPage = false;
            loadProductsByCategory(selectedCategoryId);
        });
        
        // Add "All" category at the beginning
        rvCategories.setAdapter(categoryAdapter);
    }

    private void setupRecyclerView() {
        productAdapter = new ProductAdapter(new ProductAdapter.OnProductClickListener() {
            @Override
            public void onProductClick(Product product) {
                // Navigate to ProductDetailActivity
                Intent intent = new Intent(CollectionsActivity.this, ProductDetailActivity.class);
                intent.putExtra(ProductDetailActivity.EXTRA_PRODUCT, product);
                startActivity(intent);
            }

            @Override
            public void onFavoriteClick(Product product) {
                // Toggle favorite using FavoritesManager
                favoritesManager.toggleFavorite(product);
                productAdapter.notifyDataSetChanged();
                Toast.makeText(CollectionsActivity.this, 
                    product.isFavorite() ? "Added to favorites" : "Removed from favorites", 
                    Toast.LENGTH_SHORT).show();
            }
        });
        
        GridLayoutManager layoutManager = new GridLayoutManager(this, 2);
        rvCollections.setLayoutManager(layoutManager);
        rvCollections.setAdapter(productAdapter);
        
        // Add scroll listener for pagination
        rvCollections.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                
                // Check if scrolling down
                if (dy > 0) {
                    int visibleItemCount = layoutManager.getChildCount();
                    int totalItemCount = layoutManager.getItemCount();
                    int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();
                    
                    // Check if reached end and can load more
                    if (!isLoading && !isLastPage) {
                        if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount 
                            && firstVisibleItemPosition >= 0
                            && totalItemCount >= PAGE_SIZE) {
                            // Load next page
                            loadMoreProducts();
                        }
                    }
                }
            }
        });
    }

    private void setupBottomNavigation() {
        bottomNavigation.setSelectedItemId(R.id.nav_collection);
        
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_favorites) {
                startActivity(new Intent(this, com.example.ecommecer_project.view.favorites.FavoritesActivity.class));
                return true;
            } else if (itemId == R.id.nav_collection) {
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(this, com.example.ecommecer_project.view.profile.ProfileActivity.class));
                finish();
                return true;
            }
            
            return false;
        });
    }

    /**
     * Load first page of products with pagination
     */
    private void loadProducts() {
        currentPage = 0;
        allProducts.clear();
        isLastPage = false;
        loadProductsPage(currentPage);
    }
    
    /**
     * Load categories for filtering
     */
    private void loadCategories() {
        Log.d(TAG, "Loading categories from API");
        
        RetrofitClient.getClient()
            .create(com.example.ecommecer_project.data.api.ApiService.class)
            .getAllCategories()
            .enqueue(new Callback<List<Category>>() {
                @Override
                public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        categories = response.body();
                        Log.d(TAG, "✅ Loaded " + categories.size() + " categories");
                        
                        // Auto-map drawable images to categories based on their names
                        for (Category category : categories) {
                            // If category doesn't have image URL from backend, try to map from drawable
                            if (category.getImageUrl() == null || category.getImageUrl().isEmpty() || 
                                !category.getImageUrl().startsWith("http")) {
                                String imageName = CategoryImageMapper.getImageResourceName(category.getName());
                                if (imageName != null) {
                                    category.setImageUrl(imageName);
                                }
                            }
                        }
                        
                        // Update adapter
                        if (categoryAdapter != null) {
                            categoryAdapter.setCategories(categories);
                        }
                    } else {
                        Log.e(TAG, "Failed to load categories: " + response.code());
                    }
                }
                
                @Override
                public void onFailure(Call<List<Category>> call, Throwable t) {
                    Log.e(TAG, "Error loading categories", t);
                }
            });
    }
    
    /**
     * Load products filtered by category
     */
    private void loadProductsByCategory(Integer categoryId) {
        if (isLoading) return;
        
        isLoading = true;
        showLoading(true);
        
        Log.d(TAG, "Loading products for category ID: " + categoryId);
        
        RetrofitClient.getClient()
            .create(com.example.ecommecer_project.data.api.ApiService.class)
            .getProductsByCategory(categoryId)
            .enqueue(new Callback<List<Product>>() {
                @Override
                public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                    isLoading = false;
                    showLoading(false);
                    
                    if (response.isSuccessful() && response.body() != null) {
                        List<Product> products = response.body();
                        Log.d(TAG, "✅ Loaded " + products.size() + " products for category");
                        
                        allProducts = products;
                        productAdapter.setProducts(allProducts);
                        
                        Toast.makeText(CollectionsActivity.this, 
                            "Loaded " + products.size() + " products", 
                            Toast.LENGTH_SHORT).show();
                    } else {
                        Log.e(TAG, "Failed to load products by category: " + response.code());
                        Toast.makeText(CollectionsActivity.this, 
                            "Failed to load products", Toast.LENGTH_SHORT).show();
                    }
                }
                
                @Override
                public void onFailure(Call<List<Product>> call, Throwable t) {
                    isLoading = false;
                    showLoading(false);
                    Log.e(TAG, "Error loading products by category", t);
                    Toast.makeText(CollectionsActivity.this, 
                        "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
    }
    
    /**
     * Load more products (next page) when scrolling
     */
    private void loadMoreProducts() {
        if (!isLoading && !isLastPage) {
            currentPage++;
            loadProductsPage(currentPage);
        }
    }
    
    /**
     * Load products for a specific page
     */
    private void loadProductsPage(int page) {
        if (isLoading) return;
        
        isLoading = true;
        showLoading(true);
        
        Log.d(TAG, "Loading products page: " + page + ", size: " + PAGE_SIZE);
        
        repository.getProductsWithPagination(page, PAGE_SIZE).enqueue(new Callback<PageResponse<Product>>() {
            @Override
            public void onResponse(Call<PageResponse<Product>> call, Response<PageResponse<Product>> response) {
                isLoading = false;
                showLoading(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    PageResponse<Product> pageResponse = response.body();
                    List<Product> newProducts = pageResponse.getContent();
                    
                    totalPages = pageResponse.getTotalPages();
                    isLastPage = pageResponse.isLast();
                    
                    Log.d(TAG, "✅ Loaded page " + page + ": " + newProducts.size() + " products");
                    Log.d(TAG, "   Total pages: " + totalPages + ", Is last: " + isLastPage);
                    
                    // Add new products to list
                    int oldSize = allProducts.size();
                    allProducts.addAll(newProducts);
                    
                    if (page == 0) {
                        // First page - set all products
                        productAdapter.setProducts(allProducts);
                    } else {
                        // Next pages - notify items added
                        productAdapter.notifyItemRangeInserted(oldSize, newProducts.size());
                    }
                    
                    Toast.makeText(CollectionsActivity.this, 
                        "Loaded " + newProducts.size() + " products (Page " + (page + 1) + "/" + totalPages + ")", 
                        Toast.LENGTH_SHORT).show();
                } else {
                    Log.e(TAG, "❌ Failed to load products: " + response.code() + " - " + response.message());
                    Toast.makeText(CollectionsActivity.this, 
                        "Failed to load products: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<PageResponse<Product>> call, Throwable t) {
                isLoading = false;
                showLoading(false);
                Log.e(TAG, "❌ Error loading products from API", t);
                Toast.makeText(CollectionsActivity.this, 
                    "Error: " + t.getMessage() + "\n\nCheck if Spring Boot backend is running on " + 
                    com.example.ecommecer_project.util.Constants.BASE_URL, 
                    Toast.LENGTH_LONG).show();
            }
        });
    }
    
    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh products when returning to this screen
        Log.d(TAG, "onResume - Refreshing products from API");
        loadProducts();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}
