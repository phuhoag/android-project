# Hướng Dẫn Kết Nối Backend Spring Boot

## 📌 Cấu Hình

### 1. Kiểm tra BASE_URL trong Constants.java

File: `app/src/main/java/com/example/ecommecer_project/util/Constants.java`

```java
// ✅ OPTION 1: Android Emulator (AVD)
// public static final String BASE_URL = "http://10.0.2.2:8080/";

// ✅ OPTION 2: Device thật (Physical Device)
public static final String BASE_URL = "http://192.168.56.1:8080/";
```

**Chọn đúng URL theo thiết bị:**

- **Android Emulator**: `http://10.0.2.2:8080/`
- **Device thật**: `http://[IP_máy_tính]:8080/`
  - Lấy IP bằng lệnh: `ipconfig` (Windows) hoặc `ifconfig` (Mac/Linux)

### 2. Khởi động Spring Boot Backend

```bash
cd [đường_dẫn_project_spring]
mvn spring-boot:run
```

Hoặc chạy từ IDE (IntelliJ IDEA/Eclipse):

- Run `Application.java` main method
- Kiểm tra console hiển thị: `Tomcat started on port(s): 8080`
- Test: Mở trình duyệt và truy cập `http://localhost:8080/index`

### 3. Rebuild Android Project

Sau khi thay đổi BASE_URL:

1. **Android Studio**: Build → Rebuild Project
2. Hoặc: Build → Clean Project → Build Project

---

## 🛒 Chức Năng Giỏ Hàng với Backend

### Model đã được cập nhật

#### CartItem.java

```java
public class CartItem {
    private String id;
    private Product product;
    private int quantity;
    private String size;  // ✅ Đã thêm trường size

    // Constructor với size
    public CartItem(Product product, int quantity, String size) {
        this.product = product;
        this.quantity = quantity;
        this.size = size;
    }
}
```

### Cách sử dụng

#### 1. Thêm sản phẩm vào giỏ với size

Trong `ProductDetailActivity.java`:

```java
// User chọn size từ ChipGroup
String selectedSize = "M"; // hoặc XS, S, L, XL

// Thêm vào giỏ
cartManager.addToCart(product, 1, selectedSize);
```

#### 2. Hiển thị size trong giỏ hàng

Layout `item_cart.xml` đã có TextView:

```xml
<TextView
    android:id="@+id/tvProductSize"
    android:text="Size: M" />
```

`CartAdapter.java` tự động hiển thị:

```java
tvProductSize.setText("Size: " + cartItem.getSize());
```

---

## 🔄 Đồng Bộ với Backend API

### Sử dụng CartSyncHelper

```java
// Khởi tạo
CartSyncHelper cartSyncHelper = new CartSyncHelper(context);

// 1. Đồng bộ giỏ hàng local lên server
cartSyncHelper.syncCartToBackend(new CartSyncHelper.OnSyncCompleteListener() {
    @Override
    public void onSyncComplete() {
        Toast.makeText(context, "Cart synced", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onSyncFailed(String error) {
        Log.e("Cart", "Sync failed: " + error);
    }
});

// 2. Tải giỏ hàng từ server về local
cartSyncHelper.loadCartFromBackend(new CartSyncHelper.OnSyncCompleteListener() {
    @Override
    public void onSyncComplete() {
        Toast.makeText(context, "Cart loaded", Toast.LENGTH_SHORT).show();
        // Reload UI
    }

    @Override
    public void onSyncFailed(String error) {
        Log.e("Cart", "Load failed: " + error);
    }
});
```

### Tự động đồng bộ trong CartActivity

Thêm vào `CartActivity.java`:

```java
private CartSyncHelper cartSyncHelper;

@Override
protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_cart);

    cartSyncHelper = new CartSyncHelper(this);

    // Load cart từ server khi mở activity
    loadCartFromServer();
}

private void loadCartFromServer() {
    cartSyncHelper.loadCartFromBackend(new CartSyncHelper.OnSyncCompleteListener() {
        @Override
        public void onSyncComplete() {
            runOnUiThread(() -> {
                loadCartItems(); // Refresh UI
            });
        }

        @Override
        public void onSyncFailed(String error) {
            // Sử dụng cart local nếu không load được từ server
            runOnUiThread(() -> loadCartItems());
        }
    });
}
```

---

## 📡 API Endpoints Có Sẵn

### Cart APIs (đã implement trong ApiService.java)

| Method | Endpoint                            | Mô tả                 |
| ------ | ----------------------------------- | --------------------- |
| GET    | `/api/cart/{userId}`                | Lấy giỏ hàng của user |
| POST   | `/api/cart/{userId}/items`          | Thêm item vào giỏ     |
| PUT    | `/api/cart/{userId}/items/{itemId}` | Cập nhật số lượng     |
| DELETE | `/api/cart/{userId}/items/{itemId}` | Xóa item khỏi giỏ     |
| DELETE | `/api/cart/{userId}`                | Xóa tất cả items      |

### Product APIs

| Method | Endpoint                            | Mô tả                |
| ------ | ----------------------------------- | -------------------- |
| GET    | `/api/products`                     | Lấy tất cả sản phẩm  |
| GET    | `/api/products/{id}`                | Lấy sản phẩm theo ID |
| GET    | `/api/products/category/{category}` | Lọc theo danh mục    |
| GET    | `/api/products/search?name=...`     | Tìm kiếm sản phẩm    |

### User/Auth APIs

| Method | Endpoint                                  | Mô tả              |
| ------ | ----------------------------------------- | ------------------ |
| GET    | `/api/users/login?email=...&password=...` | Đăng nhập          |
| POST   | `/api/users`                              | Đăng ký            |
| GET    | `/api/users/{id}`                         | Lấy thông tin user |

---

## 🧪 Kiểm Tra Kết Nối

### Test bằng Logcat

Trong Android Studio:

1. Mở Logcat
2. Filter: `CartSyncHelper` hoặc `Retrofit`
3. Xem logs khi gọi API:

```
D/CartSyncHelper: Item synced: Silk Midi Dress
D/OkHttp: --> POST http://192.168.56.1:8080/api/cart/1/items
D/OkHttp: <-- 200 OK (125ms)
```

### Test bằng Postman

1. **Thêm vào giỏ**:

```
POST http://localhost:8080/api/cart/1/items
Content-Type: application/json

{
  "product": {
    "id": "1",
    "name": "Silk Midi Dress",
    "price": 450.0
  },
  "quantity": 1,
  "size": "M"
}
```

2. **Lấy giỏ hàng**:

```
GET http://localhost:8080/api/cart/1
```

---

## 🔧 Troubleshooting

### Lỗi: "Unable to resolve host"

- ✅ Kiểm tra Spring Boot đã chạy chưa
- ✅ Kiểm tra IP address trong BASE_URL
- ✅ Kiểm tra firewall không chặn port 8080
- ✅ Ping IP từ điện thoại/emulator

### Lỗi: "Connection refused"

- ✅ Spring Boot backend phải chạy trên `0.0.0.0:8080` không phải `localhost:8080`
- ✅ Trong `application.properties`:

```properties
server.address=0.0.0.0
server.port=8080
```

### Lỗi: "401 Unauthorized"

- ✅ Đảm bảo user đã đăng nhập
- ✅ SessionManager.isLoggedIn() == true
- ✅ Kiểm tra JWT token (nếu có)

### Cart không sync

- ✅ Kiểm tra user ID trong SessionManager
- ✅ Xem Logcat để tìm lỗi cụ thể
- ✅ Test API endpoint bằng Postman trước

---

## 📱 Demo Flow

1. **User Login** → SessionManager lưu userId
2. **Browse Products** → Click sản phẩm
3. **Product Detail** → Chọn size (XS/S/M/L/XL)
4. **Add to Cart** → Lưu local + sync backend (nếu online)
5. **View Cart** → Load từ backend (nếu online) hoặc local
6. **Update Quantity** → Sync real-time
7. **Checkout** → Tạo Order từ Cart

---

## 💡 Lưu Ý

- Cart được lưu **local** (SharedPreferences) và **backend** (MySQL/PostgreSQL)
- Khi **online**: Tự động sync với server
- Khi **offline**: Sử dụng dữ liệu local, sync sau khi có mạng
- Size được lưu trong CartItem và gửi lên backend
- Backend Spring Boot cần có endpoint tương ứng để nhận size

---

## 🎯 Các File Đã Cập Nhật

- ✅ `CartItem.java` - Thêm trường size
- ✅ `CartManager.java` - Method addToCart với size
- ✅ `ProductDetailActivity.java` - Lưu size khi add to cart
- ✅ `CartAdapter.java` - Hiển thị size
- ✅ `item_cart.xml` - TextView cho size
- ✅ `CartRepository.java` - Interface cho API calls
- ✅ `CartRepositoryImpl.java` - Implementation
- ✅ `CartSyncHelper.java` - Helper để sync với backend

---

Chúc bạn code vui! 🚀
