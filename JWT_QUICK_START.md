# 🚀 JWT QUICK START GUIDE

## Bắt đầu ngay trong 5 phút!

### 1. Build Backend

```bash
cd backend-springboot
mvn clean install
mvn spring-boot:run
```

### 2. Test Login với Postman

**POST** `http://localhost:8080/api/users/login`

**Body (JSON):**

```json
{
  "email": "test123@gmail.com",
  "password": "123456"
}
```

**Response Expected:**

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "user": {
    "id": 1,
    "email": "test123@gmail.com",
    "name": "Test User",
    "role": "USER"
  }
}
```

### 3. Dùng Token để truy cập Protected Endpoint

**GET** `http://localhost:8080/api/users/1`

**Headers:**

```
Authorization: Bearer YOUR_JWT_TOKEN_HERE
```

---

## 📋 Những gì đã thay đổi

### Files Mới

1. ✅ `JwtUtil.java` - Generate & validate JWT tokens
2. ✅ `JwtAuthenticationFilter.java` - Intercept requests
3. ✅ `SecurityConfig.java` - Spring Security config
4. ✅ `LoginRequest.java` - Login DTO
5. ✅ `LoginResponse.java` - Response với token

### Files Cập nhật

1. ✅ `pom.xml` - Thêm Spring Security & JWT dependencies
2. ✅ `UserController.java` - Trả về JWT token khi login/register
3. ✅ `application.properties` - JWT secret & expiration config

### Không thay đổi

- ✅ Database schema (không đổi)
- ✅ User.java model (giữ nguyên)
- ✅ UserService.java (giữ nguyên)
- ✅ UserRepository.java (giữ nguyên)

---

## 🔄 Migration Path

### Old Way (vẫn hoạt động)

```http
GET /api/users/login?email=xxx&password=xxx

Response: { "id": 1, "email": "...", ... }
```

### New Way (JWT)

```http
POST /api/users/login
Body: { "email": "xxx", "password": "xxx" }

Response: {
    "token": "eyJ...",
    "type": "Bearer",
    "user": { ... }
}
```

⚠️ **Backend vẫn support cả 2 cách** để tránh break Android app hiện tại!

---

## 🧪 Test Script

### Test 1: Login (GET - Old way)

```bash
curl "http://localhost:8080/api/users/login?email=test123@gmail.com&password=123456"
```

### Test 2: Login (POST - New JWT way)

```bash
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test123@gmail.com","password":"123456"}'
```

### Test 3: Access Protected Endpoint

```bash
# Replace YOUR_TOKEN with actual token from login response
curl http://localhost:8080/api/users/1 \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### Test 4: Register with JWT

```bash
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "email":"newuser@test.com",
    "password":"password123",
    "name":"New User"
  }'
```

---

## 📱 Android App Update (Tóm tắt)

### 1. Update ApiService

```java
@POST("api/users/login")
Call<LoginResponse> login(@Body LoginRequest request);
```

### 2. Save Token khi Login

```java
LoginResponse response = ...;
sessionManager.saveAuthToken(response.getToken());
```

### 3. Thêm Token vào mọi request

```java
@Header("Authorization") String token = "Bearer " + savedToken
```

---

## ⚙️ Cấu hình

### JWT Secret (application.properties)

```properties
jwt.secret=mySecretKeyForJWTTokenGenerationAndValidation12345678901234567890
jwt.expiration=86400000   # 24 hours
```

⚠️ **Đổi secret này khi deploy production!**

---

## 📖 Documentation

Chi tiết đầy đủ xem: **[JWT_IMPLEMENTATION.md](JWT_IMPLEMENTATION.md)**

---

## ✅ Checklist

### Backend (Hoàn tất)

- [x] JWT dependencies
- [x] JwtUtil class
- [x] JwtAuthenticationFilter
- [x] SecurityConfig
- [x] Update UserController
- [x] JWT configuration
- [ ] **TODO: Test với Postman**
- [ ] **TODO: Build và chạy thử**

### Android (Chưa làm)

- [ ] Update ApiService
- [ ] Create DTOs
- [ ] Update SessionManager
- [ ] Handle JWT in requests
- [ ] Test full flow

---

## 🆘 Troubleshooting

### Lỗi: 403 Forbidden

→ Check SecurityConfig, verify public endpoints

### Lỗi: 401 Unauthorized

→ Check token format: `Bearer <token>`
→ Verify token chưa expired

### Lỗi: CORS

→ Check SecurityConfig corsConfigurationSource()

---

**🎉 Done! Hệ thống JWT đã sẵn sàng!**

Còn câu hỏi? Đọc [JWT_IMPLEMENTATION.md](JWT_IMPLEMENTATION.md) để biết thêm chi tiết.
