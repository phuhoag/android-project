package com.example.ecommecer_project.view.product;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.example.ecommecer_project.R;
import com.example.ecommecer_project.adapter.GalleryAdapter;
import com.example.ecommecer_project.model.Product;
import com.example.ecommecer_project.util.CartManager;
import com.example.ecommecer_project.util.CartSyncHelper;
import com.example.ecommecer_project.util.FavoritesManager;
import com.example.ecommecer_project.util.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

/**
 * Product Detail Activity - Shows detailed product information with image gallery
 */
public class ProductDetailActivity extends AppCompatActivity {

    public static final String EXTRA_PRODUCT = "extra_product";
    public static final String EXTRA_PRODUCT_ID = "extra_product_id";

    private MaterialToolbar toolbar;
    private ViewPager2 viewPagerGallery;
    private TextView tvGalleryIndicator;
    private FloatingActionButton fabFavorite;
    private TextView tvCategory, tvProductName, tvRating, tvReviewCount, tvPrice, tvDescription;
    private TextView tvStockStatus;
    private ChipGroup chipGroupSize;
    private MaterialButton btnAddToCart;
    private ProgressBar progressBar;

    private GalleryAdapter galleryAdapter;
    private FavoritesManager favoritesManager;
    private CartManager cartManager;
    private CartSyncHelper cartSyncHelper;
    private SessionManager sessionManager;
    private Product product;
    private String selectedSize = "M";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        favoritesManager = FavoritesManager.getInstance(this);
        cartManager = CartManager.getInstance(this);
        cartSyncHelper = new CartSyncHelper(this);
        sessionManager = SessionManager.getInstance(this);
        
        initViews();
        setupToolbar();
        setupGallery();
        loadProductData();
        setupListeners();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        viewPagerGallery = findViewById(R.id.viewPagerGallery);
        tvGalleryIndicator = findViewById(R.id.tvGalleryIndicator);
        fabFavorite = findViewById(R.id.fabFavorite);
        tvCategory = findViewById(R.id.tvCategory);
        tvProductName = findViewById(R.id.tvProductName);
        tvRating = findViewById(R.id.tvRating);
        tvReviewCount = findViewById(R.id.tvReviewCount);
        tvPrice = findViewById(R.id.tvPrice);
        tvDescription = findViewById(R.id.tvDescription);
        tvStockStatus = findViewById(R.id.tvStockStatus);
        chipGroupSize = findViewById(R.id.chipGroupSize);
        btnAddToCart = findViewById(R.id.btnAddToCart);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupGallery() {
        galleryAdapter = new GalleryAdapter();
        viewPagerGallery.setAdapter(galleryAdapter);

        viewPagerGallery.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                updateGalleryIndicator(position);
            }
        });
    }

    private void loadProductData() {
        // Get product from intent - ALWAYS use the passed product object
        if (getIntent().hasExtra(EXTRA_PRODUCT)) {
            product = getIntent().getParcelableExtra(EXTRA_PRODUCT);
            Log.d("ProductDetailActivity", "========================================");
            Log.d("ProductDetailActivity", "Received product from intent:");
            if (product != null) {
                Log.d("ProductDetailActivity", "  ID: " + product.getId());
                Log.d("ProductDetailActivity", "  Name: " + product.getName());
                Log.d("ProductDetailActivity", "  Price: $" + product.getPrice());
                Log.d("ProductDetailActivity", "  Category: " + product.getCategory());
                Log.d("ProductDetailActivity", "  ImageUrl: " + product.getImageUrl());
                Log.d("ProductDetailActivity", "  GalleryImages: " + product.getGalleryImages());
                Log.d("ProductDetailActivity", "========================================");
                
                // Display product info immediately
                displayProductInfo();
                loadProductGallery();
                return;
            } else {
                Log.e("ProductDetailActivity", "  Product is NULL after Parcelable!");
            }
            Log.d("ProductDetailActivity", "========================================");
        }
        
        // Fallback: If no product or parcelable failed, show error
        Log.e("ProductDetailActivity", "FATAL: No valid product data received!");
        Toast.makeText(this, "Error: Product data not available", Toast.LENGTH_LONG).show();
        finish();
    }

    private void displayProductInfo() {
        tvCategory.setText(product.getCategory() != null ? product.getCategory().toUpperCase() : "PRODUCT");
        tvProductName.setText(product.getName());
        tvPrice.setText(String.format(Locale.US, "$%.0f", product.getPrice()));

        if (product.getRating() > 0) {
            tvRating.setText(String.format(Locale.US, "%.1f", product.getRating()));
        } else {
            tvRating.setText("4.5");
        }

        if (product.getReviewCount() > 0) {
            tvReviewCount.setText(String.format(Locale.US, "(%d reviews)", product.getReviewCount()));
        } else {
            tvReviewCount.setText("(120 reviews)");
        }

        if (product.getDescription() != null && !product.getDescription().isEmpty()) {
            tvDescription.setText(product.getDescription());
        }

        // Stock status
        if (product.getStock() > 0) {
            tvStockStatus.setText("✓ In Stock");
            tvStockStatus.setTextColor(getColor(R.color.success_color));
            btnAddToCart.setEnabled(true);
            btnAddToCart.setText("Add to Cart");
        } else {
            tvStockStatus.setText("✗ Out of Stock");
            tvStockStatus.setTextColor(getColor(R.color.error_color));
            btnAddToCart.setEnabled(false);
            btnAddToCart.setText("Product is out of stock");
        }

        // Sync and update favorite state
        favoritesManager.syncProductFavoriteState(product);
        updateFavoriteButton(product.isFavorite());
    }

    private void loadProductGallery() {
        List<String> galleryImages = new ArrayList<>();
        
        // Add main product image first
        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            galleryImages.add(product.getImageUrl());
        }

        // Load gallery images from backend data
        String[] backendGalleryImages = product.getGalleryImagesArray();
        if (backendGalleryImages != null && backendGalleryImages.length > 0) {
            // Add gallery images from backend
            for (String galleryImage : backendGalleryImages) {
                if (galleryImage != null && !galleryImage.trim().isEmpty()) {
                    galleryImages.add(galleryImage.trim());
                }
            }
        } else {
            // Fallback: Try to load gallery images from local drawable resources
            // Format: collection_1_gallery_1.jpg, collection_1_gallery_2.jpg, etc.
            String baseImageName = product.getImageUrl();
            if (baseImageName != null) {
                // Try to load gallery images (up to 3)
                for (int i = 1; i <= 3; i++) {
                    String galleryImageName = baseImageName + "_gallery_" + i;
                    // Check if resource exists
                    int resId = getResources().getIdentifier(galleryImageName, "drawable", getPackageName());
                    if (resId != 0) {
                        galleryImages.add(galleryImageName);
                    }
                }
            }
        }

        galleryAdapter.setImages(galleryImages);
        updateGalleryIndicator(0);
    }

    private void updateGalleryIndicator(int position) {
        int total = galleryAdapter.getItemCount();
        tvGalleryIndicator.setText(String.format(Locale.US, "%d / %d", position + 1, total));
    }

    private void setupListeners() {
        fabFavorite.setOnClickListener(v -> {
            favoritesManager.toggleFavorite(product);
            updateFavoriteButton(product.isFavorite());
            Toast.makeText(this, product.isFavorite() ? "Added to favorites" : "Removed from favorites", Toast.LENGTH_SHORT).show();
        });

        chipGroupSize.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                int checkedId = checkedIds.get(0);
                if (checkedId == R.id.chipXS) selectedSize = "XS";
                else if (checkedId == R.id.chipS) selectedSize = "S";
                else if (checkedId == R.id.chipM) selectedSize = "M";
                else if (checkedId == R.id.chipL) selectedSize = "L";
                else if (checkedId == R.id.chipXL) selectedSize = "XL";
            }
        });

        btnAddToCart.setOnClickListener(v -> {
            if (product.getStock() <= 0) {
                Toast.makeText(this, "Product is out of stock", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // Add product to local cart first
            cartManager.addToCart(product, 1, selectedSize);
            
            // If user is logged in, sync with backend
            if (sessionManager.isLoggedIn()) {
                syncCartWithBackend(product, 1, selectedSize);
            }
            
            Toast.makeText(this, "Added " + product.getName() + " (Size: " + selectedSize + ") to cart", Toast.LENGTH_LONG).show();
        });
    }

    private void updateFavoriteButton(boolean isFavorite) {
        fabFavorite.setImageResource(isFavorite 
            ? R.drawable.ic_favorite_filled 
            : R.drawable.ic_favorite_border);
    }

    // DEPRECATED: No longer using sample products - all data comes from backend API
    /*
    private Product createSampleProduct(String productId) {
        // Create sample product based on ID
        Product p = new Product();
        p.setId(productId);
        
        switch (productId) {
            case "1":
                p.setName("Silk Midi Wrap Dress");
                p.setDescription("Elegant silk wrap dress perfect for any occasion. Features adjustable tie waist and flowing midi length. Made from premium quality silk for ultimate comfort and style.");
                p.setPrice(120.0);
                p.setImageUrl("collection_1");
                p.setCategory("Dresses");
                p.setRating(4.8);
                p.setReviewCount(120);
                p.setStock(15);
                break;
            case "2":
                p.setName("Essential Linen Shirt");
                p.setDescription("Classic white linen shirt for effortless style. Lightweight and breathable, perfect for warm weather. Timeless design that pairs with everything.");
                p.setPrice(85.0);
                p.setImageUrl("collection_2");
                p.setCategory("Tops");
                p.setRating(4.5);
                p.setReviewCount(89);
                p.setStock(25);
                break;
            case "3":
                p.setName("Cotton Sun Dress");
                p.setDescription("Comfortable cotton dress for everyday wear. Features a flattering silhouette and practical pockets. Perfect for casual outings.");
                p.setPrice(95.0);
                p.setImageUrl("collection_3");
                p.setCategory("Dresses");
                p.setRating(4.9);
                p.setReviewCount(156);
                p.setStock(20);
                break;
            case "4":
                p.setName("High-Waisted Linen Pants");
                p.setDescription("Stylish high-waisted pants in premium linen. Relaxed fit with a modern silhouette. Perfect for both casual and dressy occasions.");
                p.setPrice(78.0);
                p.setImageUrl("collection_4");
                p.setCategory("Bottoms");
                p.setRating(4.7);
                p.setReviewCount(98);
                p.setStock(18);
                break;
            default:
                p.setName("Silk Midi Wrap Dress");
                p.setDescription("Elegant silk wrap dress perfect for any occasion.");
                p.setPrice(120.0);
                p.setImageUrl("collection_1");
                p.setCategory("Dresses");
                p.setRating(4.8);
                p.setReviewCount(120);
                p.setStock(15);
        }
        
        return p;
    }
    */

    /**
     * Sync cart with backend server
     */
    private void syncCartWithBackend(Product product, int quantity, String size) {
        Log.d("ProductDetail", "=== SYNC CART DEBUG ===");
        Log.d("ProductDetail", "Product ID: " + product.getId());
        Log.d("ProductDetail", "Product Name: " + product.getName());
        Log.d("ProductDetail", "Quantity: " + quantity);
        Log.d("ProductDetail", "Size: " + size);
        Log.d("ProductDetail", "User logged in: " + sessionManager.isLoggedIn());
        Log.d("ProductDetail", "User ID: " + sessionManager.getUserId());
        Log.d("ProductDetail", "Has token: " + (sessionManager.getAccessToken() != null));
        
        // Use the simplified method with Product directly (JWT handles authentication)
        cartSyncHelper.addItemToBackend(product, quantity, size, new CartSyncHelper.OnSyncCompleteListener() {
            @Override
            public void onSyncComplete() {
                // Successfully synced with backend
                Log.d("ProductDetail", "✅ Cart synced successfully!");
                Toast.makeText(ProductDetailActivity.this, "Synced with server", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onSyncFailed(String error) {
                // Failed to sync with backend, but local cart is still updated
                Log.e("ProductDetail", "❌ Cart sync failed: " + error);
                Toast.makeText(ProductDetailActivity.this, "Sync failed: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }
}
