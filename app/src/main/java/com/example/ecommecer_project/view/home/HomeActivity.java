package com.example.ecommecer_project.view.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommecer_project.R;
import com.example.ecommecer_project.adapter.CategoryAdapter;
import com.example.ecommecer_project.adapter.ProductAdapter;
import com.example.ecommecer_project.data.repository.CategoryRepositoryImpl;
import com.example.ecommecer_project.data.repository.ProductRepositoryImpl;
import com.example.ecommecer_project.model.Category;
import com.example.ecommecer_project.model.Product;
import com.example.ecommecer_project.presenter.home.HomePresenter;
import com.example.ecommecer_project.presenter.home.HomePresenterImpl;
import com.example.ecommecer_project.util.CartManager;
import com.example.ecommecer_project.util.CartSyncHelper;
import com.example.ecommecer_project.util.CategoryImageMapper;
import com.example.ecommecer_project.util.FavoritesManager;
import com.example.ecommecer_project.util.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import java.util.List;

/**
 * Home Activity - Main screen showing categories and products
 */
public class HomeActivity extends AppCompatActivity implements HomeView, CartManager.CartUpdateListener {

    private ImageView ivMenu, ivSearch, ivShoppingBag;
    private TextView tvCartBadge;
    private FrameLayout flShoppingBag;
    private MaterialButton btnShopCollection;
    private RecyclerView rvCategories, rvProducts;
    private TextView tvViewAll;
    private BottomNavigationView bottomNavigation;

    private CategoryAdapter categoryAdapter;
    private ProductAdapter productAdapter;
    private FavoritesManager favoritesManager;
    private CartManager cartManager;
    private CartSyncHelper cartSyncHelper;
    private SessionManager sessionManager;
    private HomePresenter presenter;
    
    private String selectedCategory = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        favoritesManager = FavoritesManager.getInstance(this);
        cartManager = CartManager.getInstance(this);
        cartSyncHelper = new CartSyncHelper(this);
        sessionManager = SessionManager.getInstance(this);
        
        // Initialize presenter
        presenter = new HomePresenterImpl(
            ProductRepositoryImpl.getInstance(),
            CategoryRepositoryImpl.getInstance()
        );
        presenter.attachView(this);
        
        initViews();
        setupRecyclerViews();
        setupListeners();
        loadData();
    }

    private void initViews() {
        ivMenu = findViewById(R.id.ivMenu);
        ivSearch = findViewById(R.id.ivSearch);
        ivShoppingBag = findViewById(R.id.ivShoppingBag);
        tvCartBadge = findViewById(R.id.tvCartBadge);
        flShoppingBag = findViewById(R.id.flShoppingBag);
        btnShopCollection = findViewById(R.id.btnShopCollection);
        rvCategories = findViewById(R.id.rvCategories);
        rvProducts = findViewById(R.id.rvProducts);
        tvViewAll = findViewById(R.id.tvViewAll);
        bottomNavigation = findViewById(R.id.bottomNavigation);
    }

    private void setupRecyclerViews() {
        // Categories RecyclerView - Horizontal
        LinearLayoutManager categoryLayoutManager = new LinearLayoutManager(
            this, LinearLayoutManager.HORIZONTAL, false);
        rvCategories.setLayoutManager(categoryLayoutManager);
        
        categoryAdapter = new CategoryAdapter(category -> {
            // Handle category click
            handleCategoryClick(category);
        });
        rvCategories.setAdapter(categoryAdapter);

        // Products RecyclerView - Grid
        GridLayoutManager productLayoutManager = new GridLayoutManager(this, 2);
        rvProducts.setLayoutManager(productLayoutManager);
        
        productAdapter = new ProductAdapter(new ProductAdapter.OnProductClickListener() {
            @Override
            public void onProductClick(Product product) {
                // Navigate to product detail
                Intent intent = new Intent(HomeActivity.this, com.example.ecommecer_project.view.product.ProductDetailActivity.class);
                intent.putExtra(com.example.ecommecer_project.view.product.ProductDetailActivity.EXTRA_PRODUCT, product);
                startActivity(intent);
            }

            @Override
            public void onFavoriteClick(Product product) {
                // Toggle favorite using FavoritesManager
                favoritesManager.toggleFavorite(product);
                productAdapter.notifyDataSetChanged();
                Toast.makeText(HomeActivity.this, product.isFavorite() ? "Added to favorites" : "Removed from favorites", Toast.LENGTH_SHORT).show();
            }
        });
        rvProducts.setAdapter(productAdapter);
    }

    private void setupListeners() {
        ivMenu.setOnClickListener(v -> {
            // Open navigation drawer or menu
        });

        ivSearch.setOnClickListener(v -> {
            // Navigate to search
            Intent intent = new Intent(HomeActivity.this, com.example.ecommecer_project.view.search.SearchActivity.class);
            startActivity(intent);
        });

        flShoppingBag.setOnClickListener(v -> openCartWithLatestData());

        btnShopCollection.setOnClickListener(v -> {
            // Navigate to collections
            Intent intent = new Intent(HomeActivity.this, com.example.ecommecer_project.view.collections.CollectionsActivity.class);
            startActivity(intent);
        });

        tvViewAll.setOnClickListener(v -> {
            // Navigate to all trending products
        });

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                // Already on home
                return true;
            } else if (itemId == R.id.nav_collection) {
                // Navigate to collection
                Intent intent = new Intent(HomeActivity.this, com.example.ecommecer_project.view.collections.CollectionsActivity.class);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_favorites) {
                // Navigate to favorites
                Intent intent = new Intent(HomeActivity.this, com.example.ecommecer_project.view.favorites.FavoritesActivity.class);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_profile) {
                // Navigate to profile
                Intent intent = new Intent(HomeActivity.this, com.example.ecommecer_project.view.profile.ProfileActivity.class);
                startActivity(intent);
                return true;
            }
            return false;
        });
    }

    private void loadData() {
        // Load categories from API
        presenter.loadCategories();
        
        // Load products (all products initially)
        loadProducts();
    }
    
    private void loadProducts() {
        // Load products with category filter
        if (selectedCategory != null && !selectedCategory.isEmpty()) {
            presenter.loadProductsByCategory(selectedCategory);
        } else {
            // Load mock products for now (you can replace with presenter.loadProducts() when backend has products)
            loadMockProducts();
        }
    }
    
    private void handleCategoryClick(Category category) {
        // Update selected category
        String newCategory = category.getName();
        
        // If clicking the same category, do nothing
        if (newCategory.equals(selectedCategory)) {
            return;
        }
        
        selectedCategory = newCategory;
        
        // Update category selection state
        updateCategorySelection(category);
        
        // Load products for selected category
        loadProducts();
    }
    
    private void updateCategorySelection(Category clickedCategory) {
        // Update all categories active state
        List<Category> allCategories = categoryAdapter.getCategories();
        if (allCategories != null) {
            for (Category cat : allCategories) {
                cat.setActive(cat.getId().equals(clickedCategory.getId()));
            }
            categoryAdapter.notifyDataSetChanged();
        }
    }

    // Temporary mock products until backend has products API
    private void loadMockProducts() {
        List<Product> products = java.util.Arrays.asList(
            createProduct("1", "Silk Midi Dress", "Dresses", 450.00, "treangding_1"),
            createProduct("2", "Structured Blazer", "Outerwear", 890.00, "treangding_2"),
            createProduct("3", "Leather Ankle Boots", "Shoes", 650.00, "treangding_3"),
            createProduct("4", "Cashmere Sweater", "New", 380.00, "treangding_4")
        );
        // Sync favorite states with FavoritesManager
        favoritesManager.syncProductsFavoriteState(products);
        productAdapter.setProducts(products);
    }

    private Product createProduct(String id, String name, String category, double price, String imageName) {
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setCategory(category);
        product.setPrice(price);
        product.setStock(20); // Set stock available
        product.setRating(4.5); // Default rating
        product.setReviewCount(100); // Default review count
        // Set drawable resource name (without extension)
        product.setImageUrl(imageName);
        return product;
    }

    // ============ HomeView Interface Implementation ============

    @Override
    public void showCategories(List<Category> categories) {
        runOnUiThread(() -> {
            if (categories != null && !categories.isEmpty()) {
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
                
                // Set first category as active by default
                if (selectedCategory == null) {
                    categories.get(0).setActive(true);
                    selectedCategory = categories.get(0).getName();
                }
                categoryAdapter.setCategories(categories);
            }
        });
    }

    @Override
    public void showProducts(List<Product> products) {
        runOnUiThread(() -> {
            if (products != null && !products.isEmpty()) {
                // Sync favorite states
                favoritesManager.syncProductsFavoriteState(products);
                productAdapter.setProducts(products);
            }
        });
    }

    @Override
    public void navigateToProductDetail(Product product) {
        Intent intent = new Intent(this, com.example.ecommecer_project.view.product.ProductDetailActivity.class);
        intent.putExtra(com.example.ecommecer_project.view.product.ProductDetailActivity.EXTRA_PRODUCT, product);
        startActivity(intent);
    }

    @Override
    public void showEmptyState() {
        runOnUiThread(() -> {
            Toast.makeText(this, "No products available", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public void showLoading() {
        // Show loading indicator if needed
    }

    @Override
    public void hideLoading() {
        // Hide loading indicator if needed
    }

    @Override
    public void showError(String message) {
        runOnUiThread(() -> {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public void showMessage(String message) {
        runOnUiThread(() -> {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cartManager.registerListener(this);
        updateCartBadge();
    }

    @Override
    protected void onPause() {
        super.onPause();
        cartManager.unregisterListener(this);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (presenter != null) {
            presenter.detachView();
        }
    }

    private void updateCartBadge() {
        int cartCount = cartManager.getCartItemCount();
        if (cartCount > 0) {
            tvCartBadge.setVisibility(android.view.View.VISIBLE);
            tvCartBadge.setText(String.valueOf(cartCount));
        } else {
            tvCartBadge.setVisibility(android.view.View.GONE);
        }
    }

    private void openCartWithLatestData() {
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(HomeActivity.this, com.example.ecommecer_project.view.cart.CartActivity.class));
            return;
        }

        cartSyncHelper.loadCartFromBackend(new CartSyncHelper.OnSyncCompleteListener() {
            @Override
            public void onSyncComplete() {
                runOnUiThread(() -> startActivity(new Intent(HomeActivity.this, com.example.ecommecer_project.view.cart.CartActivity.class)));
            }

            @Override
            public void onSyncFailed(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(HomeActivity.this, "Không thể đồng bộ giỏ hàng, mở dữ liệu cục bộ", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(HomeActivity.this, com.example.ecommecer_project.view.cart.CartActivity.class));
                });
            }
        });
    }

    @Override
    public void onCartUpdated(int itemCount, double totalPrice) {
        runOnUiThread(this::updateCartBadge);
    }
}
