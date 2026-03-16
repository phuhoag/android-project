# 📊 Báo Cáo Đồng Bộ Android ↔️ Spring Boot Backend

**Ngày kiểm tra:** 8/3/2026  
**Spring Boot Project:** `D:\spring-mvc\DemoApplication`  
**Android Project:** `D:\ecommecerproject`

---

## ✅ TỔNG QUAN - Đã Đồng Bộ Cơ Bản

### Các API Endpoints Đã Khớp:

- ✅ User Authentication (login, register, reset-password)
- ✅ Products (CRUD + search + filter by category)
- ✅ Categories (CRUD)
- ✅ Cart (get, add, update, remove, clear)
- ✅ Orders (get user orders, create order)
- ✅ CORS đã bật cho Android
- ✅ BASE_URL đã cấu hình trong Constants.java

---

## ⚠️ VẤN ĐỀ QUAN TRỌNG CẦN SỬA

### 🔴 1. Cart API Request Body KHÔNG KHỚP - Cần sửa ngay!

**Hiện tại Android đang làm sai:**

```java
// File: ApiService.java
@POST("api/cart/{userId}/items")
Call<Cart> addToCart(@Path("userId") int userId, @Body CartItem cartItem);
```

Android đang gửi toàn bộ object `CartItem` với nested `Product`, trong khi Spring Boot mong đợi format đơn giản hơn.

**Spring Boot mong đợi (AddToCartRequest):**

```json
{
  "productId": 3,
  "quantity": 1,
  "size": "M",
  "color": null
}
```

**✅ CÁCH SỬA:**

#### Bước 1: Tạo class `AddToCartRequest.java` trong Android

```java
// File: app/src/main/java/com/example/ecommecer_project/model/AddToCartRequest.java
package com.example.ecommecer_project.model;

public class AddToCartRequest {
    private Integer productId;
    private Integer quantity;
    private String size;
    private String color;

    public AddToCartRequest(Integer productId, Integer quantity, String size, String color) {
        this.productId = productId;
        this.quantity = quantity;
        this.size = size;
        this.color = color;
    }

    // Getters and Setters
    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
}
```

#### Bước 2: Sửa `ApiService.java`

```java
// BEFORE (SAI):
@POST("api/cart/{userId}/items")
Call<Cart> addToCart(@Path("userId") int userId, @Body CartItem cartItem);

// AFTER (ĐÚNG):
@POST("api/cart/{userId}/items")
Call<CartResponse> addToCart(@Path("userId") int userId, @Body AddToCartRequest request);
```

#### Bước 3: Tạo `CartResponse.java` để match với Spring Boot response

```java
// File: app/src/main/java/com/example/ecommecer_project/model/CartResponse.java
package com.example.ecommecer_project.model;

import java.util.List;

public class CartResponse {
    private Integer id;
    private Integer userId;
    private List<CartItemDTO> items;

    // Constructor
    public CartResponse() {}

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public List<CartItemDTO> getItems() { return items; }
    public void setItems(List<CartItemDTO> items) { this.items = items; }
}
```

#### Bước 4: Tạo `CartItemDTO.java` để match với Spring Boot

```java
// File: app/src/main/java/com/example/ecommecer_project/model/CartItemDTO.java
package com.example.ecommecer_project.model;

public class CartItemDTO {
    private Integer id;
    private Integer productId;
    private String productName;
    private Double productPrice;
    private String productImageUrl;
    private Integer quantity;
    private String color;
    private String size;

    // Constructor
    public CartItemDTO() {}

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public Double getProductPrice() { return productPrice; }
    public void setProductPrice(Double productPrice) { this.productPrice = productPrice; }

    public String getProductImageUrl() { return productImageUrl; }
    public void setProductImageUrl(String productImageUrl) { this.productImageUrl = productImageUrl; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }
}
```

#### Bước 5: Cập nhật code gọi API

```java
// BEFORE (SAI):
CartItem cartItem = new CartItem(product, quantity, size);
Call<Cart> call = apiService.addToCart(userId, cartItem);

// AFTER (ĐÚNG):
Integer productId = Integer.parseInt(product.getId()); // Convert String to Integer
AddToCartRequest request = new AddToCartRequest(productId, quantity, size, null);
Call<CartResponse> call = apiService.addToCart(userId, request);
```

---

### 🟡 2. Kiểu Dữ Liệu ID - Cần chuyển đổi

**Vấn đề:**

- Spring Boot sử dụng `Integer` cho tất cả ID
- Android sử dụng `String` cho Product ID và Category ID

**Giải pháp:** Khi gọi API, convert String sang Integer:

```java
// Product ID
Integer productId = Integer.parseInt(product.getId());

// Category ID
Integer categoryId = Integer.parseInt(category.getId());
```

---

### 🟡 3. Cập nhật ApiService.java - Sửa tất cả Cart endpoints

```java
// GET user cart
@GET("api/cart/{userId}")
Call<CartResponse> getUserCart(@Path("userId") int userId);

// ADD to cart
@POST("api/cart/{userId}/items")
Call<CartResponse> addToCart(@Path("userId") int userId, @Body AddToCartRequest request);

// UPDATE cart item
@PUT("api/cart/{userId}/items/{itemId}")
Call<CartResponse> updateCartItem(
    @Path("userId") int userId,
    @Path("itemId") int itemId,
    @Body UpdateCartItemRequest request
);

// REMOVE from cart
@DELETE("api/cart/{userId}/items/{itemId}")
Call<CartResponse> removeFromCart(@Path("userId") int userId, @Path("itemId") int itemId);

// CLEAR cart
@DELETE("api/cart/{userId}")
Call<Void> clearCart(@Path("userId") int userId);
```

---

## 📝 KIỂM TRA LẠI

### 1. Khởi động Spring Boot Server

```bash
cd D:\spring-mvc\DemoApplication
./gradlew bootRun
```

### 2. Kiểm tra server đang chạy

Mở browser: `http://localhost:8080/index`

### 3. Test API bằng Postman

#### Test Login:

```
GET http://localhost:8080/api/users/login?email=phu2026@gmail.com&password=123456
```

#### Test Get Products:

```
GET http://localhost:8080/api/products
```

#### Test Add to Cart:

```
POST http://localhost:8080/api/cart/5/items
Content-Type: application/json

{
  "productId": 3,
  "quantity": 1,
  "size": "M",
  "color": null
}
```

### 4. Cấu hình BASE_URL trong Android

**Cho Android Emulator:**

```java
public static final String BASE_URL = "http://10.0.2.2:8080/";
```

**Cho thiết bị thật:**

```java
// Lấy IP bằng lệnh: ipconfig
public static final String BASE_URL = "http://192.168.56.1:8080/";
```

### 5. Rebuild Android Project

```
Build → Clean Project
Build → Rebuild Project
```

---

## 🎯 CHECKLIST - Hoàn thành trước khi chạy App

- [ ] Tạo `AddToCartRequest.java`
- [ ] Tạo `CartResponse.java`
- [ ] Tạo `CartItemDTO.java`
- [ ] Tạo `UpdateCartItemRequest.java` (tương tự AddToCartRequest nhưng chỉ có `quantity`)
- [ ] Sửa tất cả Cart methods trong `ApiService.java`
- [ ] Cập nhật code gọi API trong các Activity/Fragment
- [ ] Kiểm tra BASE_URL trong `Constants.java`
- [ ] Rebuild Android project
- [ ] Test từng chức năng: Login → Browse Products → Add to Cart → Checkout

---

## 📌 LƯU Ý QUAN TRỌNG

1. **Product ID conversion:** Luôn convert String sang Integer khi gọi API
2. **Cart API:** Chỉ gửi productId, quantity, size, color - KHÔNG gửi toàn bộ Product object
3. **Response handling:** Parse `CartResponse` thay vì `Cart`
4. **Error handling:** Kiểm tra response.isSuccessful() và handle lỗi 404, 500
5. **Network permissions:** Đảm bảo AndroidManifest.xml có `<uses-permission android:name="android.permission.INTERNET"/>`
6. **Firewall:** Tắt Windows Firewall hoặc allow port 8080

---

## 🚀 SẴN SÀNG ĐỒNG BỘ

Sau khi sửa các vấn đề trên, Android app sẽ hoàn toàn tương thích với Spring Boot backend và có thể:

- ✅ Login/Register với BCrypt authentication
- ✅ Browse và search products
- ✅ Filter products by category
- ✅ Add/Update/Remove items trong cart
- ✅ Checkout và tạo orders
- ✅ Xem order history

**Trạng thái:** ⚠️ Cần sửa Cart API request body, sau đó sẽ ổn 100%
