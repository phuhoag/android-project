# Hướng Dẫn Kết Nối Android App với Spring Boot Backend

## 🚀 Cấu Hình Backend URL

### 1. Xác định địa chỉ IP của máy chủ Spring Boot

**Trên Windows:**

```cmd
ipconfig
```

Tìm địa chỉ IPv4 của adapter mạng bạn đang dùng (thường là WiFi hoặc Ethernet)

**Trên Mac/Linux:**

```bash
ifconfig
```

### 2. Cấu hình BASE_URL trong Constants.java

Mở file: `app/src/main/java/com/example/ecommecer_project/util/Constants.java`

**Cho Android Emulator:**

```java
public static final String BASE_URL = "http://10.0.2.2:8080/";
```

**Cho thiết bị thật (Physical Device):**

```java
public static final String BASE_URL = "http://192.168.1.xxx:8080/";
// Thay 192.168.1.xxx bằng địa chỉ IP máy tính của bạn
```

**Lưu ý:**

- Đảm bảo máy tính và điện thoại cùng mạng WiFi
- Tắt Firewall hoặc cho phép port 8080

---

## 📱 Cách Sử Dụng API trong Android App

### 1. Test Kết Nối Server

```java
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ecommecer_project.data.repository.EcommerceRepository;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TestConnectionActivity extends AppCompatActivity {
    private static final String TAG = "TestConnection";
    private EcommerceRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        repository = EcommerceRepository.getInstance();
        testServerConnection();
    }

    private void testServerConnection() {
        repository.testConnection().enqueue(new Callback<String>() {
            @Override
            public void onResponse(Call<String> call, Response<String> response) {
                if (response.isSuccessful()) {
                    Log.d(TAG, "✅ Kết nối thành công!");
                    Log.d(TAG, "Response: " + response.body());
                    Toast.makeText(TestConnectionActivity.this,
                        "Kết nối thành công!", Toast.LENGTH_SHORT).show();
                } else {
                    Log.e(TAG, "❌ Lỗi: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<String> call, Throwable t) {
                Log.e(TAG, "❌ Kết nối thất bại: " + t.getMessage());
                Toast.makeText(TestConnectionActivity.this,
                    "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
```

---

### 2. Đăng Nhập (Login)

```java
import com.example.ecommecer_project.data.repository.EcommerceRepository;
import com.example.ecommecer_project.model.User;
import com.example.ecommecer_project.util.SessionManager;

public class LoginActivity extends AppCompatActivity {
    private EcommerceRepository repository;
    private SessionManager sessionManager;

    private void loginUser(String email, String password) {
        repository = EcommerceRepository.getInstance();
        sessionManager = new SessionManager(this);

        repository.login(email, password).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();

                    // Lưu session
                    sessionManager.createLoginSession(user);

                    Toast.makeText(LoginActivity.this,
                        "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();

                    // Chuyển đến MainActivity
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(LoginActivity.this,
                        "Email hoặc mật khẩu không đúng!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Log.e("Login", "Lỗi: " + t.getMessage());
                Toast.makeText(LoginActivity.this,
                    "Lỗi kết nối server", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
```

---

### 3. Đăng Ký (Register)

```java
private void registerUser(String email, String password, String name) {
    User newUser = new User();
    newUser.setEmail(email);
    newUser.setPassword(password);
    newUser.setName(name);
    newUser.setRole("USER");

    repository.register(newUser).enqueue(new Callback<User>() {
        @Override
        public void onResponse(Call<User> call, Response<User> response) {
            if (response.isSuccessful() && response.body() != null) {
                Toast.makeText(RegisterActivity.this,
                    "Đăng ký thành công!", Toast.LENGTH_SHORT).show();

                // Tự động đăng nhập hoặc quay về login
                finish();
            } else {
                Toast.makeText(RegisterActivity.this,
                    "Email đã tồn tại!", Toast.LENGTH_SHORT).show();
            }
        }

        @Override
        public void onFailure(Call<User> call, Throwable t) {
            Toast.makeText(RegisterActivity.this,
                "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
        }
    });
}
```

---

### 4. Lấy Danh Sách Sản Phẩm

```java
import com.example.ecommecer_project.model.Product;
import java.util.List;

private void loadProducts() {
    repository.getAllProducts().enqueue(new Callback<List<Product>>() {
        @Override
        public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
            if (response.isSuccessful() && response.body() != null) {
                List<Product> products = response.body();

                // Hiển thị trong RecyclerView
                productAdapter.setProducts(products);

                Log.d("Products", "Số sản phẩm: " + products.size());
            }
        }

        @Override
        public void onFailure(Call<List<Product>> call, Throwable t) {
            Log.e("Products", "Lỗi: " + t.getMessage());
        }
    });
}
```

---

### 5. Tìm Kiếm Sản Phẩm

```java
private void searchProducts(String query) {
    repository.searchProducts(query).enqueue(new Callback<List<Product>>() {
        @Override
        public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
            if (response.isSuccessful() && response.body() != null) {
                List<Product> searchResults = response.body();
                // Cập nhật UI
                productAdapter.setProducts(searchResults);
            }
        }

        @Override
        public void onFailure(Call<List<Product>> call, Throwable t) {
            Log.e("Search", "Lỗi: " + t.getMessage());
        }
    });
}
```

---

### 6. Lấy Sản Phẩm Theo Category

```java
private void loadProductsByCategory(String category) {
    repository.getProductsByCategory(category).enqueue(new Callback<List<Product>>() {
        @Override
        public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
            if (response.isSuccessful() && response.body() != null) {
                List<Product> products = response.body();
                productAdapter.setProducts(products);
            }
        }

        @Override
        public void onFailure(Call<List<Product>> call, Throwable t) {
            Log.e("Category", "Lỗi: " + t.getMessage());
        }
    });
}
```

---

### 7. Tạo Đơn Hàng

```java
import com.example.ecommecer_project.model.Order;

private void createOrder(int userId, List<CartItem> items, double totalAmount) {
    Order order = new Order();
    order.setUserId(userId);
    order.setItems(items);
    order.setTotalAmount(totalAmount);
    order.setStatus("PENDING");

    repository.createOrder(order).enqueue(new Callback<Order>() {
        @Override
        public void onResponse(Call<Order> call, Response<Order> response) {
            if (response.isSuccessful() && response.body() != null) {
                Order createdOrder = response.body();
                Toast.makeText(CheckoutActivity.this,
                    "Đặt hàng thành công! Mã đơn: " + createdOrder.getId(),
                    Toast.LENGTH_SHORT).show();

                // Xóa giỏ hàng
                clearCart(userId);
            }
        }

        @Override
        public void onFailure(Call<Order> call, Throwable t) {
            Toast.makeText(CheckoutActivity.this,
                "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
        }
    });
}
```

---

### 8. Lấy Lịch Sử Đơn Hàng

```java
private void loadUserOrders(int userId) {
    repository.getUserOrders(userId).enqueue(new Callback<List<Order>>() {
        @Override
        public void onResponse(Call<List<Order>> call, Response<List<Order>> response) {
            if (response.isSuccessful() && response.body() != null) {
                List<Order> orders = response.body();
                orderAdapter.setOrders(orders);
            }
        }

        @Override
        public void onFailure(Call<List<Order>> call, Throwable t) {
            Log.e("Orders", "Lỗi: " + t.getMessage());
        }
    });
}
```

---

### 9. Thêm Sản Phẩm Vào Giỏ Hàng

```java
import com.example.ecommecer_project.model.Cart;
import com.example.ecommecer_project.model.CartItem;

private void addToCart(int userId, Product product, int quantity) {
    CartItem cartItem = new CartItem();
    cartItem.setProductId(product.getId());
    cartItem.setProductName(product.getName());
    cartItem.setPrice(product.getPrice());
    cartItem.setQuantity(quantity);
    cartItem.setImageUrl(product.getImageUrl());

    repository.addToCart(userId, cartItem).enqueue(new Callback<Cart>() {
        @Override
        public void onResponse(Call<Cart> call, Response<Cart> response) {
            if (response.isSuccessful()) {
                Toast.makeText(ProductDetailActivity.this,
                    "Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show();
            }
        }

        @Override
        public void onFailure(Call<Cart> call, Throwable t) {
            Toast.makeText(ProductDetailActivity.this,
                "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
        }
    });
}
```

---

### 10. Lấy Giỏ Hàng

```java
private void loadCart(int userId) {
    repository.getUserCart(userId).enqueue(new Callback<Cart>() {
        @Override
        public void onResponse(Call<Cart> call, Response<Cart> response) {
            if (response.isSuccessful() && response.body() != null) {
                Cart cart = response.body();
                cartAdapter.setCartItems(cart.getItems());

                // Tính tổng tiền
                double total = cart.getTotalAmount();
                tvTotalAmount.setText(String.format("%.2f VNĐ", total));
            }
        }

        @Override
        public void onFailure(Call<Cart> call, Throwable t) {
            Log.e("Cart", "Lỗi: " + t.getMessage());
        }
    });
}
```

---

## 🔧 Xử Lý Lỗi Phổ Biến

### 1. Lỗi "Unable to resolve host"

**Nguyên nhân:** Không kết nối được đến server
**Giải pháp:**

- Kiểm tra Spring Boot server đã chạy chưa
- Kiểm tra địa chỉ IP trong Constants.java
- Đảm bảo cùng mạng WiFi (nếu dùng thiết bị thật)
- Kiểm tra Firewall

### 2. Lỗi "CLEARTEXT communication not permitted"

**Giải pháp:** Đã được xử lý trong AndroidManifest.xml:

```xml
android:usesCleartextTraffic="true"
```

### 3. Lỗi "Connection timeout"

**Giải pháp:** Tăng timeout trong RetrofitClient.java (đã set 60s)

### 4. Lỗi 404 Not Found

**Nguyên nhân:** Endpoint không tồn tại
**Giải pháp:**

- Kiểm tra Spring Boot Controller endpoints
- Đảm bảo API path trong ApiService khớp với backend

---

## 📋 Checklist Trước Khi Test

- [ ] Spring Boot server đang chạy (http://localhost:8080)
- [ ] Đã cập nhật BASE_URL trong Constants.java
- [ ] Android Manifest có quyền INTERNET
- [ ] Cùng mạng WiFi (nếu dùng thiết bị thật)
- [ ] Firewall cho phép port 8080
- [ ] Test endpoint /index trước

---

## 🎯 Endpoints Đã Hỗ Trợ

### Authentication

- `GET /api/users/login` - Đăng nhập
- `POST /api/users` - Đăng ký

### Products

- `GET /api/products` - Lấy tất cả sản phẩm
- `GET /api/products/{id}` - Lấy sản phẩm theo ID
- `GET /api/products/category/{category}` - Lọc theo category
- `GET /api/products/search?name={name}` - Tìm kiếm

### Orders

- `GET /api/orders/user/{userId}` - Lấy đơn hàng của user
- `POST /api/orders` - Tạo đơn hàng mới
- `GET /api/orders/{id}` - Chi tiết đơn hàng

### Cart

- `GET /api/cart/{userId}` - Lấy giỏ hàng
- `POST /api/cart/{userId}/items` - Thêm vào giỏ
- `PUT /api/cart/{userId}/items/{itemId}` - Cập nhật số lượng
- `DELETE /api/cart/{userId}/items/{itemId}` - Xóa khỏi giỏ

---

## 💡 Tips

1. **Luôn test với Emulator trước** (dùng 10.0.2.2)
2. **Check logs** để debug (sử dụng Logcat)
3. **Sử dụng SessionManager** để quản lý user session
4. **Handle errors properly** trong callback
5. **Test từng endpoint một** để dễ debug

---

## 📞 Spring Boot Backend Requirements

Đảm bảo Spring Boot backend có các Controller sau:

```java
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class UserController {
    @GetMapping("/users/login")
    public ResponseEntity<User> login(@RequestParam String email, @RequestParam String password) {
        // Implementation
    }

    @PostMapping("/users")
    public ResponseEntity<User> register(@RequestBody User user) {
        // Implementation
    }
}

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {
    @GetMapping
    public List<Product> getAllProducts() {
        // Implementation
    }
}
```

**Quan trọng:** Sử dụng `@CrossOrigin(origins = "*")` để cho phép Android app truy cập.

---

Chúc bạn thành công! 🎉
