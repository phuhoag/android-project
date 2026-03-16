package com.example.ecommecer_project.util;

import android.content.Context;
import android.util.Log;

import com.example.ecommecer_project.model.CartItemDTO;
import com.example.ecommecer_project.model.CartResponse;
import com.example.ecommecer_project.model.CartWebSocketEvent;
import com.google.gson.Gson;


/**
 * Listener for WebSocket cart events
 * Handles real-time cart synchronization from backend
 */
public class CartWebSocketListener implements WebSocketManager.WebSocketListener {
    private static final String TAG = "CartWebSocketListener";
    
    private final CartManager cartManager;
    private final WebSocketManager webSocketManager;
    private OnCartUpdateListener cartUpdateListener;
    
    public CartWebSocketListener(Context context) {
        this.cartManager = CartManager.getInstance(context);
        this.webSocketManager = WebSocketManager.getInstance(context);
    }
    
    @Override
    public void onConnected() {
        Log.d(TAG, "✅ WebSocket connected - Ready to receive cart updates");
    }
    
    @Override
    public void onDisconnected() {
        Log.d(TAG, "⚠️ WebSocket disconnected - Local cart will still function");
    }
    
    @Override
    public void onMessageReceived(String message) {
        try {
            Log.d(TAG, "Processing WebSocket message: " + message);
            
            // Parse JSON message to CartWebSocketEvent
            Gson gson = new Gson();
            CartWebSocketEvent event = gson.fromJson(message, CartWebSocketEvent.class);
            
            Log.d(TAG, "Event type: " + event.getType() + ", Action: " + event.getAction());
            
            // Handle different event types
            if (event.getType() != null) {
                switch (event.getType()) {
                    case "SYNC":
                        handleCartSync(event);
                        break;
                    case "ADD":
                        handleItemAdded(event);
                        break;
                    case "UPDATE":
                        handleItemUpdated(event);
                        break;
                    case "REMOVE":
                        handleItemRemoved(event);
                        break;
                    case "CLEAR":
                        handleCartCleared(event);
                        break;
                    case "ERROR":
                        handleError(event);
                        break;
                    default:
                        Log.w(TAG, "Unknown event type: " + event.getType());
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Error processing WebSocket message: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @Override
    public void onError(String error) {
        Log.e(TAG, "❌ WebSocket error: " + error);
    }
    
    /**
     * Handle full cart synchronization from backend
     */
    private void handleCartSync(CartWebSocketEvent event) {
        Log.d(TAG, "🔄 Syncing full cart from backend");
        
        CartResponse cartResponse = event.getCart();
        if (cartResponse != null && cartResponse.getItems() != null) {
            // Clear local cart and sync from backend
            cartManager.clearCart();
            
            for (CartItemDTO dto : cartResponse.getItems()) {
                cartManager.addToCart(
                        dto.toProduct(),
                        dto.getQuantity(),
                        dto.getSize()
                );
            }
            
            Log.d(TAG, "✅ Cart synced: " + cartResponse.getItems().size() + " items");
            
            if (cartUpdateListener != null) {
                cartUpdateListener.onCartSynced(cartResponse);
            }
        }
    }
    
    /**
     * Handle item added event
     */
    private void handleItemAdded(CartWebSocketEvent event) {
        CartItemDTO item = event.getItem();
        if (item != null) {
            Log.d(TAG, "✅ Item added from WebSocket: " + item.getProductName());
            
            // Update local cart
            cartManager.addToCart(item.toProduct(), item.getQuantity(), item.getSize());
            
            if (cartUpdateListener != null) {
                cartUpdateListener.onItemAdded(item);
            }
        }
    }
    
    /**
     * Handle item updated event
     */
    private void handleItemUpdated(CartWebSocketEvent event) {
        CartItemDTO item = event.getItem();
        if (item != null) {
            Log.d(TAG, "✅ Item updated from WebSocket: " + item.getProductName() + 
                    " (qty: " + item.getQuantity() + ")");
            
            // Update local cart item
            cartManager.updateCartItemQuantity(item.getProductId(), item.getQuantity());
            
            if (cartUpdateListener != null) {
                cartUpdateListener.onItemUpdated(item);
            }
        }
    }
    
    /**
     * Handle item removed event
     */
    private void handleItemRemoved(CartWebSocketEvent event) {
        Integer itemId = event.getItem() != null ? event.getItem().getId() : null;
        if (itemId != null) {
            Log.d(TAG, "✅ Item removed from WebSocket: ID " + itemId);
            
            // Remove from local cart
            cartManager.removeFromCart(itemId);
            
            if (cartUpdateListener != null) {
                cartUpdateListener.onItemRemoved(itemId);
            }
        }
    }
    
    /**
     * Handle cart cleared event
     */
    private void handleCartCleared(CartWebSocketEvent event) {
        Log.d(TAG, "✅ Cart cleared from WebSocket");
        
        cartManager.clearCart();
        
        if (cartUpdateListener != null) {
            cartUpdateListener.onCartCleared();
        }
    }
    
    /**
     * Handle error event from backend
     */
    private void handleError(CartWebSocketEvent event) {
        Log.e(TAG, "❌ Cart operation error from backend: " + event.getMessage());
        
        if (cartUpdateListener != null) {
            cartUpdateListener.onError(event.getMessage());
        }
    }
    
    /**
     * Set cart update listener
     */
    public void setCartUpdateListener(OnCartUpdateListener listener) {
        this.cartUpdateListener = listener;
    }
    
    /**
     * Interface for cart update callbacks
     */
    public interface OnCartUpdateListener {
        void onCartSynced(CartResponse cart);
        void onItemAdded(CartItemDTO item);
        void onItemUpdated(CartItemDTO item);
        void onItemRemoved(Integer itemId);
        void onCartCleared();
        void onError(String error);
    }
}
