package com.example.ecommecer_project.view.collections;

import java.util.ArrayList;
import java.util.List;

import android.view.View;
import android.widget.ImageView;

import com.example.ecommecer_project.R;
import com.example.ecommecer_project.adapter.ProductAdapter;
import com.example.ecommecer_project.data.repository.EcommerceRepository;
import com.example.ecommecer_project.model.Product;
import com.example.ecommecer_project.util.FavoritesManager;
import com.example.ecommecer_project.view.home.HomeActivity;
import com.example.ecommecer_project.view.search.SearchActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CollectionDetailActivity extends AppCompatActivity {

    private static final String TAG = "CollectionDetail";

    private MaterialToolbar toolbar;
    private ImageView ivSearch;
    private MaterialButton btnFilter, btnTops, btnBottoms, btnDresses, btnAccessories;
    private RecyclerView rvProducts;
    private BottomNavigationView bottomNavigation;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ProgressBar progressBar;
    private ProductAdapter productAdapter;
    private EcommerceRepository repository;
    private FavoritesManager favoritesManager;
    
    private String collectionName;
    private String collectionId;
    private String currentFilter = "all";
    private List<Product> allProducts = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_collection_detail);

        repository = EcommerceRepository.getInstance();
        favoritesManager = FavoritesManager.getInstance(this);

        getIntentData();
        initViews();
        setupToolbar();
        setupRecyclerView();
        setupButtons();
        setupBottomNavigation();
        setupSwipeRefresh();
        loadProducts();
    }

    private void getIntentData() {
        Intent intent = getIntent();
        if (intent != null) {
            collectionId = intent.getStringExtra("collection_id");
            collectionName = intent.getStringExtra("collection_name");
            if (collectionName == null) {
                collectionName = "Summer Collections";
            }
        }
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        ivSearch = findViewById(R.id.ivSearch);
        btnFilter = findViewById(R.id.btnFilter);
        btnTops = findViewById(R.id.btnTops);
        btnBottoms = findViewById(R.id.btnBottoms);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        progressBar = findViewById(R.id.progressBar);
        btnDresses = findViewById(R.id.btnDresses);
        btnAccessories = findViewById(R.id.btnAccessories);
        rvProducts = findViewById(R.id.rvProducts);
        bottomNavigation = findViewById(R.id.bottomNavigation);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        toolbar.setTitle(collectionName);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
        
        ivSearch.setOnClickListener(v -> {
            startActivity(new Intent(this, SearchActivity.class));
        });
    }

    private void setupRecyclerView() {
        productAdapter = new ProductAdapter(new ProductAdapter.OnProductClickListener() {
            @Override
            public void onProductClick(Product product) {
                Log.d(TAG, "========================================");
                Log.d(TAG, "Product clicked in CollectionDetail:");
                Log.d(TAG, "  ID: " + product.getId());
                Log.d(TAG, "  Name: " + product.getName());
                Log.d(TAG, "  Price: $" + product.getPrice());
                Log.d(TAG, "  Category: " + product.getCategory());
                Log.d(TAG, "  ImageUrl: " + product.getImageUrl());
                Log.d(TAG, "========================================");
                
                Intent intent = new Intent(CollectionDetailActivity.this, 
                    com.example.ecommecer_project.view.product.ProductDetailActivity.class);
                intent.putExtra(com.example.ecommecer_project.view.product.ProductDetailActivity.EXTRA_PRODUCT, product);
                
                Log.d(TAG, "Starting ProductDetailActivity...");
                startActivity(intent);
            }

            @Override
            public void onFavoriteClick(Product product) {
                favoritesManager.toggleFavorite(product);
                productAdapter.notifyDataSetChanged();
                Toast.makeText(CollectionDetailActivity.this, 
                    product.isFavorite() ? "Added to favorites" : "Removed from favorites", 
                    Toast.LENGTH_SHORT).show();
            }
        });
        
        GridLayoutManager layoutManager = new GridLayoutManager(this, 2);
        rvProducts.setLayoutManager(layoutManager);
        rvProducts.setAdapter(productAdapter);
    }

    private void setupButtons() {
        btnFilter.setOnClickListener(v -> {
            currentFilter = "all";
            updateFilterButtons();
            filterAndDisplayProducts();
        });

        btnTops.setOnClickListener(v -> {
            currentFilter = "tops";
            updateFilterButtons();
            filterAndDisplayProducts();
        });

        btnBottoms.setOnClickListener(v -> {
            currentFilter = "bottoms";
            updateFilterButtons();
            filterAndDisplayProducts();
        });

        btnDresses.setOnClickListener(v -> {
            currentFilter = "dresses";
            updateFilterButtons();
            filterAndDisplayProducts();
        });

        btnAccessories.setOnClickListener(v -> {
            currentFilter = "accessories";
            updateFilterButtons();
            filterAndDisplayProducts();
        });
    }

    private void updateFilterButtons() {
        // Reset all buttons to default state
        btnTops.setBackgroundColor(getColor(R.color.primary_light));
        btnBottoms.setBackgroundColor(getColor(R.color.primary_light));
        btnDresses.setBackgroundColor(getColor(R.color.primary_light));
        btnAccessories.setBackgroundColor(getColor(R.color.primary_light));
        
        btnTops.setTextColor(getColor(R.color.text_primary));
        btnBottoms.setTextColor(getColor(R.color.text_primary));
        btnDresses.setTextColor(getColor(R.color.text_primary));
        btnAccessories.setTextColor(getColor(R.color.text_primary));

        // Highlight selected button with white background
        if (currentFilter.equals("tops")) {
            btnTops.setBackgroundColor(getColor(R.color.luxe_primary));
            btnTops.setTextColor(getColor(R.color.white));
        } else if (currentFilter.equals("bottoms")) {
            btnBottoms.setBackgroundColor(getColor(R.color.luxe_primary));
            btnBottoms.setTextColor(getColor(R.color.white));
        } else if (currentFilter.equals("dresses")) {
            btnDresses.setBackgroundColor(getColor(R.color.luxe_primary));
            btnDresses.setTextColor(getColor(R.color.white));
        } else if (currentFilter.equals("accessories")) {
            btnAccessories.setBackgroundColor(getColor(R.color.luxe_primary));
            btnAccessories.setTextColor(getColor(R.color.white));
        }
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
                // TODO: Navigate to Favorites Activity
                Toast.makeText(this, "Favorites", Toast.LENGTH_SHORT).show();
                return true;
            } else if (itemId == R.id.nav_collection) {
                startActivity(new Intent(this, CollectionsActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_profile) {
                Toast.makeText(this, "Profile", Toast.LENGTH_SHORT).show();
                return true;
            }
            
            return false;
        });
    }

    private void setupSwipeRefresh() {
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setOnRefreshListener(() -> {
                Log.d(TAG, "Refreshing collection products...");
                loadProducts();
            });
            swipeRefreshLayout.setColorSchemeResources(
                R.color.primary,
                R.color.primary_dark
            );
        }
    }

    private void loadProducts() {
        if (collectionId == null) {
            Toast.makeText(this, "Invalid collection ID", Toast.LENGTH_SHORT).show();
            loadFallbackProducts();
            return;
        }

        showLoading(true);
        
        try {
            int id = Integer.parseInt(collectionId);
            repository.getCollectionProducts(id).enqueue(new Callback<List<Product>>() {
                @Override
                public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                    showLoading(false);
                    
                    if (response.isSuccessful() && response.body() != null) {
                        allProducts = response.body();
                        Log.d(TAG, "========================================");
                        Log.d(TAG, "Loaded " + allProducts.size() + " products from collection " + collectionId);
                        
                        // Debug: Print first product details
                        if (allProducts.size() > 0) {
                            Product firstProduct = allProducts.get(0);
                            Log.d(TAG, "First product details:");
                            Log.d(TAG, "  ID: " + firstProduct.getId());
                            Log.d(TAG, "  Name: " + firstProduct.getName());
                            Log.d(TAG, "  Price: $" + firstProduct.getPrice());
                            Log.d(TAG, "  Category: " + firstProduct.getCategory());
                            Log.d(TAG, "  ImageUrl: " + firstProduct.getImageUrl());
                            Log.d(TAG, "  GalleryImages: " + firstProduct.getGalleryImages());
                            Log.d(TAG, "  Stock: " + firstProduct.getStock());
                        }
                        Log.d(TAG, "========================================");
                        
                        filterAndDisplayProducts();
                    } else {
                        Log.e(TAG, "Failed to load products: " + response.code());
                        Toast.makeText(CollectionDetailActivity.this, 
                            "Failed to load products", Toast.LENGTH_SHORT).show();
                        loadFallbackProducts();
                    }
                }

                @Override
                public void onFailure(Call<List<Product>> call, Throwable t) {
                    showLoading(false);
                    Log.e(TAG, "Error loading products", t);
                    Toast.makeText(CollectionDetailActivity.this, 
                        "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    loadFallbackProducts();
                }
            });
        } catch (NumberFormatException e) {
            showLoading(false);
            Log.e(TAG, "Invalid collection ID format: " + collectionId);
            loadFallbackProducts();
        }
    }
    
    private void filterAndDisplayProducts() {
        List<Product> filteredProducts = new ArrayList<>();
        
        Log.d(TAG, "========================================");
        Log.d(TAG, "Filtering from " + allProducts.size() + " total products");
        
        for (int i = 0; i < allProducts.size(); i++) {
            Product product = allProducts.get(i);
            String category = product.getCategory() != null ? product.getCategory().toLowerCase() : "";
            
            boolean shouldAdd = false;
            if (currentFilter.equals("all")) {
                shouldAdd = true;
            } else if (currentFilter.equals("tops") && category.contains("top")) {
                shouldAdd = true;
            } else if (currentFilter.equals("bottoms") && category.contains("bottom")) {
                shouldAdd = true;
            } else if (currentFilter.equals("dresses") && category.contains("dress")) {
                shouldAdd = true;
            } else if (currentFilter.equals("accessories") && category.contains("accessor")) {
                shouldAdd = true;
            }
            
            if (shouldAdd) {
                Log.d(TAG, "Adding product[" + i + "]: ID=" + product.getId() + ", Name=" + product.getName() + ", Price=$" + product.getPrice());
                filteredProducts.add(product);
            }
        }
        
        Log.d(TAG, "Filtered " + filteredProducts.size() + " products with filter: " + currentFilter);
        Log.d(TAG, "========================================");
        
        // Sync favorite states
        favoritesManager.syncProductsFavoriteState(filteredProducts);
        productAdapter.setProducts(filteredProducts);
    }
    
    private void loadFallbackProducts() {
        allProducts = new ArrayList<>();
        
        // Sample products - filter based on currentFilter
        if (currentFilter.equals("all") || currentFilter.equals("tops")) {
            Product p2 = new Product("2", "Essential Linen Shirt", "Classic white linen shirt", 85.0, "collection_2");
            p2.setCategory("Tops");
            p2.setRating(4.5);
            allProducts.add(p2);
        }
        
        if (currentFilter.equals("all") || currentFilter.equals("dresses")) {
            Product p1 = new Product("1", "Silk Midi Wrap Dress", "Elegant silk wrap dress", 120.0, "collection_1");
            p1.setCategory("Dresses");
            p1.setRating(4.8);
            p1.setFavorite(true);
            allProducts.add(p1);
            
            Product p3 = new Product("3", "Cotton Sun Dress", "Comfortable cotton dress", 95.0, "collection_3");
            p3.setCategory("Dresses");
            p3.setRating(4.9);
            allProducts.add(p3);
        }
        
        if (currentFilter.equals("all") || currentFilter.equals("bottoms")) {
            Product p4 = new Product("4", "High-Waisted Linen Pants", "Stylish high-waisted pants", 78.0, "collection_4");
            p4.setCategory("Bottoms");
            p4.setRating(4.7);
            p4.setFavorite(true);
            allProducts.add(p4);
        }
        
        if (currentFilter.equals("all") || currentFilter.equals("accessories")) {
            Product p5 = new Product("5", "Summer Straw Hat", "Trendy straw hat", 45.0, "collection_5");
            p5.setCategory("Accessories");
            p5.setRating(4.6);
            allProducts.add(p5);
            
            Product p6 = new Product("6", "Leather Crossbody Bag", "Premium leather bag", 125.0, "collection_6");
            p6.setCategory("Accessories");
            p6.setRating(4.8);
            allProducts.add(p6);
        }

        Log.d(TAG, "Using fallback data: " + allProducts.size() + " products");
        filterAndDisplayProducts();
    }
    
    private void showLoading(boolean show) {
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setRefreshing(show);
        }
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}
