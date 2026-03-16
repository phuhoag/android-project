package com.example.ecommecer_project.data.api;

import java.util.List;
import java.util.Map;

import com.example.ecommecer_project.model.AddToCartRequest;
import com.example.ecommecer_project.model.AuthResponse;
import com.example.ecommecer_project.model.CartResponse;
import com.example.ecommecer_project.model.Category;
import com.example.ecommecer_project.model.LoginRequest;
import com.example.ecommecer_project.model.LoginResponse;
import com.example.ecommecer_project.model.Order;
import com.example.ecommecer_project.model.PageResponse;
import com.example.ecommecer_project.model.Product;
import com.example.ecommecer_project.model.RefreshTokenRequest;
import com.example.ecommecer_project.model.RegisterRequest;
import com.example.ecommecer_project.model.UpdateCartItemRequest;
import com.example.ecommecer_project.model.User;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Retrofit API Service interface for E-commerce Spring Boot Backend
 */
public interface ApiService {
    
    // ============ Index/Home Endpoint ============
    /**
     * Get index page content (for testing connectivity)
     */
    @GET("index")
    Call<String> getIndex();
    
    // ============ JWT Authentication Endpoints ============
    /**
     * Login with JWT - Returns access token and refresh token
     */
    @POST("api/auth/login")
    Call<AuthResponse> loginJwt(@Body LoginRequest request);
    
    /**
     * Register with JWT - Returns access token and refresh token
     */
    @POST("api/auth/register")
    Call<AuthResponse> registerJwt(@Body RegisterRequest request);
    
    /**
     * Refresh access token using refresh token
     */
    @POST("api/auth/refresh")
    Call<AuthResponse> refreshToken(@Body RefreshTokenRequest request);
    
    /**
     * Get current user info (requires JWT token)
     */
    @GET("api/auth/me")
    Call<Map<String, Object>> getCurrentUser(@Header("Authorization") String token);
    
    // ============ User/Authentication Endpoints (Legacy) ============
    /**
     * Get all users (admin only)
     */
    @GET("api/users")
    Call<List<User>> getAllUsers();
    
    /**
     * Login user with JWT token - POST method
     * Calls Spring Boot backend /api/users/login
     */
    @POST("api/users/login")
    Call<LoginResponse> loginWithToken(@Body LoginRequest request);
    
    /**
     * Login user - Get user by email and password query params
     * @deprecated Use loginWithToken() instead for JWT authentication
     */
    @Deprecated
    @GET("api/users/login")
    Call<User> login(@Query("email") String email, @Query("password") String password);
    
    /**
     * Create new user (Register)
     */
    @POST("api/users")
    Call<User> createUser(@Body User user);
    
    /**
     * Reset/Update user password
     */
    @POST("api/users/reset-password")
    Call<Object> resetPassword(@Query("email") String email, @Query("newPassword") String newPassword);
    
    /**
     * Get user by email
     */
    @GET("api/users/email/{email}")
    Call<User> getUserByEmail(@Path("email") String email);
    
    /**
     * Get user by ID
     */
    @GET("api/users/{id}")
    Call<User> getUserById(@Path("id") int userId);
    
    /**
     * Update user information
     */
    @PUT("api/users/{id}")
    Call<User> updateUser(@Path("id") int userId, @Body User user);
    
    /**
     * Delete user account
     */
    @DELETE("api/users/{id}")
    Call<Void> deleteUser(@Path("id") int userId);
    
    // ============ Product Endpoints ============
    /**
     * Get all products
     */
    @GET("api/products")
    Call<List<Product>> getAllProducts();
    
    /**
     * Get products with pagination
     * @param page Page number (0-based)
     * @param size Page size (number of items per page)
     */
    @GET("api/products/page")
    Call<PageResponse<Product>> getProductsWithPagination(
        @Query("page") int page, 
        @Query("size") int size
    );
    
    /**
     * Get products by category
     */
    @GET("api/products/category/{category}")
    Call<List<Product>> getProductsByCategory(@Path("category") String category);
    
    /**
     * Search products by name
     */
    @GET("api/products/search")
    Call<List<Product>> searchProducts(@Query("name") String productName);
    
    /**
     * Get product by ID
     */
    @GET("api/products/{id}")
    Call<Product> getProductById(@Path("id") String productId);
    
    /**
     * Create new product (admin only)
     */
    @POST("api/products")
    Call<Product> createProduct(@Body Product product);
    
    /**
     * Update product (admin only)
     */
    @PUT("api/products/{id}")
    Call<Product> updateProduct(@Path("id") String productId, @Body Product product);
    
    /**
     * Delete product (admin only)
     */
    @DELETE("api/products/{id}")
    Call<Void> deleteProduct(@Path("id") String productId);
    
    // ============ Category Endpoints ============
    /**
     * Get all categories
     */
    @GET("api/categories")
    Call<List<Category>> getAllCategories();
    
    /**
     * Get category by ID
     */
    @GET("api/categories/{id}")
    Call<Category> getCategoryById(@Path("id") String categoryId);
    
    /**
     * Create new category (admin only)
     */
    @POST("api/categories")
    Call<Category> createCategory(@Body Category category);
    
    /**
     * Update category (admin only)
     */
    @PUT("api/categories/{id}")
    Call<Category> updateCategory(@Path("id") String categoryId, @Body Category category);
    
    /**
     * Delete category (admin only)
     */
    @DELETE("api/categories/{id}")
    Call<Void> deleteCategory(@Path("id") String categoryId);
    
    /**
     * Search categories by name
     * GET /api/categories/search?name=xxx
     */
    @GET("api/categories/search")
    Call<List<Category>> searchCategories(@Query("name") String name);
    
    // ============ Order Endpoints ============
    /**
     * Get all orders for specific user
     */
    @GET("api/orders/user/{userId}")
    Call<List<Order>> getUserOrders(@Path("userId") int userId);
    
    /**
     * Get all orders (admin only)
     */
    @GET("api/orders")
    Call<List<Order>> getAllOrders();
    
    /**
     * Get order by ID
     */
    @GET("api/orders/{id}")
    Call<Order> getOrderById(@Path("id") String orderId);
    
    /**
     * Create new order
     */
    @POST("api/orders")
    Call<Order> createOrder(@Body Order order);
    
    /**
     * Update order status
     */
    @PUT("api/orders/{id}/status")
    Call<Order> updateOrderStatus(@Path("id") String orderId, @Query("status") String status);
    
    /**
     * Cancel order
     */
    @DELETE("api/orders/{id}")
    Call<Void> cancelOrder(@Path("id") String orderId);
    
    // ============ Cart Endpoints with JWT Authentication ============
    /**
     * Get current user's cart (requires JWT token)
     * GET /api/cart
     */
    @GET("api/cart")
    Call<CartResponse> getUserCart(@Header("Authorization") String token);
    
    /**
     * Add item to cart (requires JWT token)
     * POST /api/cart/items
     */
    @POST("api/cart/items")
    Call<CartResponse> addToCart(
        @Header("Authorization") String token,
        @Body AddToCartRequest request
    );
    
    /**
     * Update cart item quantity (requires JWT token)
     * PUT /api/cart/items/{itemId}
     */
    @PUT("api/cart/items/{itemId}")
    Call<CartResponse> updateCartItem(
        @Header("Authorization") String token,
        @Path("itemId") int itemId,
        @Body UpdateCartItemRequest request
    );
    
    /**
     * Remove item from cart (requires JWT token)
     * DELETE /api/cart/items/{itemId}
     */
    @DELETE("api/cart/items/{itemId}")
    Call<CartResponse> removeFromCart(
        @Header("Authorization") String token,
        @Path("itemId") int itemId
    );
    
    /**
     * Clear user's cart (requires JWT token)
     * DELETE /api/cart
     */
    @DELETE("api/cart")
    Call<Void> clearCart(@Header("Authorization") String token);
    
    // ============ Collection Endpoints ============
    /**
     * Get all collections
     */
    @GET("api/collections")
    Call<List<com.example.ecommecer_project.model.Collection>> getAllCollections();
    
    /**
     * Get collection by ID
     */
    @GET("api/collections/{id}")
    Call<com.example.ecommecer_project.model.Collection> getCollectionById(@Path("id") int collectionId);
    
    /**
     * Get products in a collection
     */
    @GET("api/collections/{id}/products")
    Call<List<Product>> getCollectionProducts(@Path("id") int collectionId);
    
    /**
     * Get products filtered by category (for Collection page)
     * GET /api/collections/category/{categoryId}
     */
    @GET("api/collections/category/{categoryId}")
    Call<List<Product>> getProductsByCategory(@Path("categoryId") int categoryId);
}
