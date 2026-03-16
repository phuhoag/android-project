package com.example.ecommecer_project.view.cart;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommecer_project.R;
import com.example.ecommecer_project.adapter.CartAdapter;
import com.example.ecommecer_project.model.CartItem;
import com.example.ecommecer_project.util.CartManager;
import com.example.ecommecer_project.util.CartSyncHelper;
import com.example.ecommecer_project.util.SessionManager;
import com.example.ecommecer_project.view.home.HomeActivity;
import com.example.ecommecer_project.view.product.ProductDetailActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.List;
import java.util.Locale;

/**
 * Cart Activity - Shows shopping cart with items and checkout
 */
public class CartActivity extends AppCompatActivity implements CartManager.CartUpdateListener {

    private MaterialToolbar toolbar;
    private RecyclerView rvCartItems;
    private LinearLayout llEmptyState;
    private MaterialButton btnShopNow;
    private MaterialCardView cvBottomSummary;
    private TextView tvSubtotal;
    private TextView tvShipping;
    private TextView tvTotal;
    private MaterialButton btnCheckout;

    private CartAdapter cartAdapter;
    private CartManager cartManager;
    private CartSyncHelper cartSyncHelper;
    private SessionManager sessionManager;

    private static final double SHIPPING_COST = 10.0; // Fixed shipping cost

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        cartManager = CartManager.getInstance(this);
        cartSyncHelper = new CartSyncHelper(this);
        sessionManager = SessionManager.getInstance(this);
        
        initViews();
        setupToolbar();
        setupRecyclerView();
        setupEmptyState();
        setupCheckout();
        loadCartItems();
    }

    private void loadCartFromBackendIfLoggedIn() {
        if (!sessionManager.isLoggedIn()) {
            return;
        }

        cartSyncHelper.loadCartFromBackend(new CartSyncHelper.OnSyncCompleteListener() {
            @Override
            public void onSyncComplete() {
                runOnUiThread(CartActivity.this::loadCartItems);
            }

            @Override
            public void onSyncFailed(String error) {
                runOnUiThread(CartActivity.this::loadCartItems);
            }
        });
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        rvCartItems = findViewById(R.id.rvCartItems);
        llEmptyState = findViewById(R.id.llEmptyState);
        btnShopNow = findViewById(R.id.btnShopNow);
        cvBottomSummary = findViewById(R.id.cvBottomSummary);
        tvSubtotal = findViewById(R.id.tvSubtotal);
        tvShipping = findViewById(R.id.tvShipping);
        tvTotal = findViewById(R.id.tvTotal);
        btnCheckout = findViewById(R.id.btnCheckout);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupRecyclerView() {
        cartAdapter = new CartAdapter(new CartAdapter.OnCartItemActionListener() {
            @Override
            public void onQuantityChanged(CartItem item, int newQuantity) {
                // Update quantity in cart manager
                cartManager.updateQuantity(item.getProduct().getId(), newQuantity);
                updateSummary();
            }

            @Override
            public void onDeleteItem(CartItem item) {
                // Show confirmation and delete
                cartManager.removeFromCart(item.getProduct().getId());
                loadCartItems();
                Toast.makeText(CartActivity.this, "Item removed from cart", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onItemClick(CartItem item) {
                // Navigate to product detail
                Intent intent = new Intent(CartActivity.this, ProductDetailActivity.class);
                intent.putExtra(ProductDetailActivity.EXTRA_PRODUCT, item.getProduct());
                startActivity(intent);
            }
        });

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        rvCartItems.setLayoutManager(layoutManager);
        rvCartItems.setAdapter(cartAdapter);
    }

    private void setupEmptyState() {
        btnShopNow.setOnClickListener(v -> {
            // Navigate to home
            Intent intent = new Intent(this, HomeActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void setupCheckout() {
        btnCheckout.setOnClickListener(v -> {
            // Navigate to checkout
            Intent intent = new Intent(this, CheckoutActivity.class);
            startActivity(intent);
        });
    }

    private void loadCartItems() {
        List<CartItem> cartItems = cartManager.getCartItems();
        
        if (cartItems.isEmpty()) {
            showEmptyState();
        } else {
            showCartItems(cartItems);
        }
    }

    private void showEmptyState() {
        rvCartItems.setVisibility(View.GONE);
        cvBottomSummary.setVisibility(View.GONE);
        llEmptyState.setVisibility(View.VISIBLE);
    }

    private void showCartItems(List<CartItem> cartItems) {
        rvCartItems.setVisibility(View.VISIBLE);
        cvBottomSummary.setVisibility(View.VISIBLE);
        llEmptyState.setVisibility(View.GONE);
        
        cartAdapter.setCartItems(cartItems);
        updateSummary();
    }

    private void updateSummary() {
        double subtotal = cartManager.getTotalPrice();
        double shipping = subtotal > 0 ? SHIPPING_COST : 0;
        double total = subtotal + shipping;

        tvSubtotal.setText(String.format(Locale.US, "$%.0f", subtotal));
        tvShipping.setText(String.format(Locale.US, "$%.0f", shipping));
        tvTotal.setText(String.format(Locale.US, "$%.0f", total));
    }

    @Override
    protected void onResume() {
        super.onResume();
        cartManager.registerListener(this);
        loadCartFromBackendIfLoggedIn();
        loadCartItems();
    }

    @Override
    protected void onPause() {
        super.onPause();
        cartManager.unregisterListener(this);
    }

    @Override
    public void onCartUpdated(int itemCount, double totalPrice) {
        // Reload cart when updated from elsewhere
        runOnUiThread(() -> {
            loadCartItems();
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}
