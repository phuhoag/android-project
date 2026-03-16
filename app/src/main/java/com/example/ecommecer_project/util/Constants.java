package com.example.ecommecer_project.util;

/**
 * Application constants
 */
public class Constants {
    // =============== CẤU HÌNH BASE_URL ===============
    // QUAN TRỌNG: Chọn 1 trong các option dưới, comment các dòng còn lại
    
    // ✅ OPTION 1: Android Emulator (AVD)
    // public static final String BASE_URL = "http://10.0.2.2:8080/";
    
    // ✅ OPTION 2: Device thật (Physical Device) - IP từ ipconfig của bạn
    public static final String BASE_URL = "http://192.168.56.1:8080/";
    
    // ✅ OPTION 3: Device thật - IP dự phòng
    // public static final String BASE_URL = "http://192.168.56.2:8080/";
    
    // Sau khi đổi URL, phải REBUILD app: Build → Rebuild Project
    // ===============================================
    
    // API Endpoints - Matching Spring Boot controllers
    public static final String ENDPOINT_INDEX = "index";
    public static final String ENDPOINT_API_USERS = "api/users";
    public static final String ENDPOINT_API_PRODUCTS = "api/products";
    public static final String ENDPOINT_API_ORDERS = "api/orders";
    public static final String ENDPOINT_API_CATEGORIES = "api/categories";
    public static final String ENDPOINT_API_CART = "api/cart";
    
    // Authentication Endpoints
    public static final String ENDPOINT_LOGIN = "api/users/login";
    public static final String ENDPOINT_REGISTER = "api/users";
    
    // Intent Keys
    public static final String EXTRA_PRODUCT_ID = "product_id";
    public static final String EXTRA_PRODUCT = "product";
    public static final String EXTRA_ORDER_ID = "order_id";
    public static final String EXTRA_USER_ID = "user_id";
    
    // Shared Preferences Keys
    public static final String PREFS_NAME = "EcommercePrefs";
    public static final String KEY_USER_ID = "user_id";
    public static final String KEY_USER_EMAIL = "user_email";
    public static final String KEY_USER_NAME = "user_name";
    public static final String KEY_USER_PHONE = "user_phone";
    public static final String KEY_USER_ROLE = "user_role";
    public static final String KEY_IS_LOGGED_IN = "is_logged_in";
    public static final String KEY_AUTH_TOKEN = "auth_token";  // Deprecated
    public static final String KEY_ACCESS_TOKEN = "access_token";
    public static final String KEY_REFRESH_TOKEN = "refresh_token";
    
    // Order Status
    public static final String ORDER_STATUS_PENDING = "PENDING";
    public static final String ORDER_STATUS_PROCESSING = "PROCESSING";
    public static final String ORDER_STATUS_SHIPPED = "SHIPPED";
    public static final String ORDER_STATUS_DELIVERED = "DELIVERED";
    public static final String ORDER_STATUS_CANCELLED = "CANCELLED";
    
    // Product Categories
    public static final String CATEGORY_ALL = "All";
    public static final String CATEGORY_ELECTRONICS = "Electronics";
    public static final String CATEGORY_FASHION = "Fashion";
    public static final String CATEGORY_HOME = "Home";
    public static final String CATEGORY_BOOKS = "Books";
    public static final String CATEGORY_SPORTS = "Sports";
    
    // Network
    public static final int CONNECT_TIMEOUT = 60; // seconds
    public static final int READ_TIMEOUT = 60; // seconds
    public static final int WRITE_TIMEOUT = 60; // seconds
}
