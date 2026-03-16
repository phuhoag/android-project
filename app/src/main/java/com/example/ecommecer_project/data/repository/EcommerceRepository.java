package com.example.ecommecer_project.data.repository;

import com.example.ecommecer_project.data.api.ApiService;
import com.example.ecommecer_project.data.api.RetrofitClient;
import com.example.ecommecer_project.model.AddToCartRequest;
import com.example.ecommecer_project.model.Cart;
import com.example.ecommecer_project.model.CartItem;
import com.example.ecommecer_project.model.CartResponse;
import com.example.ecommecer_project.model.Category;
import com.example.ecommecer_project.model.PageResponse;
import com.example.ecommecer_project.model.UpdateCartItemRequest;
import com.example.ecommecer_project.model.Order;
import com.example.ecommecer_project.model.Product;
import com.example.ecommecer_project.model.User;

import java.util.List;

import retrofit2.Call;

/**
 * Repository class for centralized API calls
 * This simplifies API access and makes code more maintainable
 */
public class EcommerceRepository {
    private final ApiService apiService;
    private static EcommerceRepository instance;

    private EcommerceRepository() {
        apiService = RetrofitClient.getInstance().getApiService();
    }

    public static synchronized EcommerceRepository getInstance() {
        if (instance == null) {
            instance = new EcommerceRepository();
        }
        return instance;
    }

    // ============ User/Authentication Methods ============
    
    /**
     * Test server connectivity by calling index endpoint
     */
    public Call<String> testConnection() {
        return apiService.getIndex();
    }

    /**
     * Login user
     */
    public Call<User> login(String email, String password) {
        return apiService.login(email, password);
    }

    /**
     * Register new user
     */
    public Call<User> register(User user) {
        return apiService.createUser(user);
    }

    /**
     * Get user by ID
     */
    public Call<User> getUserById(int userId) {
        return apiService.getUserById(userId);
    }

    /**
     * Get user by email
     */
    public Call<User> getUserByEmail(String email) {
        return apiService.getUserByEmail(email);
    }

    /**
     * Update user information
     */
    public Call<User> updateUser(int userId, User user) {
        return apiService.updateUser(userId, user);
    }

    /**
     * Get all users (admin)
     */
    public Call<List<User>> getAllUsers() {
        return apiService.getAllUsers();
    }

    /**
     * Reset user password
     */
    public Call<Object> resetPassword(String email, String newPassword) {
        return apiService.resetPassword(email, newPassword);
    }

    // ============ Product Methods ============

    /**
     * Get all products
     */
    public Call<List<Product>> getAllProducts() {
        return apiService.getAllProducts();
    }

    /**
     * Get products with pagination
     */
    public Call<PageResponse<Product>> getProductsWithPagination(int page, int size) {
        return apiService.getProductsWithPagination(page, size);
    }

    /**
     * Get product by ID
     */
    public Call<Product> getProductById(String productId) {
        return apiService.getProductById(productId);
    }

    /**
     * Get products by category
     */
    public Call<List<Product>> getProductsByCategory(String category) {
        return apiService.getProductsByCategory(category);
    }

    /**
     * Search products by name
     */
    public Call<List<Product>> searchProducts(String query) {
        return apiService.searchProducts(query);
    }

    /**
     * Create new product (admin)
     */
    public Call<Product> createProduct(Product product) {
        return apiService.createProduct(product);
    }

    /**
     * Update product (admin)
     */
    public Call<Product> updateProduct(String productId, Product product) {
        return apiService.updateProduct(productId, product);
    }

    // ============ Category Methods ============

    /**
     * Get all categories
     */
    public Call<List<Category>> getAllCategories() {
        return apiService.getAllCategories();
    }

    /**
     * Get category by ID
     */
    public Call<Category> getCategoryById(String categoryId) {
        return apiService.getCategoryById(categoryId);
    }

    /**
     * Create new category (admin)
     */
    public Call<Category> createCategory(Category category) {
        return apiService.createCategory(category);
    }

    /**
     * Update category (admin)
     */
    public Call<Category> updateCategory(String categoryId, Category category) {
        return apiService.updateCategory(categoryId, category);
    }

    /**
     * Delete category (admin)
     */
    public Call<Void> deleteCategory(String categoryId) {
        return apiService.deleteCategory(categoryId);
    }

    // ============ Collection Methods ============

    /**
     * Get all collections
     */
    public Call<List<com.example.ecommecer_project.model.Collection>> getAllCollections() {
        return apiService.getAllCollections();
    }

    /**
     * Get collection by ID
     */
    public Call<com.example.ecommecer_project.model.Collection> getCollectionById(int collectionId) {
        return apiService.getCollectionById(collectionId);
    }

    /**
     * Get products in a collection
     */
    public Call<List<Product>> getCollectionProducts(int collectionId) {
        return apiService.getCollectionProducts(collectionId);
    }

    // ============ Order Methods ============

    /**
     * Get user's orders
     */
    public Call<List<Order>> getUserOrders(int userId) {
        return apiService.getUserOrders(userId);
    }

    /**
     * Get all orders (admin)
     */
    public Call<List<Order>> getAllOrders() {
        return apiService.getAllOrders();
    }

    /**
     * Get order by ID
     */
    public Call<Order> getOrderById(String orderId) {
        return apiService.getOrderById(orderId);
    }

    /**
     * Create new order
     */
    public Call<Order> createOrder(Order order) {
        return apiService.createOrder(order);
    }

    /**
     * Update order status
     */
    public Call<Order> updateOrderStatus(String orderId, String status) {
        return apiService.updateOrderStatus(orderId, status);
    }

    /**
     * Cancel order
     */
    public Call<Void> cancelOrder(String orderId) {
        return apiService.cancelOrder(orderId);
    }

    // Note: Cart methods have been moved to CartRepository for better JWT handling
    // Use CartRepositoryImpl for cart operations
}

