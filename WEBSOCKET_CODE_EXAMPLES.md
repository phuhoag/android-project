# WebSocket Integration - Code Examples

## 📝 Implementation Examples for Your Activities

### Example 1: LoginActivity - Initialize WebSocket

```java
package com.example.ecommecer_project.view;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ecommecer_project.R;
import com.example.ecommecer_project.model.LoginRequest;
import com.example.ecommecer_project.util.CartSyncHelper;
import com.example.ecommecer_project.util.SessionManager;

public class LoginActivity extends AppCompatActivity {
    private static final String TAG = "LoginActivity";

    private EditText emailInput, passwordInput;
    private Button loginButton;
    private SessionManager sessionManager;
    private CartSyncHelper cartSyncHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        sessionManager = SessionManager.getInstance(this);
        cartSyncHelper = new CartSyncHelper(this);  // Initialize CartSyncHelper

        emailInput = findViewById(R.id.et_email);
        passwordInput = findViewById(R.id.et_password);
        loginButton = findViewById(R.id.btn_login);

        loginButton.setOnClickListener(v -> performLogin());
    }

    private void performLogin() {
        String email = emailInput.getText().toString();
        String password = passwordInput.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        LoginRequest request = new LoginRequest(email, password);

        // Call login API (via Retrofit/Repository)
        apiService.loginJwt(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authResponse = response.body();

                    // Save tokens to SessionManager
                    sessionManager.setAccessToken(authResponse.getAccessToken());
                    sessionManager.setRefreshToken(authResponse.getRefreshToken());
                    sessionManager.setUserId(authResponse.getUserId());
                    sessionManager.setLoggedIn(true);

                    Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();

                    // 🎯 INITIALIZE WEBSOCKET CONNECTION AFTER LOGIN
                    Log.d(TAG, "Initializing WebSocket connection...");
                    cartSyncHelper.initializeWebSocket();

                    // Wait a moment for WebSocket to connect, then navigate
                    new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    }, 1000);  // Wait 1 second for WebSocket handshake

                } else {
                    Toast.makeText(LoginActivity.this, "Login failed", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Login failed: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Login error: " + t.getMessage());
            }
        });
    }
}
```

---

### Example 2: ProductDetailActivity - Add to Cart with WebSocket

```java
package com.example.ecommecer_project.view;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ecommecer_project.R;
import com.example.ecommecer_project.model.Product;
import com.example.ecommecer_project.util.CartManager;
import com.example.ecommecer_project.util.CartSyncHelper;

public class ProductDetailActivity extends AppCompatActivity {
    private static final String TAG = "ProductDetailActivity";

    private Product product;
    private CartManager cartManager;
    private CartSyncHelper cartSyncHelper;
    private Spinner sizeSpinner, quantitySpinner;
    private Button addToCartButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        // Initialize managers
        cartManager = CartManager.getInstance(this);
        cartSyncHelper = new CartSyncHelper(this);

        sizeSpinner = findViewById(R.id.spinner_size);
        quantitySpinner = findViewById(R.id.spinner_quantity);
        addToCartButton = findViewById(R.id.btn_add_to_cart);

        // Get product from intent
        product = (Product) getIntent().getSerializableExtra("product");

        addToCartButton.setOnClickListener(v -> addProductToCart());
    }

    private void addProductToCart() {
        // Get selected values
        String size = sizeSpinner.getSelectedItem().toString();
        int quantity = Integer.parseInt(quantitySpinner.getSelectedItem().toString());

        Log.d(TAG, "Adding to cart: " + product.getName() + " (Qty: " + quantity + ", Size: " + size + ")");

        // 🎯 ADD TO LOCAL CART FIRST (for instant UI feedback)
        cartManager.addToCart(product, quantity, size);

        // 🎯 SYNC WITH BACKEND (REST API)
        // This will also trigger WebSocket notification if connected
        cartSyncHelper.addItemToBackend(product, quantity, size, new CartSyncHelper.OnSyncCompleteListener() {
            @Override
            public void onSyncComplete() {
                Toast.makeText(ProductDetailActivity.this, "✅ Added to cart & synced!", Toast.LENGTH_SHORT).show();
                Log.d(TAG, "Item successfully synced with backend");

                // Check if WebSocket is connected
                if (cartSyncHelper.isWebSocketConnected()) {
                    Log.d(TAG, "WebSocket is connected - other devices will receive update");
                } else {
                    Log.d(TAG, "WebSocket not connected - will sync when reconnected");
                }
            }

            @Override
            public void onSyncFailed(String error) {
                Toast.makeText(ProductDetailActivity.this, "⚠️ Sync failed: " + error, Toast.LENGTH_LONG).show();
                Log.e(TAG, "Sync failed: " + error);
                // Local cart still has the item (offline mode works)
            }
        });
    }
}
```

---

### Example 3: SettingsActivity - Logout with WebSocket Cleanup

```java
package com.example.ecommecer_project.view;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ecommecer_project.R;
import com.example.ecommecer_project.util.CartSyncHelper;
import com.example.ecommecer_project.util.SessionManager;

public class SettingsActivity extends AppCompatActivity {
    private static final String TAG = "SettingsActivity";

    private SessionManager sessionManager;
    private CartSyncHelper cartSyncHelper;
    private Button logoutButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        sessionManager = SessionManager.getInstance(this);
        cartSyncHelper = new CartSyncHelper(this);

        logoutButton = findViewById(R.id.btn_logout);
        logoutButton.setOnClickListener(v -> handleLogout());
    }

    private void handleLogout() {
        Log.d(TAG, "User initiating logout...");

        // 🎯 CLOSE WEBSOCKET CONNECTION (prevent zombie connections)
        Log.d(TAG, "Closing WebSocket connection...");
        cartSyncHelper.closeWebSocket();

        // 🎯 CLEAR SESSION DATA
        sessionManager.logout();

        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

        // 🎯 REDIRECT TO LOGIN
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
```

---

### Example 4: CartActivity - Display Real-time Updates

```java
package com.example.ecommecer_project.view;

import android.os.Bundle;
import android.util.Log;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ecommecer_project.R;
import com.example.ecommecer_project.adapter.CartAdapter;
import com.example.ecommecer_project.model.CartItem;
import com.example.ecommecer_project.util.CartManager;
import com.example.ecommecer_project.util.CartSyncHelper;
import com.example.ecommecer_project.util.WebSocketManager;

import java.util.List;

public class CartActivity extends AppCompatActivity implements CartManager.CartUpdateListener {
    private static final String TAG = "CartActivity";

    private CartManager cartManager;
    private CartSyncHelper cartSyncHelper;
    private WebSocketManager webSocketManager;
    private CartAdapter cartAdapter;
    private ListView cartListView;
    private TextView totalPriceView, connectionStatusView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        cartManager = CartManager.getInstance(this);
        cartSyncHelper = new CartSyncHelper(this);
        webSocketManager = WebSocketManager.getInstance(this);

        cartListView = findViewById(R.id.lv_cart);
        totalPriceView = findViewById(R.id.tv_total_price);
        connectionStatusView = findViewById(R.id.tv_connection_status);

        setupCartAdapter();
        registerListeners();
        updateUI();
    }

    private void setupCartAdapter() {
        List<CartItem> items = cartManager.getCartItems();
        cartAdapter = new CartAdapter(this, items);
        cartListView.setAdapter(cartAdapter);
    }

    private void registerListeners() {
        // Register for local cart updates
        cartManager.registerListener(this);
    }

    private void updateUI() {
        // Update total price
        double total = cartManager.getTotalPrice();
        totalPriceView.setText(String.format("Total: $%.2f", total));

        // Update WebSocket connection status
        if (webSocketManager.isConnected()) {
            connectionStatusView.setText("🟢 Real-time sync: Connected");
            connectionStatusView.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        } else {
            connectionStatusView.setText("🔴 Offline mode (will sync when connected)");
            connectionStatusView.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        }

        // Refresh adapter
        cartAdapter.notifyDataSetChanged();
    }

    @Override
    public void onCartUpdated(int itemCount, double totalPrice) {
        // 🎯 CALLED WHEN LOCAL CART UPDATES
        // This includes both local changes AND WebSocket real-time updates
        Log.d(TAG, "Cart updated: " + itemCount + " items, Total: $" + totalPrice);
        updateUI();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cartManager.registerListener(this);
        updateUI();  // Refresh UI when activity resumed
    }

    @Override
    protected void onPause() {
        super.onPause();
        cartManager.unregisterListener(this);
    }
}
```

---

### Example 5: MainActivity - Load Cart on Launch

```java
package com.example.ecommecer_project.view;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.ecommecer_project.R;
import com.example.ecommecer_project.util.CartSyncHelper;
import com.example.ecommecer_project.util.SessionManager;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";

    private CartSyncHelper cartSyncHelper;
    private SessionManager sessionManager;
    private SwipeRefreshLayout swipeRefreshLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        cartSyncHelper = new CartSyncHelper(this);
        sessionManager = SessionManager.getInstance(this);

        swipeRefreshLayout = findViewById(R.id.swipe_refresh);
        swipeRefreshLayout.setOnRefreshListener(this::syncCartFromBackend);

        // Load cart from backend when app launches
        syncCartFromBackend();
    }

    private void syncCartFromBackend() {
        Log.d(TAG, "Loading cart from backend...");

        cartSyncHelper.loadCartFromBackend(new CartSyncHelper.OnSyncCompleteListener() {
            @Override
            public void onSyncComplete() {
                Log.d(TAG, "✅ Cart loaded from backend");
                Toast.makeText(MainActivity.this, "Cart synced", Toast.LENGTH_SHORT).show();

                if (swipeRefreshLayout != null) {
                    swipeRefreshLayout.setRefreshing(false);
                }

                // Check WebSocket status
                if (cartSyncHelper.isWebSocketConnected()) {
                    Log.d(TAG, "WebSocket is connected - real-time sync active");
                } else {
                    Log.d(TAG, "WebSocket connecting...");
                }
            }

            @Override
            public void onSyncFailed(String error) {
                Log.e(TAG, "❌ Failed to load cart: " + error);
                Toast.makeText(MainActivity.this, "Failed to load cart: " + error, Toast.LENGTH_LONG).show();

                if (swipeRefreshLayout != null) {
                    swipeRefreshLayout.setRefreshing(false);
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh cart when activity resumed
        syncCartFromBackend();
    }
}
```

---

## 🔑 Key Points

### 1. **WebSocket Initialization**

```java
// Called right after successful login
cartSyncHelper.initializeWebSocket();
// OR
WebSocketManager.getInstance(context).connect();
```

### 2. **Check Connection Status**

```java
if (cartSyncHelper.isWebSocketConnected()) {
    // Real-time sync is active
}
```

### 3. **Add to Cart Flow**

```java
cartManager.addToCart(product, qty, size);          // Local
cartSyncHelper.addItemToBackend(product, qty, size); // Backend + WebSocket
```

### 4. **Logout Cleanup**

```java
cartSyncHelper.closeWebSocket();  // Always call before logout
sessionManager.logout();
```

### 5. **Logging**

```java
// Watch these in Logcat for debugging:
// D/WebSocketManager: Messages
// D/CartWebSocketListener: Events
// D/CartSyncHelper: Sync logs
```

---

## ✅ Testing Checklist

- [ ] Login → WebSocket connects (check logs)
- [ ] Add item → Local cart updates instantly
- [ ] Add item → Backend sync completes (REST API)
- [ ] Add item → WebSocket notification sent
- [ ] Pull to refresh → Cart loads from backend
- [ ] Logout → WebSocket closes cleanly
- [ ] Reconnect → WebSocket auto-reconnects
- [ ] Multi-device → Both devices sync realtime

---

**Implementation complete! Start integrating these examples into your activities.** 🚀
