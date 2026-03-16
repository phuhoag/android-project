package com.example.ecommecer_project.view.favorites;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommecer_project.R;
import com.example.ecommecer_project.adapter.ProductAdapter;
import com.example.ecommecer_project.model.Product;
import com.example.ecommecer_project.util.FavoritesManager;
import com.example.ecommecer_project.view.collections.CollectionsActivity;
import com.example.ecommecer_project.view.home.HomeActivity;
import com.example.ecommecer_project.view.product.ProductDetailActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import java.util.List;

/**
 * Favorites Activity - Shows user's favorite products
 */
public class FavoritesActivity extends AppCompatActivity implements FavoritesManager.OnFavoritesChangeListener {

    private MaterialToolbar toolbar;
    private RecyclerView rvFavorites;
    private LinearLayout llEmptyState;
    private MaterialButton btnBrowseProducts;
    private BottomNavigationView bottomNavigation;

    private ProductAdapter productAdapter;
    private FavoritesManager favoritesManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        favoritesManager = FavoritesManager.getInstance(this);
        
        initViews();
        setupToolbar();
        setupRecyclerView();
        setupBottomNavigation();
        setupEmptyState();
        loadFavorites();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        rvFavorites = findViewById(R.id.rvFavorites);
        llEmptyState = findViewById(R.id.llEmptyState);
        btnBrowseProducts = findViewById(R.id.btnBrowseProducts);
        bottomNavigation = findViewById(R.id.bottomNavigation);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
    }

    private void setupRecyclerView() {
        productAdapter = new ProductAdapter(new ProductAdapter.OnProductClickListener() {
            @Override
            public void onProductClick(Product product) {
                // Navigate to product detail
                Intent intent = new Intent(FavoritesActivity.this, ProductDetailActivity.class);
                intent.putExtra(ProductDetailActivity.EXTRA_PRODUCT, product);
                startActivity(intent);
            }

            @Override
            public void onFavoriteClick(Product product) {
                // Toggle favorite
                favoritesManager.toggleFavorite(product);
                // The adapter will be updated via the listener
            }
        });

        GridLayoutManager layoutManager = new GridLayoutManager(this, 2);
        rvFavorites.setLayoutManager(layoutManager);
        rvFavorites.setAdapter(productAdapter);
    }

    private void setupBottomNavigation() {
        bottomNavigation.setSelectedItemId(R.id.nav_favorites);
        
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_collection) {
                startActivity(new Intent(this, CollectionsActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_favorites) {
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(this, com.example.ecommecer_project.view.profile.ProfileActivity.class));
                finish();
                return true;
            }
            
            return false;
        });
    }

    private void setupEmptyState() {
        btnBrowseProducts.setOnClickListener(v -> {
            // Navigate to home
            startActivity(new Intent(this, HomeActivity.class));
            finish();
        });
    }

    private void loadFavorites() {
        List<Product> favorites = favoritesManager.getFavoriteProducts();
        
        if (favorites.isEmpty()) {
            showEmptyState();
        } else {
            showFavorites(favorites);
        }
    }

    private void showEmptyState() {
        rvFavorites.setVisibility(View.GONE);
        llEmptyState.setVisibility(View.VISIBLE);
    }

    private void showFavorites(List<Product> favorites) {
        rvFavorites.setVisibility(View.VISIBLE);
        llEmptyState.setVisibility(View.GONE);
        
        // Sync favorite states
        favoritesManager.syncProductsFavoriteState(favorites);
        productAdapter.setProducts(favorites);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Register listener
        favoritesManager.addListener(this);
        // Refresh favorites in case they changed in another screen
        loadFavorites();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Unregister listener
        favoritesManager.removeListener(this);
    }

    @Override
    public void onFavoritesChanged() {
        // Reload favorites when they change
        runOnUiThread(this::loadFavorites);
    }
}
