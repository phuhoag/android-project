# Vấn Đề Đồng Bộ Giỏ Hàng Android - Web App

## 🔴 Vấn đề hiện tại

Android app và Web app **CHƯA đồng bộ** giỏ hàng vì:

### 1. API Endpoints không khớp

**Android ApiService.java đang gọi:**

```java
@GET("api/cart/{userId}")
Call<CartResponse> getUserCart(@Path("userId") int userId);

@POST("api/cart/{userId}/items")
Call<CartResponse> addToCart(@Path("userId") int userId, @Body AddToCartRequest request);
```

**Backend CartRestController thực tế:**

```java
@GetMapping("/api/cart")  // NO userId in path, uses JWT token
public ResponseEntity<?> getUserCart()

@PostMapping("/api/cart/items")  // NO userId in path, uses JWT token
public ResponseEntity<?> addToCart(@RequestBody AddToCartRequest request)
```

➡️ **Kết quả:** Android không gọi được cart API, trả về 404 Not Found

### 2. Android app KHÔNG gửi JWT token

Android cart API calls không có `@Header("Authorization")`, nên backend không biết user nào đang thao tác.

### 3. Web app dùng session-based cart

Web CartController dùng cả:

- Database (cho user đã đăng nhập)
- Session (cho guest user)

Nhưng Web KHÔNG gọi `/api/cart` REST API.

---

## ✅ Giải pháp

### Có 2 cách fix:

### **Cách 1: Update Android app sử dụng đúng API (Khuyến nghị)**

#### Bước 1: Update ApiService.java

```java
// ============ Cart Endpoints với JWT Authentication ============
/**
 * Get current user's cart (requires JWT)
 */
@GET("api/cart")
Call<CartResponse> getUserCart(@Header("Authorization") String token);

/**
 * Add item to cart (requires JWT)
 */
@POST("api/cart/items")
Call<CartResponse> addToCart(
    @Header("Authorization") String token,
    @Body AddToCartRequest request
);

/**
 * Update cart item (requires JWT)
 */
@PUT("api/cart/items/{itemId}")
Call<CartResponse> updateCartItem(
    @Header("Authorization") String token,
    @Path("itemId") int itemId,
    @Body UpdateCartItemRequest request
);

/**
 * Remove item from cart (requires JWT)
 */
@DELETE("api/cart/items/{itemId}")
Call<CartResponse> removeFromCart(
    @Header("Authorization") String token,
    @Path("itemId") int itemId
);

/**
 * Clear cart (requires JWT)
 */
@DELETE("api/cart")
Call<Void> clearCart(@Header("Authorization") String token);
```

#### Bước 2: Update CartRepository

```java
public Call<CartResponse> getUserCart() {
    String token = sessionManager.getToken();
    if (token == null || token.isEmpty()) {
        throw new IllegalStateException("User not logged in");
    }
    return apiService.getUserCart("Bearer " + token);
}

public Call<CartResponse> addToCart(AddToCartRequest request) {
    String token = sessionManager.getToken();
    if (token == null || token.isEmpty()) {
        throw new IllegalStateException("User not logged in");
    }
    return apiService.addToCart("Bearer " + token, request);
}
```

#### Bước 3: Update CartManager để sync với backend

Khi user login, sync local cart lên server:

```java
public void syncAfterLogin() {
    if (!sessionManager.isLoggedIn()) return;

    // Get local cart
    List<CartItem> localItems = getCartItems();

    // Sync each item to backend
    for (CartItem item : localItems) {
        AddToCartRequest request = new AddToCartRequest();
        request.setProductId(item.getProduct().getId());
        request.setQuantity(item.getQuantity());
        request.setColor(item.getColor());
        request.setSize(item.getSize());

        cartRepository.addToCart(request).enqueue(new Callback<CartResponse>() {
            @Override
            public void onResponse(Call<CartResponse> call, Response<CartResponse> response) {
                if (response.isSuccessful()) {
                    Log.d("Cart", "Synced item to server");
                }
            }

            @Override
            public void onFailure(Call<CartResponse> call, Throwable t) {
                Log.e("Cart", "Failed to sync: " + t.getMessage());
            }
        });
    }

    // Clear local cart after sync
    clearCart();

    // Load cart from server
    loadFromBackend();
}
```

---

### **Cách 2: Update Backend để support cả 2 API patterns**

Thêm endpoints mới trong CartRestController:

```java
/**
 * LEGACY ENDPOINTS - For backward compatibility with old Android app
 */

@GetMapping("/{userId}")
public ResponseEntity<?> getUserCartLegacy(@PathVariable Integer userId) {
    try {
        User user = userService.getUserById(userId);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        Cart cart = cartService.getOrCreateCart(user);
        List<CartItem> items = cartService.getCartItems(user);

        CartResponse response = new CartResponse();
        response.setId(cart.getId());
        response.setUserId(user.getId());
        response.setItems(items.stream()
                .map(this::convertToItemDTO)
                .collect(Collectors.toList()));

        return ResponseEntity.ok(response);
    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
}

@PostMapping("/{userId}/items")
public ResponseEntity<?> addToCartLegacy(@PathVariable Integer userId,
                                         @RequestBody AddToCartRequest request) {
    // Similar implementation...
}
```

---

## 🎯 Khuyến nghị

**Dùng Cách 1** vì:

- ✅ Bảo mật hơn (dùng JWT token)
- ✅ Không expose userId trong URL
- ✅ Chuẩn RESTful API best practices
- ✅ Đồng bộ dễ dàng giữa Android và Web

---

## 📝 Kết quả sau khi fix

Sau khi implement Cách 1:

1. **User login trên Android** → Giỏ hàng lưu vào database
2. **Mở Web app cùng tài khoản** → Reload page → Thấy giỏ hàng có sản phẩm từ Android
3. **Thêm sản phẩm trên Web** → Mở Android → Reload → Thấy sản phẩm mới

Cả 2 app dùng chung:

- Database để lưu cart
- JWT token để authentication
- Cùng một backend API

---

## 🚀 Next Steps

1. Update Android `ApiService.java` với JWT authentication
2. Update `CartRepository` để gửi Bearer token
3. Test thêm sản phẩm trên Android
4. Mở Web app, F5 reload
5. Verify giỏ hàng đã đồng bộ
