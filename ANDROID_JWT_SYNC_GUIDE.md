# 🔐 JWT Authentication - Android Integration Guide

## ✅ Những gì đã được thêm vào dự án Android

### 1. **Model Classes** (đã tạo)

- `LoginRequest.java` - Request body cho login
- `RegisterRequest.java` - Request body cho register
- `AuthResponse.java` - Response chứa JWT tokens
- `RefreshTokenRequest.java` - Request body cho refresh token

### 2. **AuthInterceptor.java** (đã tạo)

- Tự động thêm JWT token vào header của mọi request
- Skip authentication cho public endpoints (login, register)

### 3. **SessionManager.java** (đã cập nhật)

- `saveJwtTokens(accessToken, refreshToken)` - Lưu JWT tokens
- `getAccessToken()` - Lấy access token
- `getRefreshToken()` - Lấy refresh token
- `saveUserRole(role)` - Lưu user role
- `getUserRole()` - Lấy user role

### 4. **ApiService.java** (đã cập nhật)

```java
// JWT Authentication Endpoints
@POST("api/auth/login")
Call<AuthResponse> loginJwt(@Body LoginRequest request);

@POST("api/auth/register")
Call<AuthResponse> registerJwt(@Body RegisterRequest request);

@POST("api/auth/refresh")
Call<AuthResponse> refreshToken(@Body RefreshTokenRequest request);

@GET("api/auth/me")
Call<Map<String, Object>> getCurrentUser(@Header("Authorization") String token);
```

### 5. **RetrofitClient.java** (đã cập nhật)

- Thêm `AuthInterceptor` vào OkHttpClient
- Thêm method `init(Context)` để initialize với application context

### 6. **Constants.java** (đã cập nhật)

- `KEY_ACCESS_TOKEN` - Key cho access token
- `KEY_REFRESH_TOKEN` - Key cho refresh token
- `KEY_USER_ROLE` - Key cho user role

---

## 🚀 Cách sử dụng JWT trong Android App

### Bước 1: Initialize RetrofitClient trong Application hoặc MainActivity

**Option A: Tạo Application class (Recommended)**

```java
// app/src/main/java/.../EcommerceApplication.java
public class EcommerceApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Initialize RetrofitClient
        RetrofitClient.init(this);
    }
}
```

Thêm vào `AndroidManifest.xml`:

```xml
<application
    android:name=".EcommerceApplication"
    ...>
```

**Option B: Initialize trong MainActivity**

```java
@Override
protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_main);

    // Initialize RetrofitClient
    RetrofitClient.init(this);
}
```

---

### Bước 2: Update Login Activity

**Ví dụ: LoginActivity.java**

```java
private void performLogin(String email, String password) {
    LoginRequest request = new LoginRequest(email, password);

    RetrofitClient.getInstance()
        .getApiService()
        .loginJwt(request)
        .enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authResponse = response.body();

                    // Save JWT tokens
                    SessionManager sessionManager = SessionManager.getInstance(LoginActivity.this);
                    sessionManager.saveJwtTokens(
                        authResponse.getAccessToken(),
                        authResponse.getRefreshToken()
                    );
                    sessionManager.saveUserRole(authResponse.getRole());

                    // Create login session
                    User user = new User();
                    user.setEmail(authResponse.getEmail());
                    sessionManager.createLoginSession(user);

                    Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();

                    // Navigate to main activity
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();

                } else {
                    Toast.makeText(LoginActivity.this, "Login failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
}
```

---

### Bước 3: Update Register Activity

**Ví dụ: RegisterActivity.java**

```java
private void performRegister(String email, String password, String confirmPassword) {
    RegisterRequest request = new RegisterRequest(email, password, confirmPassword);

    RetrofitClient.getInstance()
        .getApiService()
        .registerJwt(request)
        .enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authResponse = response.body();

                    // Save JWT tokens
                    SessionManager sessionManager = SessionManager.getInstance(RegisterActivity.this);
                    sessionManager.saveJwtTokens(
                        authResponse.getAccessToken(),
                        authResponse.getRefreshToken()
                    );
                    sessionManager.saveUserRole(authResponse.getRole());

                    // Create login session
                    User user = new User();
                    user.setEmail(authResponse.getEmail());
                    sessionManager.createLoginSession(user);

                    Toast.makeText(RegisterActivity.this, "Registration successful!", Toast.LENGTH_SHORT).show();

                    // Navigate to main activity
                    Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();

                } else {
                    Toast.makeText(RegisterActivity.this, "Registration failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                Toast.makeText(RegisterActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
}
```

---

### Bước 4: Refresh Token khi hết hạn

```java
private void refreshAccessToken() {
    SessionManager sessionManager = SessionManager.getInstance(this);
    String refreshToken = sessionManager.getRefreshToken();

    if (refreshToken == null) {
        // No refresh token, redirect to login
        redirectToLogin();
        return;
    }

    RefreshTokenRequest request = new RefreshTokenRequest(refreshToken);

    RetrofitClient.getInstance()
        .getApiService()
        .refreshToken(request)
        .enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authResponse = response.body();

                    // Save new access token
                    sessionManager.saveJwtTokens(
                        authResponse.getAccessToken(),
                        sessionManager.getRefreshToken()  // Keep old refresh token
                    );

                    // Retry original request
                    retryOriginalRequest();

                } else {
                    // Refresh token expired, redirect to login
                    redirectToLogin();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                redirectToLogin();
            }
        });
}

private void redirectToLogin() {
    SessionManager.getInstance(this).logout();
    Intent intent = new Intent(this, LoginActivity.class);
    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
    startActivity(intent);
}
```

---

### Bước 5: Gọi API với JWT tự động

Sau khi đã login, mọi API call sẽ tự động có JWT token nhờ `AuthInterceptor`:

```java
// Get all products - JWT token tự động được thêm vào header
RetrofitClient.getInstance()
    .getApiService()
    .getAllProducts()
    .enqueue(new Callback<List<Product>>() {
        @Override
        public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
            if (response.isSuccessful()) {
                List<Product> products = response.body();
                // Process products
            } else if (response.code() == 401) {
                // Token expired, refresh it
                refreshAccessToken();
            }
        }

        @Override
        public void onFailure(Call<List<Product>> call, Throwable t) {
            // Handle error
        }
    });
```

---

## 🔄 Luồng hoạt động JWT

```
1. User Login/Register
   ↓
2. Backend trả về accessToken + refreshToken
   ↓
3. Android lưu tokens vào SharedPreferences (SessionManager)
   ↓
4. Mọi API call: AuthInterceptor tự động thêm "Authorization: Bearer {accessToken}"
   ↓
5. Nếu 401 (Unauthorized) → Token hết hạn
   ↓
6. Gọi /api/auth/refresh với refreshToken
   ↓
7. Lưu accessToken mới
   ↓
8. Retry request ban đầu
```

---

## ✅ Checklist tích hợp

- [x] Tạo JWT model classes
- [x] Tạo AuthInterceptor
- [x] Cập nhật SessionManager
- [x] Cập nhật ApiService với JWT endpoints
- [x] Cập nhật RetrofitClient với AuthInterceptor
- [ ] Initialize RetrofitClient trong Application/MainActivity
- [ ] Update LoginActivity để sử dụng loginJwt()
- [ ] Update RegisterActivity để sử dụng registerJwt()
- [ ] Implement refresh token logic
- [ ] Test login với JWT
- [ ] Test API calls với JWT token
- [ ] Handle token expiration

---

## 🧪 Testing

### Test Login

```bash
# Backend phải running trên http://192.168.56.1:8080
# App connect: http://192.168.56.1:8080/

1. Mở app → Login screen
2. Email: admin@gmail.com
3. Password: admin123
4. Login → Kiểm tra log để thấy JWT token
```

### Test API với JWT

```bash
1. Login thành công
2. Navigate đến ProductListActivity
3. Kiểm tra Logcat xem header có "Authorization: Bearer ..."
4. Products load thành công → JWT working!
```

---

## ⚠️ Lưu ý quan trọng

1. **BASE_URL**: Đảm bảo `Constants.BASE_URL` đúng IP của backend
   - Emulator: `http://10.0.2.2:8080/`
   - Physical device: `http://192.168.56.1:8080/`

2. **Initialize RetrofitClient**: Nhớ gọi `RetrofitClient.init(context)` trước khi sử dụng

3. **Token Expiration**: Access token hết hạn sau 24h, implement refresh logic

4. **Logout**: Nhớ clear tokens khi logout:

   ```java
   SessionManager.getInstance(this).logout();
   ```

5. **HTTPS**: Khi deploy production, đổi từ HTTP → HTTPS

---

## 🐛 Troubleshooting

### Lỗi: "RetrofitClient must be initialized"

→ Gọi `RetrofitClient.init(context)` trong Application hoặc MainActivity

### Lỗi: 401 Unauthorized

→ Token hết hạn hoặc sai, gọi refresh token hoặc login lại

### Lỗi: Connection refused

→ Kiểm tra BASE_URL và backend có đang chạy không

### Token không được thêm vào header

→ Kiểm tra AuthInterceptor có được add vào OkHttpClient không

---

## 📚 Tài liệu tham khảo

- Backend JWT API: `JWT_API_GUIDE.md` (trong Spring Boot project)
- Android Integration: File này
- Models: Check các file trong `/app/src/main/java/.../model/`

---

**Hoàn thành!** 🎉 Android app đã sẵn sàng tích hợp JWT authentication với Spring Boot backend.
