package com.example.ecommecer_project.util;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.ecommecer_project.model.Cart;
import com.example.ecommecer_project.model.CartItem;
import com.example.ecommecer_project.model.Product;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;


/**
 * CartManager - Singleton class to manage shopping cart operations
 */
public class CartManager {
    private static final String PREF_NAME = "CartPreferences";
    private static final String KEY_CART_ITEMS = "cart_items";
    
    private static CartManager instance;
    private Context context;
    private Cart cart;
    private Gson gson;
    private SharedPreferences sharedPreferences;
    private List<CartUpdateListener> listeners;

    private CartManager(Context context) {
        this.context = context.getApplicationContext();
        this.gson = new Gson();
        this.sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.listeners = new ArrayList<>();
        loadCart();
    }

    public static synchronized CartManager getInstance(Context context) {
        if (instance == null) {
            instance = new CartManager(context);
        }
        return instance;
    }

    /**
     * Load cart from SharedPreferences
     */
    private void loadCart() {
        String cartJson = sharedPreferences.getString(KEY_CART_ITEMS, null);
        if (cartJson != null) {
            Type type = new TypeToken<List<CartItem>>() {}.getType();
            List<CartItem> items = gson.fromJson(cartJson, type);
            cart = new Cart();
            cart.setItems(items != null ? items : new ArrayList<>());
        } else {
            cart = new Cart();
        }
    }

    /**
     * Save cart to SharedPreferences
     */
    private void saveCart() {
        String cartJson = gson.toJson(cart.getItems());
        sharedPreferences.edit().putString(KEY_CART_ITEMS, cartJson).apply();
        notifyListeners();
    }

    /**
     * Add item to cart
     */
    public void addToCart(Product product, int quantity) {
        if (product != null && quantity > 0) {
            CartItem item = new CartItem(product, quantity);
            cart.addItem(item);
            saveCart();
        }
    }

    /**
     * Add item to cart with size
     */
    public void addToCart(Product product, int quantity, String size) {
        if (product != null && quantity > 0) {
            CartItem item = new CartItem(product, quantity, size);
            cart.addItem(item);
            saveCart();
        }
    }

    /**
     * Remove item from cart
     */
    public void removeFromCart(String productId) {
        cart.removeItem(productId);
        saveCart();
    }

    /**
     * Update item quantity
     */
    public void updateQuantity(String productId, int quantity) {
        if (quantity <= 0) {
            removeFromCart(productId);
            return;
        }
        
        for (CartItem item : cart.getItems()) {
            if (item.getProduct().getId().equals(productId)) {
                item.setQuantity(quantity);
                saveCart();
                return;
            }
        }
    }

    /**
     * Clear all items from cart
     */
    public void clearCart() {
        cart.clear();
        saveCart();
    }

    /**
     * Get cart items
     */
    public List<CartItem> getCartItems() {
        return new ArrayList<>(cart.getItems());
    }

    /**
     * Get cart item count
     */
    public int getCartItemCount() {
        return cart.getItemCount();
    }

    /**
     * Get total items quantity
     */
    public int getTotalQuantity() {
        int total = 0;
        for (CartItem item : cart.getItems()) {
            total += item.getQuantity();
        }
        return total;
    }

    /**
     * Get total price
     */
    public double getTotalPrice() {
        return cart.getTotalPrice();
    }

    /**
     * Get context
     */
    public Context getContext() {
        return context;
    }

    /**
     * Remove item from cart by item ID
     */
    public void removeFromCart(Integer itemId) {
        if (itemId != null) {
            // Find and remove item by ID
            for (CartItem item : cart.getItems()) {
                if (item.getId() != null && item.getId().equals(String.valueOf(itemId))) {
                    cart.removeItem(item.getProduct().getId());
                    saveCart();
                    return;
                }
            }
        }
    }

    /**
     * Update cart item quantity by product ID (for WebSocket sync)
     */
    public void updateCartItemQuantity(Integer productId, int quantity) {
        if (productId != null) {
            updateQuantity(String.valueOf(productId), quantity);
        }
    }

    /**
     * Check if product is in cart
     */
    public boolean isInCart(String productId) {
        for (CartItem item : cart.getItems()) {
            if (item.getProduct().getId().equals(productId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get quantity of product in cart
     */
    public int getProductQuantity(String productId) {
        for (CartItem item : cart.getItems()) {
            if (item.getProduct().getId().equals(productId)) {
                return item.getQuantity();
            }
        }
        return 0;
    }

    /**
     * Register cart update listener
     */
    public void registerListener(CartUpdateListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    /**
     * Unregister cart update listener
     */
    public void unregisterListener(CartUpdateListener listener) {
        listeners.remove(listener);
    }

    /**
     * Notify all listeners about cart update
     */
    private void notifyListeners() {
        for (CartUpdateListener listener : listeners) {
            listener.onCartUpdated(getCartItemCount(), getTotalPrice());
        }
    }

    /**
     * Interface for cart update listener
     */
    public interface CartUpdateListener {
        void onCartUpdated(int itemCount, double totalPrice);
    }
}
