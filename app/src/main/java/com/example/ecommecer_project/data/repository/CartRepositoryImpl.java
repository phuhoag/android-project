package com.example.ecommecer_project.data.repository;

import android.content.Context;
import android.util.Log;

import com.example.ecommecer_project.data.api.ApiService;
import com.example.ecommecer_project.data.api.RetrofitClient;
import com.example.ecommecer_project.model.AddToCartRequest;
import com.example.ecommecer_project.model.CartResponse;
import com.example.ecommecer_project.model.UpdateCartItemRequest;
import com.example.ecommecer_project.util.SessionManager;

import retrofit2.Call;

/**
 * Cart Repository Implementation with JWT Authentication
 */
public class CartRepositoryImpl implements CartRepository {
    private static final String TAG = "CartRepositoryImpl";
    private final ApiService apiService;
    private final SessionManager sessionManager;

    public CartRepositoryImpl(Context context) {
        this.apiService = RetrofitClient.getInstance().getApiService();
        this.sessionManager = SessionManager.getInstance(context);
    }

    /**
     * Get Bearer token for API calls
     * SessionManager.getToken() already includes "Bearer " prefix
     */
    private String getBearerToken() {
        String token = sessionManager.getToken();  // Already has "Bearer " prefix
        Log.d(TAG, "Getting Bearer token...");
        if (token == null || token.isEmpty()) {
            Log.e(TAG, "❌ No token available - User not logged in!");
            throw new IllegalStateException("User not logged in. Please login first.");
        }
        Log.d(TAG, "✅ Token found: " + token.substring(0, Math.min(30, token.length())) + "...");
        return token;  // Don't add "Bearer " again!
    }

    @Override
    public Call<CartResponse> getUserCart() {
        return apiService.getUserCart(getBearerToken());
    }

    @Override
    public Call<CartResponse> addToCart(AddToCartRequest request) {
        return apiService.addToCart(getBearerToken(), request);
    }

    @Override
    public Call<CartResponse> updateCartItem(int itemId, UpdateCartItemRequest request) {
        return apiService.updateCartItem(getBearerToken(), itemId, request);
    }

    @Override
    public Call<CartResponse> removeFromCart(int itemId) {
        return apiService.removeFromCart(getBearerToken(), itemId);
    }

    @Override
    public Call<Void> clearCart() {
        return apiService.clearCart(getBearerToken());
    }
}
