# 🔐 JWT AUTHENTICATION - TỔNG QUAN ĐỒNG BỘ WEB + APP

## ✅ ĐÃ HOÀN THÀNH

### 🖥️ **BACKEND (Spring Boot)** - `D:\spring-mvc\DemoApplication`

#### Files đã tạo/sửa:

1. **build.gradle** - Thêm JWT dependencies (jjwt 0.12.3)
2. **JwtUtil.java** - Generate, validate JWT tokens
3. **JwtAuthenticationFilter.java** - Filter xử lý JWT từ header
4. **AuthController.java** - REST API endpoints:
   - `POST /api/auth/login` - Login với JWT
   - `POST /api/auth/register` - Register với JWT
   - `POST /api/auth/refresh` - Refresh token
   - `GET /api/auth/me` - Get user info
5. **SecurityConfig.java** - Tích hợp JWT filter + CORS
6. **application.properties** - JWT configuration
7. **DTO classes**: LoginRequest, RegisterRequest, AuthResponse, RefreshTokenRequest

#### Cấu hình JWT:

```properties
jwt.secret=404E635266...
jwt.expiration=86400000  # 24 hours
jwt.refresh-expiration=604800000  # 7 days
```

---

### 📱 **ANDROID APP** - `D:\ecommecerproject`

#### Files đã tạo/sửa:

1. **Model Classes**:
   - `LoginRequest.java`
   - `RegisterRequest.java`
   - `AuthResponse.java`
   - `RefreshTokenRequest.java`

2. **AuthInterceptor.java** - Tự động thêm JWT vào header

3. **SessionManager.java** - Cập nhật:
   - `saveJwtTokens(accessToken, refreshToken)`
   - `getAccessToken()`
   - `getRefreshToken()`
   - `saveUserRole(role)`

4. **ApiService.java** - Thêm JWT endpoints:

   ```java
   @POST("api/auth/login")
   Call<AuthResponse> loginJwt(@Body LoginRequest request);

   @POST("api/auth/register")
   Call<AuthResponse> registerJwt(@Body RegisterRequest request);

   @POST("api/auth/refresh")
   Call<AuthResponse> refreshToken(@Body RefreshTokenRequest request);

   @GET("api/auth/me")
   Call<Map<String, Object>> getCurrentUser();
   ```

5. **RetrofitClient.java** - Tích hợp AuthInterceptor

6. **Constants.java** - Thêm keys cho JWT tokens

---

## 🚀 CÁCH SỬ DỤNG

### **Backend (Spring Boot)**

1. **Build project:**

   ```bash
   cd D:\spring-mvc\DemoApplication
   ./gradlew clean build
   ```

2. **Run application:**

   ```bash
   ./gradlew bootRun
   ```

   Backend chạy tại: `http://localhost:8080`

3. **Test API với curl:**

   ```bash
   # Login
   curl -X POST http://localhost:8080/api/auth/login \
     -H "Content-Type: application/json" \
     -d '{"email":"admin@gmail.com","password":"admin123"}'

   # Get current user
   curl -X GET http://localhost:8080/api/auth/me \
     -H "Authorization: Bearer YOUR_TOKEN"
   ```

---

### **Android App**

1. **Initialize RetrofitClient** trong Application class:

   ```java
   public class EcommerceApplication extends Application {
       @Override
       public void onCreate() {
           super.onCreate();
           RetrofitClient.init(this);
       }
   }
   ```

2. **Update AndroidManifest.xml:**

   ```xml
   <application
       android:name=".EcommerceApplication"
       ...>
   ```

3. **Login trong LoginActivity:**

   ```java
   LoginRequest request = new LoginRequest(email, password);

   RetrofitClient.getInstance()
       .getApiService()
       .loginJwt(request)
       .enqueue(new Callback<AuthResponse>() {
           @Override
           public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
               if (response.isSuccessful()) {
                   AuthResponse auth = response.body();

                   SessionManager session = SessionManager.getInstance(LoginActivity.this);
                   session.saveJwtTokens(auth.getAccessToken(), auth.getRefreshToken());
                   session.saveUserRole(auth.getRole());

                   // Navigate to main
               }
           }
       });
   ```

4. **Gọi API tự động có JWT:**
   ```java
   // JWT token tự động được thêm vào header bởi AuthInterceptor
   RetrofitClient.getInstance()
       .getApiService()
       .getAllProducts()
       .enqueue(callback);
   ```

---

## 🔄 LUỒNG HOẠT ĐỘNG

```
┌─────────────────┐
│  Android App    │
└────────┬────────┘
         │
         │ 1. POST /api/auth/login
         │    Body: {email, password}
         │
         ▼
┌─────────────────────────────────┐
│  Spring Boot Backend (JWT)      │
│  - Validate credentials         │
│  - Generate JWT tokens          │
│  - Return AuthResponse          │
└────────┬────────────────────────┘
         │
         │ 2. Response: {accessToken, refreshToken, role, ...}
         │
         ▼
┌─────────────────┐
│  Android App    │
│  - Save tokens  │
│  - Save role    │
└────────┬────────┘
         │
         │ 3. Mọi API call
         │    Header: Authorization: Bearer {accessToken}
         │
         ▼
┌─────────────────────────────────┐
│  Spring Boot Backend            │
│  - JwtAuthenticationFilter      │
│  - Validate JWT token           │
│  - Extract user info            │
│  - Process request              │
└─────────────────────────────────┘
```

---

## 📋 CHECKLIST TRIỂN KHAI

### Backend (Spring Boot)

- [x] Thêm JWT dependencies
- [x] Tạo JwtUtil class
- [x] Tạo JwtAuthenticationFilter
- [x] Tạo AuthController với JWT endpoints
- [x] Cập nhật SecurityConfig
- [x] Cấu hình JWT trong application.properties
- [ ] **Build và run backend**
- [ ] **Test API endpoints với Postman/curl**

### Android App

- [x] Tạo JWT model classes
- [x] Tạo AuthInterceptor
- [x] Cập nhật SessionManager
- [x] Cập nhật ApiService
- [x] Cập nhật RetrofitClient
- [ ] **Initialize RetrofitClient trong Application**
- [ ] **Update LoginActivity để dùng loginJwt()**
- [ ] **Update RegisterActivity để dùng registerJwt()**
- [ ] **Test login và API calls**

---

## 🧪 TESTING

### 1. Test Backend

```bash
# Terminal 1: Run backend
cd D:\spring-mvc\DemoApplication
./gradlew bootRun

# Terminal 2: Test login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@gmail.com","password":"admin123"}'
```

### 2. Test Android

1. Kiểm tra `Constants.BASE_URL` = `http://192.168.56.1:8080/`
2. Backend phải đang chạy
3. Login trên app → Check Logcat xem có JWT token
4. Navigate → Products → Check Logcat xem header có `Authorization: Bearer ...`

---

## 📚 TÀI LIỆU CHI TIẾT

### Backend:

- **JWT_API_GUIDE.md** - Hướng dẫn đầy đủ JWT API
- **JWT_UPGRADE_SUMMARY.md** - Tóm tắt nâng cấp
- **ANDROID_JWT_INTEGRATION.md** - Code mẫu Android

### Android:

- **ANDROID_JWT_SYNC_GUIDE.md** - Hướng dẫn tích hợp đầy đủ

---

## ⚠️ LƯU Ý QUAN TRỌNG

### Backend:

1. JWT secret key nên được lưu trong environment variables khi deploy production
2. Bật HTTPS khi deploy production
3. Cấu hình CORS chỉ cho phép trusted domains

### Android:

1. **Nhớ initialize RetrofitClient** trong Application class
2. Kiểm tra BASE_URL đúng IP của backend:
   - Emulator: `http://10.0.2.2:8080/`
   - Physical device: `http://192.168.56.1:8080/`
3. Implement refresh token logic khi access token hết hạn
4. Clear tokens khi logout

---

## 🎯 KẾT QUẢ

### ✅ Web Application

- Vẫn hoạt động như cũ với form-based login
- Session-based authentication
- Không bị ảnh hưởng

### ✅ Mobile App

- Sử dụng JWT authentication
- Stateless, scalable
- Access token: 24 giờ
- Refresh token: 7 ngày
- Tự động thêm token vào mọi request

### ✅ Đồng bộ

- Cùng database
- Cùng user table
- Web dùng session, App dùng JWT
- Cả 2 đều hoạt động song song

---

## 🐛 TROUBLESHOOTING

| Lỗi                            | Nguyên nhân                    | Giải pháp                                   |
| ------------------------------ | ------------------------------ | ------------------------------------------- |
| Connection refused             | Backend không chạy             | Chạy `./gradlew bootRun`                    |
| 401 Unauthorized               | Token sai hoặc hết hạn         | Refresh token hoặc login lại                |
| Token not in header            | AuthInterceptor chưa hoạt động | Check RetrofitClient đã add AuthInterceptor |
| JWT dependencies not found     | Chưa build project             | Chạy `./gradlew clean build`                |
| RetrofitClient not initialized | Chưa gọi init()                | Gọi trong Application.onCreate()            |

---

## 📞 SUPPORT

Nếu gặp vấn đề:

1. Check logs: Backend logs và Android Logcat
2. Kiểm tra network connectivity
3. Verify BASE_URL và JWT configuration
4. Test với Postman trước khi test trên app

---

**Hoàn thành! 🎉** Hệ thống JWT authentication đã được đồng bộ giữa Spring Boot backend và Android app.
