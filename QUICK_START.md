# 🚀 HƯỚNG DẪN NHANH - Kết Nối Android App với Spring Boot

## Bước 1: Chuẩn Bị

### 1.1. Khởi động Spring Boot Server

```bash
cd path/to/your/spring-boot-project
./mvnw spring-boot:run
# Hoặc
./gradlew bootRun
```

Kiểm tra server đã chạy: Mở browser truy cập `http://localhost:8080/index`

### 1.2. Xác định địa chỉ IP máy tính

**Windows:**

```cmd
ipconfig
```

Tìm dòng "IPv4 Address" (VD: 192.168.1.100)

**Mac/Linux:**

```bash
ifconfig
# hoặc
ip addr show
```

---

## Bước 2: Cấu Hình Android App

### 2.1. Mở file Constants.java

Đường dẫn: `app/src/main/java/com/example/ecommecer_project/util/Constants.java`

### 2.2. Chọn BASE_URL phù hợp

**✅ Sử dụng Android Emulator (Khuyến nghị cho test):**

```java
public static final String BASE_URL = "http://10.0.2.2:8080/";
```

**✅ Sử dụng Thiết bị thật (Physical Device):**

```java
public static final String BASE_URL = "http://192.168.1.xxx:8080/";
```

_Thay `192.168.1.xxx` bằng IP máy tính của bạn_

**⚠️ Lưu ý:**

- Máy tính và điện thoại phải cùng mạng WiFi
- Tắt Firewall hoặc cho phép port 8080

---

## Bước 3: Test Kết Nối

### 3.1. Chạy ApiTestActivity

Có 2 cách để chạy ApiTestActivity:

**Cách 1: Thêm vào MainActivity**

```java
// Trong MainActivity.java, thêm button:
Button btnApiTest = findViewById(R.id.btn_api_test);
btnApiTest.setOnClickListener(v -> {
    Intent intent = new Intent(MainActivity.this, ApiTestActivity.class);
    startActivity(intent);
});
```

**Cách 2: Tạm thời đổi Launcher Activity**
Trong `AndroidManifest.xml`, chuyển intent-filter từ LoginActivity sang ApiTestActivity:

```xml
<activity
    android:name=".view.test.ApiTestActivity"
    android:exported="true">
    <intent-filter>
        <action android:name="android.intent.action.MAIN" />
        <category android:name="android.intent.category.LAUNCHER" />
    </intent-filter>
</activity>
```

### 3.2. Chạy các test theo thứ tự

1. **Test Connection** - Kiểm tra kết nối cơ bản
   - ✅ Thành công: Hiển thị "Kết nối thành công!"
   - ❌ Thất bại: Kiểm tra lại BASE_URL và server

2. **Test Login** - Kiểm tra đăng nhập
   - Sửa email/password trong `ApiTestActivity.java` (dòng 91-92)
   - Hoặc tạo user test trong database

3. **Test Products** - Lấy danh sách sản phẩm

4. **Test Register** - Đăng ký user mới

---

## Bước 4: Tích Hợp Vào App Chính

### 4.1. Sử dụng EcommerceRepository

```java
// Trong Activity/Fragment của bạn
private EcommerceRepository repository;

@Override
protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);

    repository = EcommerceRepository.getInstance();

    // Gọi API
    loadProducts();
}

private void loadProducts() {
    repository.getAllProducts().enqueue(new Callback<List<Product>>() {
        @Override
        public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
            if (response.isSuccessful() && response.body() != null) {
                List<Product> products = response.body();
                // Xử lý dữ liệu
            }
        }

        @Override
        public void onFailure(Call<List<Product>> call, Throwable t) {
            // Xử lý lỗi
        }
    });
}
```

### 4.2. Quản lý Session

```java
// Sau khi login thành công
SessionManager sessionManager = new SessionManager(this);
sessionManager.createLoginSession(user);

// Kiểm tra đã login chưa
if (sessionManager.isLoggedIn()) {
    int userId = sessionManager.getUserId();
    // Load dữ liệu user
}

// Logout
sessionManager.logout();
```

---

## Bước 5: Các API Có Sẵn

### Authentication

```java
// Login
repository.login(email, password).enqueue(callback);

// Register
repository.register(user).enqueue(callback);
```

### Products

```java
// Tất cả sản phẩm
repository.getAllProducts().enqueue(callback);

// Theo category
repository.getProductsByCategory("Electronics").enqueue(callback);

// Tìm kiếm
repository.searchProducts("laptop").enqueue(callback);

// Chi tiết sản phẩm
repository.getProductById(productId).enqueue(callback);
```

### Orders

```java
// Đơn hàng của user
repository.getUserOrders(userId).enqueue(callback);

// Tạo đơn hàng mới
repository.createOrder(order).enqueue(callback);

// Chi tiết đơn hàng
repository.getOrderById(orderId).enqueue(callback);
```

### Cart

```java
// Lấy giỏ hàng
repository.getUserCart(userId).enqueue(callback);

// Thêm vào giỏ
repository.addToCart(userId, cartItem).enqueue(callback);

// Cập nhật
repository.updateCartItem(userId, itemId, cartItem).enqueue(callback);

// Xóa
repository.removeFromCart(userId, itemId).enqueue(callback);
```

---

## 🔧 Xử Lý Lỗi Thường Gặp

### ❌ "Unable to resolve host" / "Failed to connect"

**Nguyên nhân:** Không kết nối được server

**Giải pháp:**

1. Kiểm tra Spring Boot đã chạy chưa
2. Kiểm tra BASE_URL đúng chưa
3. Ping thử: `ping 10.0.2.2` (emulator) hoặc `ping 192.168.1.xxx` (device)
4. Kiểm tra Firewall

### ❌ "Connection timeout"

**Giải pháp:** Server chạy chậm hoặc mạng yếu. Timeout đã được set 60s trong RetrofitClient.

### ❌ "404 Not Found"

**Nguyên nhân:** Endpoint không tồn tại

**Giải pháp:**

- Kiểm tra Spring Boot Controller có endpoint đó chưa
- Kiểm tra đường dẫn trong ApiService.java

### ❌ "CLEARTEXT communication not permitted"

**Giải pháp:** Đã được xử lý trong AndroidManifest.xml với `usesCleartextTraffic="true"`

---

## 📋 Checklist Cuối Cùng

- [ ] Spring Boot server đang chạy (http://localhost:8080)
- [ ] Đã cập nhật BASE_URL trong Constants.java
- [ ] Android Manifest có quyền INTERNET ✅ (đã có)
- [ ] usesCleartextTraffic="true" ✅ (đã có)
- [ ] Dependencies Retrofit đã thêm ✅ (đã có)
- [ ] Cùng mạng WiFi (nếu dùng thiết bị thật)
- [ ] Firewall cho phép port 8080
- [ ] Đã test ApiTestActivity

---

## 🎯 Các File Đã Tạo/Cập Nhật

1. **Constants.java** - Cấu hình BASE_URL và constants
2. **ApiService.java** - Định nghĩa các API endpoints
3. **RetrofitClient.java** - Singleton Retrofit client
4. **EcommerceRepository.java** - Repository pattern cho API calls
5. **SessionManager.java** - Quản lý user session
6. **ApiTestActivity.java** - Activity để test API
7. **activity_api_test.xml** - Layout cho test activity

---

## 💡 Tips Quan Trọng

1. **Luôn test với Emulator trước** (10.0.2.2 dễ hơn device thật)
2. **Kiểm tra Logcat** để debug (Android Studio → Logcat tab)
3. **Test từng endpoint một** để dễ tìm lỗi
4. **Thêm @CrossOrigin** trong Spring Boot Controllers
5. **Handle loading states** để UX tốt hơn

---

## 📞 Spring Boot Example Controller

Đảm bảo Spring Boot có controller tương tự:

```java
@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")  // ← Quan trọng!
public class ProductController {

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        List<Product> products = productService.findAll();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable String id) {
        Product product = productService.findById(id);
        return ResponseEntity.ok(product);
    }
}
```

---

## 🎉 Hoàn Thành!

Sau khi làm theo các bước trên, app Android của bạn đã có thể:

- ✅ Kết nối với Spring Boot backend
- ✅ Đăng nhập/Đăng ký
- ✅ Lấy danh sách sản phẩm
- ✅ Quản lý giỏ hàng
- ✅ Tạo đơn hàng

Xem thêm chi tiết trong [ANDROID_API_GUIDE.md](ANDROID_API_GUIDE.md)
