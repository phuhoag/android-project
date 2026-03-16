 package com.example.ecommecer_project.util;

import android.content.Context;
import android.util.Log;

import com.example.ecommecer_project.data.repository.CartRepository;
import com.example.ecommecer_project.data.repository.CartRepositoryImpl;
import com.example.ecommecer_project.model.AddToCartRequest;
import com.example.ecommecer_project.model.CartItem;
import com.example.ecommecer_project.model.CartItemDTO;
import com.example.ecommecer_project.model.CartResponse;
import com.example.ecommecer_project.model.Product;
import com.example.ecommecer_project.model.UpdateCartItemRequest;

import com.example.ecommecer_project.util.WebSocketManager;
import retrofit2.Callback;
import retrofit2.Call;
import retrofit2.Response;

/**
 * Helper class to sync local cart with backend API
 * Updated to match Spring Boot CartRestController API
 * Integrated with WebSocket for real-time synchronization
 */
public class CartSyncHelper {
    private static final String TAG = "CartSyncHelper";
    private final CartRepository cartRepository;
    private final CartManager cartManager;
    private final SessionManager sessionManager;
    private final WebSocketManager webSocketManager;
    private CartWebSocketListener cartWebSocketListener;

    public CartSyncHelper(Context context) {
        this.cartRepository = new CartRepositoryImpl(context);
        this.cartManager = CartManager.getInstance(context);
        this.sessionManager = SessionManager.getInstance(context);
        this.webSocketManager = WebSocketManager.getInstance(context);
        setupWebSocketListener();
    }

    /**
     * Setup WebSocket listener for real-time cart updates
     */
    private void setupWebSocketListener() {
        cartWebSocketListener = new CartWebSocketListener(cartManager.getContext() != null ? 
                cartManager.getContext() : null);
        webSocketManager.setWebSocketListener(cartWebSocketListener);
        
        // Set callback for cart updates
        if (cartWebSocketListener != null) {
            cartWebSocketListener.setCartUpdateListener(new CartWebSocketListener.OnCartUpdateListener() {
                @Override
                public void onCartSynced(CartResponse cart) {
                    Log.d(TAG, "🔄 Cart synced via WebSocket");
                }

                @Override
                public void onItemAdded(CartItemDTO item) {
                    Log.d(TAG, "✅ Item added via WebSocket: " + item.getProductName());
                }

                @Override
                public void onItemUpdated(CartItemDTO item) {
                    Log.d(TAG, "✅ Item updated via WebSocket: " + item.getProductName());
                }

                @Override
                public void onItemRemoved(Integer itemId) {
                    Log.d(TAG, "✅ Item removed via WebSocket: ID " + itemId);
                }

                @Override
                public void onCartCleared() {
                    Log.d(TAG, "✅ Cart cleared via WebSocket");
                }

                @Override
                public void onError(String error) {
                    Log.e(TAG, "❌ WebSocket cart error: " + error);
                }
            });
        }
    }

    /**
     * Initialize WebSocket connection after login
     */
    public void initializeWebSocket() {
        if (sessionManager.isLoggedIn()) {
            Log.d(TAG, "Initializing WebSocket connection...");
            webSocketManager.connect();
        } else {
            Log.e(TAG, "Cannot initialize WebSocket - user not logged in");
        }
    }

    /**
     * Close WebSocket connection on logout
     */
    public void closeWebSocket() {
        Log.d(TAG, "Closing WebSocket connection...");
        webSocketManager.disconnect();
    }

    /**
     * Check if WebSocket is connected
     */
    public boolean isWebSocketConnected() {
        return webSocketManager.isConnected();
    }

    /**
     * Sync local cart to backend (requires login with JWT)
     */
    public void syncCartToBackend(OnSyncCompleteListener listener) {
        if (!sessionManager.isLoggedIn()) {
            Log.d(TAG, "User not logged in, skipping sync");
            if (listener != null) listener.onSyncFailed("User not logged in");
            return;
        }

        for (CartItem item : cartManager.getCartItems()) {
            addItemToBackend(item, new OnSyncCompleteListener() {
                @Override
                public void onSyncComplete() {
                    Log.d(TAG, "Item synced: " + item.getProduct().getName());
                }

                @Override
                public void onSyncFailed(String error) {
                    Log.e(TAG, "Failed to sync item: " + error);
                }
            });
        }

        if (listener != null) listener.onSyncComplete();
    }

    /**
     * Load cart from backend and update local cart (requires JWT)
     */
    public void loadCartFromBackend(OnSyncCompleteListener listener) {
        if (!sessionManager.isLoggedIn()) {
            Log.d(TAG, "User not logged in, skipping load");
            if (listener != null) listener.onSyncFailed("User not logged in");
            return;
        }

        cartRepository.getUserCart().enqueue(new Callback<CartResponse>() {
            @Override
            public void onResponse(Call<CartResponse> call, Response<CartResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    CartResponse cartResponse = response.body();
                    // Clear local cart and add items from backend
                    cartManager.clearCart();
                    for (CartItemDTO dto : cartResponse.getItems()) {
                        CartItem item = dto.toCartItem();
                        cartManager.addToCart(item.getProduct(), item.getQuantity(), item.getSize());
                    }
                    Log.d(TAG, "Cart loaded from backend: " + cartResponse.getItems().size() + " items");
                    if (listener != null) listener.onSyncComplete();
                } else {
                    Log.e(TAG, "Failed to load cart: " + response.code());
                    if (listener != null) listener.onSyncFailed("Server error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<CartResponse> call, Throwable t) {
                Log.e(TAG, "Error loading cart: " + t.getMessage());
                if (listener != null) listener.onSyncFailed(t.getMessage());
            }
        });
    }

    /**
     * Add item to backend cart (uses JWT from SessionManager)
     * @param item CartItem to add
     * @param listener Callback listener
     */
    public void addItemToBackend(CartItem item, OnSyncCompleteListener listener) {
        try {
            // Convert Product ID from String to Integer
            Integer productId = Integer.parseInt(item.getProduct().getId());
            
            // Create AddToCartRequest matching Spring Boot API
            AddToCartRequest request = new AddToCartRequest(
                productId,
                item.getQuantity(),
                item.getSize(),
                null  // color - not used yet
            );
            
            cartRepository.addToCart(request).enqueue(new Callback<CartResponse>() {
                @Override
                public void onResponse(Call<CartResponse> call, Response<CartResponse> response) {
                    if (response.isSuccessful()) {
                        Log.d(TAG, "Item added to backend cart");
                        if (listener != null) listener.onSyncComplete();
                    } else {
                        Log.e(TAG, "Failed to add item: " + response.code());
                        if (listener != null) listener.onSyncFailed("Server error: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<CartResponse> call, Throwable t) {
                    Log.e(TAG, "Error adding item: " + t.getMessage());
                    if (listener != null) listener.onSyncFailed(t.getMessage());
                }
            });
        } catch (NumberFormatException e) {
            Log.e(TAG, "Invalid product ID: " + item.getProduct().getId());
            if (listener != null) listener.onSyncFailed("Invalid product ID");
        }
    }

    /**
     * Add item to backend using Product and quantity
     * Also notifies via WebSocket if connected
     */
    public void addItemToBackend(Product product, int quantity, String size, OnSyncCompleteListener listener) {
        try {
            Log.d(TAG, "=== ADD TO CART API CALL ===");
            Log.d(TAG, "Product ID (String): " + product.getId());
            
            Integer productId = Integer.parseInt(product.getId());
            Log.d(TAG, "Product ID (Integer): " + productId);
            
            AddToCartRequest request = new AddToCartRequest(productId, quantity, size, null);
            Log.d(TAG, "API Request: productId=" + request.getProductId() + 
                      ", quantity=" + request.getQuantity() + 
                      ", size=" + request.getSize());
            
            Log.d(TAG, "Calling API: POST /api/cart/items");
            
            cartRepository.addToCart(request).enqueue(new Callback<CartResponse>() {
                @Override
                public void onResponse(Call<CartResponse> call, Response<CartResponse> response) {
                    if (response.isSuccessful()) {
                        Log.d(TAG, "✅ SUCCESS: Item added to backend cart: " + product.getName());
                        Log.d(TAG, "Response code: " + response.code());
                        if (response.body() != null) {
                            Log.d(TAG, "Cart items count: " + response.body().getItems().size());
                        }
                        
                        // Notify via WebSocket if connected
                        if (webSocketManager.isConnected()) {
                            Log.d(TAG, "📤 Sending WebSocket notification: ITEM_ADDED");
                            webSocketManager.syncCartItem(String.valueOf(productId), quantity, "ITEM_ADDED");
                        }
                        
                        if (listener != null) listener.onSyncComplete();
                    } else {
                        Log.e(TAG, "❌ FAILED: Response code: " + response.code());
                        try {
                            Log.e(TAG, "Error body: " + response.errorBody().string());
                        } catch (Exception e) {
                            Log.e(TAG, "Cannot read error body: " + e.getMessage());
                        }
                        if (listener != null) listener.onSyncFailed("Server error: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<CartResponse> call, Throwable t) {
                    Log.e(TAG, "❌ NETWORK ERROR: " + t.getMessage());
                    t.printStackTrace();
                    if (listener != null) listener.onSyncFailed(t.getMessage());
                }
            });
        } catch (NumberFormatException e) {
            Log.e(TAG, "❌ INVALID PRODUCT ID: " + product.getId());
            e.printStackTrace();
            if (listener != null) listener.onSyncFailed("Invalid product ID");
        } catch (Exception e) {
            Log.e(TAG, "❌ UNEXPECTED ERROR: " + e.getMessage());
            e.printStackTrace();
            if (listener != null) listener.onSyncFailed("Unexpected error: " + e.getMessage());
        }
    }

    /**
     * Remove item from backend cart
     */
    public void removeItemFromBackend(int itemId, OnSyncCompleteListener listener) {
        cartRepository.removeFromCart(itemId).enqueue(new Callback<CartResponse>() {
            @Override
            public void onResponse(Call<CartResponse> call, Response<CartResponse> response) {
                if (response.isSuccessful()) {
                    Log.d(TAG, "Item removed from backend cart");
                    if (listener != null) listener.onSyncComplete();
                } else {
                    Log.e(TAG, "Failed to remove item: " + response.code());
                    if (listener != null) listener.onSyncFailed("Server error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<CartResponse> call, Throwable t) {
                Log.e(TAG, "Error removing item: " + t.getMessage());
                if (listener != null) listener.onSyncFailed(t.getMessage());
            }
        });
    }

    /**
     * Update item quantity in backend cart
     */
    public void updateItemQuantity(int itemId, int quantity, OnSyncCompleteListener listener) {
        UpdateCartItemRequest request = new UpdateCartItemRequest(quantity);
        
        cartRepository.updateCartItem(itemId, request).enqueue(new Callback<CartResponse>() {
            @Override
            public void onResponse(Call<CartResponse> call, Response<CartResponse> response) {
                if (response.isSuccessful()) {
                    Log.d(TAG, "Item quantity updated in backend cart");
                    if (listener != null) listener.onSyncComplete();
                } else {
                    Log.e(TAG, "Failed to update item: " + response.code());
                    if (listener != null) listener.onSyncFailed("Server error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<CartResponse> call, Throwable t) {
                Log.e(TAG, "Error updating item: " + t.getMessage());
                if (listener != null) listener.onSyncFailed(t.getMessage());
            }
        });
    }

    /**
     * Clear cart on backend
     */
    public void clearCartOnBackend(OnSyncCompleteListener listener) {
        cartRepository.clearCart().enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Log.d(TAG, "Cart cleared on backend");
                    if (listener != null) listener.onSyncComplete();
                } else {
                    Log.e(TAG, "Failed to clear cart: " + response.code());
                    if (listener != null) listener.onSyncFailed("Server error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Log.e(TAG, "Error clearing cart: " + t.getMessage());
                if (listener != null) listener.onSyncFailed(t.getMessage());
            }
        });
    }

    public interface OnSyncCompleteListener {
        void onSyncComplete();
        void onSyncFailed(String error);
    }
}
