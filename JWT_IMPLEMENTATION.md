# 🔐 JWT AUTHENTICATION - HƯỚNG DẪN TRIỂN KHAI

## 📋 Tổng Quan

Hệ thống authentication đã được nâng cấp lên JWT (JSON Web Token) cho Spring Boot backend. JWT cung cấp stateless authentication, phù hợp cho RESTful API và mobile apps.

## ✨ Tính Năng Mới

- ✅ **JWT Token-based Authentication** - Stateless, không cần session
- ✅ **Spring Security Integration** - Bảo mật toàn diện
- ✅ **Token Expiration** - Token tự động hết hạn sau 24 giờ
- ✅ **Role-based Access Control** - Phân quyền USER/ADMIN
- ✅ **Backward Compatible** - Vẫn hỗ trợ GET login (deprecated)
- ✅ **Auto Registration Token** - Đăng ký xong tự động có token

---

## 🏗️ Kiến Trúc Hệ Thống

```
┌─────────────────┐
│  Android App    │
└────────┬────────┘
         │ HTTP Request + JWT Token
         ▼
┌─────────────────────────────────────────┐
│    Spring Boot Backend (Port 8080)      │
├─────────────────────────────────────────┤
│  JwtAuthenticationFilter                │ ◄── Validate JWT Token
│  SecurityConfig                          │ ◄── Configure Security
│  UserController                          │ ◄── Handle Login/Register
│  JwtUtil                                 │ ◄── Generate/Parse Token
│  UserService                             │ ◄── Business Logic
│  UserRepository                          │ ◄── Database Access
└────────┬────────────────────────────────┘
         │
         ▼
┌─────────────────┐
│  MySQL Database │
└─────────────────┘
```

---

## 📁 Các File Mới Được Tạo

### 1. **JwtUtil.java** - JWT Token Utility
- Generate JWT token với user info
- Validate token
- Extract claims (userId, email, role)
- Check token expiration

### 2. **JwtAuthenticationFilter.java** - Request Interceptor
- Intercept mọi HTTP requests
- Extract JWT token từ Authorization header
- Validate token và set authentication context
- Allow requests qua nếu token hợp lệ

### 3. **SecurityConfig.java** - Spring Security Configuration
- Configure HTTP security
- Define public vs protected endpoints
- Enable CORS cho Android app
- Setup stateless session management

### 4. **LoginRequest.java** - Request DTO
```java
{
    "email": "user@example.com",
    "password": "password123"
}
```

### 5. **LoginResponse.java** - Response DTO
```java
{
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "type": "Bearer",
    "user": {
        "id": 1,
        "email": "user@example.com",
        "name": "John Doe",
        "role": "USER"
    }
}
```

---

## 🔧 Cấu Hình

### application.properties
```properties
# JWT Configuration
jwt.secret=mySecretKeyForJWTTokenGenerationAndValidation12345678901234567890
jwt.expiration=86400000  # 24 hours in milliseconds
```

**⚠️ QUAN TRỌNG**: 
- Trong production, đổi `jwt.secret` thành một chuỗi random phức tạp
- Không commit secret vào Git
- Sử dụng environment variables hoặc encrypted config

---

## 🚀 API Endpoints

### 1. **Login (Mới)**
```http
POST /api/users/login
Content-Type: application/json

{
    "email": "test123@gmail.com",
    "password": "123456"
}
```

**Response (Success - 200 OK):**
```json
{
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjEsInJvbGUiOiJVU0VSIiwic3ViIjoidGVzdDEyM0BnbWFpbC5jb20iLCJpYXQiOjE3MDk5ODk2MDAsImV4cCI6MTcxMDA3NjAwMH0.xyz...",
    "type": "Bearer",
    "user": {
        "id": 1,
        "email": "test123@gmail.com",
        "name": "Test User",
        "role": "USER",
        "created_at": "2024-03-09T10:00:00"
    }
}
```

**Response (Failed - 401 Unauthorized):**
```json
{
    "error": "Invalid email or password"
}
```

### 2. **Register (Mới)**
```http
POST /api/users/register
Content-Type: application/json

{
    "email": "newuser@gmail.com",
    "password": "password123",
    "name": "New User",
    "phone": "0123456789"
}
```

**Response (Success - 201 Created):**
```json
{
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "type": "Bearer",
    "user": {
        "id": 5,
        "email": "newuser@gmail.com",
        "name": "New User",
        "phone": "0123456789",
        "role": "USER",
        "created_at": "2024-03-09T15:30:00"
    }
}
```

### 3. **Protected Endpoints** (Cần JWT Token)
```http
GET /api/users/{id}
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...

PUT /api/users/{id}
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...

DELETE /api/users/{id}
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### 4. **Public Endpoints** (Không cần token)
- `POST /api/users/login`
- `POST /api/users/register`
- `GET /api/categories/**`
- `GET /api/products/**`

---

## 🧪 Test với Postman

### Test 1: Login
1. Mở Postman
2. Create new POST request:
   - URL: `http://localhost:8080/api/users/login`
   - Body → raw → JSON:
   ```json
   {
       "email": "test123@gmail.com",
       "password": "123456"
   }
   ```
3. Send → Nhận được token trong response
4. Copy token để dùng cho các requests khác

### Test 2: Access Protected Endpoint
1. Create new GET request:
   - URL: `http://localhost:8080/api/users/1`
   - Headers:
     - Key: `Authorization`
     - Value: `Bearer YOUR_TOKEN_HERE`
2. Send → Nhận được user info

### Test 3: Register New User
1. Create new POST request:
   - URL: `http://localhost:8080/api/users/register`
   - Body → raw → JSON:
   ```json
   {
       "email": "newuser@test.com",
       "password": "password123",
       "name": "Test User"
   }
   ```
2. Send → Nhận được token ngay sau khi đăng ký

---

## 📱 Tích Hợp Android App

### 1. Update API Service

```java
public interface ApiService {
    
    // Login - POST method
    @POST("api/users/login")
    Call<LoginResponse> login(@Body LoginRequest request);
    
    // Register
    @POST("api/users/register")
    Call<LoginResponse> register(@Body User user);
    
    // Protected endpoints - Thêm @Header
    @GET("api/users/{id}")
    Call<User> getUserById(
        @Path("id") int userId,
        @Header("Authorization") String authToken
    );
    
    @PUT("api/users/{id}")
    Call<User> updateUser(
        @Path("id") int userId,
        @Body User user,
        @Header("Authorization") String authToken
    );
}
```

### 2. Create DTOs

**LoginRequest.java:**
```java
public class LoginRequest {
    private String email;
    private String password;
    
    // Constructor, getters, setters
}
```

**LoginResponse.java:**
```java
public class LoginResponse {
    private String token;
    private String type;
    private User user;
    
    // Constructor, getters, setters
}
```

### 3. Update SessionManager

```java
public class SessionManager {
    private static final String KEY_TOKEN = "jwt_token";
    private static final String KEY_USER_ID = "user_id";
    private SharedPreferences prefs;
    
    public void saveAuthToken(String token) {
        prefs.edit().putString(KEY_TOKEN, token).apply();
    }
    
    public String getAuthToken() {
        return prefs.getString(KEY_TOKEN, null);
    }
    
    public String getAuthHeader() {
        String token = getAuthToken();
        return token != null ? "Bearer " + token : null;
    }
    
    public boolean isLoggedIn() {
        return getAuthToken() != null;
    }
    
    public void logout() {
        prefs.edit().clear().apply();
    }
}
```

### 4. Update Login Activity

```java
// In LoginPresenterImpl
public void login(String email, String password) {
    LoginRequest request = new LoginRequest(email, password);
    
    apiService.login(request).enqueue(new Callback<LoginResponse>() {
        @Override
        public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
            if (response.isSuccessful() && response.body() != null) {
                LoginResponse loginResponse = response.body();
                
                // Save JWT token
                sessionManager.saveAuthToken(loginResponse.getToken());
                
                // Save user info
                sessionManager.saveUserSession(loginResponse.getUser());
                
                view.onLoginSuccess(loginResponse.getUser());
            } else {
                view.onLoginError("Invalid credentials");
            }
        }
        
        @Override
        public void onFailure(Call<LoginResponse> call, Throwable t) {
            view.onLoginError("Network error");
        }
    });
}
```

### 5. Making Authenticated Requests

```java
// Example: Get user profile
String authHeader = sessionManager.getAuthHeader(); // "Bearer xxx..."

apiService.getUserById(userId, authHeader)
    .enqueue(new Callback<User>() {
        @Override
        public void onResponse(Call<User> call, Response<User> response) {
            if (response.isSuccessful()) {
                User user = response.body();
                // Update UI
            } else if (response.code() == 401) {
                // Token expired or invalid - redirect to login
                sessionManager.logout();
                // Navigate to login screen
            }
        }
        
        @Override
        public void onFailure(Call<User> call, Throwable t) {
            // Handle error
        }
    });
```

### 6. Interceptor cho Retrofit (Optional nhưng recommended)

```java
OkHttpClient client = new OkHttpClient.Builder()
    .addInterceptor(chain -> {
        Request original = chain.request();
        Request.Builder requestBuilder = original.newBuilder();
        
        // Tự động thêm token vào mọi request
        String token = sessionManager.getAuthToken();
        if (token != null) {
            requestBuilder.header("Authorization", "Bearer " + token);
        }
        
        Request request = requestBuilder.build();
        return chain.proceed(request);
    })
    .build();

Retrofit retrofit = new Retrofit.Builder()
    .baseUrl(BASE_URL)
    .client(client)
    .addConverterFactory(GsonConverterFactory.create())
    .build();
```

---

## 🔒 Security Best Practices

### 1. **JWT Secret Key**
```properties
# ❌ BAD - Quá đơn giản
jwt.secret=secret123

# ✅ GOOD - Random, dài, phức tạp
jwt.secret=8f4e7c3b2a1d9e6f5a4c3b2e1f0d9c8b7a6e5d4c3b2a1f0e9d8c7b6a5e4d3c2b1a
```

### 2. **Token Expiration**
```properties
# Thời gian hợp lý cho mobile app
jwt.expiration=86400000    # 24 hours
jwt.expiration=604800000   # 7 days
jwt.expiration=2592000000  # 30 days
```

### 3. **HTTPS trong Production**
- Luôn dùng HTTPS để encrypt token trong transit
- Không gửi token qua HTTP

### 4. **Token Storage trên Android**
- Dùng SharedPreferences với MODE_PRIVATE
- Hoặc dùng EncryptedSharedPreferences cho bảo mật tốt hơn

### 5. **Handle Token Expiration**
```java
if (response.code() == 401) {
    // Token expired
    sessionManager.logout();
    navigateToLogin();
}
```

---

## 🐛 Troubleshooting

### Lỗi 1: "403 Forbidden"
**Nguyên nhân**: Spring Security đang block requests
**Giải quyết**: 
- Kiểm tra SecurityConfig đã permit public endpoints
- Verify CORS configuration

### Lỗi 2: "401 Unauthorized" khi có token
**Nguyên nhân**: Token invalid hoặc expired
**Giải quyết**:
- Check token format: `Bearer <token>`
- Verify jwt.secret khớp giữa generate và validate
- Check token expiration time

### Lỗi 3: "Cannot set user authentication"
**Nguyên nhân**: JwtAuthenticationFilter không hoạt động
**Giải quyết**:
- Verify @Component annotation trên JwtAuthenticationFilter
- Check filter đã được add vào SecurityFilterChain

### Lỗi 4: CORS Error trên Android
**Nguyên nhân**: CORS chưa được configure đúng
**Giải quyết**:
- Check corsConfigurationSource() trong SecurityConfig
- Verify allowedOrigins = "*"

---

## 📊 So Sánh Session vs JWT

| Feature | Session-based | JWT-based |
|---------|--------------|-----------|
| State | Stateful (server lưu session) | Stateless (không lưu gì) |
| Scalability | Khó scale horizontal | Dễ scale |
| Performance | Cần query DB/Redis | Không cần query |
| Mobile-friendly | Không tốt lắm | Rất tốt |
| Cross-domain | Khó | Dễ |
| Size | Nhỏ (cookie) | Lớn hơn (token) |

---

## 📚 Tài Liệu Tham Khảo

- [JWT.io](https://jwt.io/) - JWT specification
- [JJWT Documentation](https://github.com/jwtk/jjwt) - Java JWT library
- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)

---

## 🎯 Checklist Triển Khai

### Backend
- [x] Add JWT dependencies vào pom.xml
- [x] Tạo JwtUtil class
- [x] Tạo JwtAuthenticationFilter
- [x] Tạo SecurityConfig
- [x] Update UserController với JWT
- [x] Add JWT config vào application.properties
- [ ] Test tất cả endpoints với Postman
- [ ] Deploy lên server

### Android
- [ ] Update ApiService với POST login
- [ ] Tạo LoginRequest/LoginResponse DTOs
- [ ] Update SessionManager lưu JWT token
- [ ] Update Login/Register Activities
- [ ] Thêm Authorization header cho protected requests
- [ ] Handle 401 errors (token expired)
- [ ] Test toàn bộ flow

### Security
- [ ] Đổi jwt.secret thành random string
- [ ] Setup HTTPS cho production
- [ ] Implement token refresh mechanism (optional)
- [ ] Add rate limiting (optional)
- [ ] Setup monitoring và logging

---

## 📝 Notes

### Token Structure
Một JWT token gồm 3 phần (ngăn cách bởi `.`):
```
Header.Payload.Signature

eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.  ← Header
eyJ1c2VySWQiOjEsInJvbGUiOiJVU0VSIn0.    ← Payload (claims)
SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV    ← Signature
```

Decode token tại [jwt.io](https://jwt.io/) để xem nội dung.

### Token Claims
```json
{
  "userId": 1,
  "role": "USER",
  "sub": "test123@gmail.com",  ← Subject (email)
  "iat": 1709989600,            ← Issued At
  "exp": 1710076000             ← Expiration
}
```

---

## 🎉 Hoàn Tất!

Hệ thống JWT authentication đã được triển khai thành công. Giờ bạn có thể:

1. ✅ Login và nhận JWT token
2. ✅ Register và tự động nhận token
3. ✅ Truy cập protected endpoints với token
4. ✅ Phân quyền USER/ADMIN
5. ✅ Stateless authentication cho mobile app

**Next Steps:**
- Test kỹ trên Postman
- Update Android app để tích hợp JWT
- Deploy lên production server
- Monitor logs và performance

---

**📧 Contact**: Có vấn đề gì liên hệ dev team!
**🔄 Version**: 1.0.0
**📅 Updated**: March 9, 2026
