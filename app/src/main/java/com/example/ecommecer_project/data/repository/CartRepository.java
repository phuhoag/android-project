package com.example.ecommecer_project.data.repository;

import com.example.ecommecer_project.model.AddToCartRequest;
import com.example.ecommecer_project.model.CartResponse;
import com.example.ecommecer_project.model.UpdateCartItemRequest;

import retrofit2.Call;

/**
 * Cart Repository Interface with JWT Authentication
 */
public interface CartRepository {
    /**
     * Get current user's cart from server (requires login)
     */
    Call<CartResponse> getUserCart();

    /**
     * Add item to cart on server (requires login)
     */
    Call<CartResponse> addToCart(AddToCartRequest request);

    /**
     * Update cart item on server (requires login)
     */
    Call<CartResponse> updateCartItem(int itemId, UpdateCartItemRequest request);

    /**
     * Remove item from cart on server (requires login)
     */
    Call<CartResponse> removeFromCart(int itemId);

    /**
     * Clear user's cart on server (requires login)
     */
    Call<Void> clearCart();
}
