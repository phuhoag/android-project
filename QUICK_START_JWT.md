# ⚡ QUICK START - JWT Authentication

## 🎯 Mục tiêu

Đồng bộ authentication JWT giữa Spring Boot backend và Android app để cả web và mobile đều có thể đăng nhập cùng database.

---

## 📦 Dự án

### Backend: `D:\spring-mvc\DemoApplication`

- Spring Boot 4.0.1
- JWT với jjwt 0.12.3
- Port: 8080

### Android: `D:\ecommecerproject`

- Retrofit 2.9.0
- Connect: `http://192.168.56.1:8080/`

---

## 🚀 BƯỚC 1: RUN BACKEND

```bash
cd D:\spring-mvc\DemoApplication
./gradlew bootRun
```

✅ Backend chạy tại: `http://localhost:8080`

---

## 🧪 BƯỚC 2: TEST API

### Test Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"admin@gmail.com\",\"password\":\"admin123\"}"
```

**Response:**

```json
{
  "accessToken": "eyJhbGciOiJIUzI...",
  "refreshToken": "eyJhbGciOiJIUzI...",
  "tokenType": "Bearer",
  "expiresIn": 86400000,
  "email": "admin@gmail.com",
  "role": "ADMIN"
}
```

### Test Get Current User

```bash
curl -X GET http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

---

## 📱 BƯỚC 3: SETUP ANDROID

### 3.1. Tạo Application class

**File:** `app/src/main/java/.../EcommerceApplication.java`

```java
package com.example.ecommecer_project;

import android.app.Application;
import com.example.ecommecer_project.data.api.RetrofitClient;

public class EcommerceApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Initialize RetrofitClient for JWT
        RetrofitClient.init(this);
    }
}
```

### 3.2. Update AndroidManifest.xml

```xml
<application
    android:name=".EcommerceApplication"
    android:allowBackup="true"
    ...>
```

### 3.3. Update LoginActivity

**Tìm file LoginActivity/LoginPresenter và update:**

```java
// Old (GET request)
apiService.login(email, password).enqueue(callback);

// New (JWT POST request)
LoginRequest request = new LoginRequest(email, password);
RetrofitClient.getInstance()
    .getApiService()
    .loginJwt(request)
    .enqueue(new Callback<AuthResponse>() {
        @Override
        public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
            if (response.isSuccessful() && response.body() != null) {
                AuthResponse auth = response.body();

                // Save JWT tokens
                SessionManager session = SessionManager.getInstance(context);
                session.saveJwtTokens(auth.getAccessToken(), auth.getRefreshToken());
                session.saveUserRole(auth.getRole());

                // Create login session
                User user = new User();
                user.setEmail(auth.getEmail());
                session.createLoginSession(user);

                // Success - Navigate to main
            }
        }

        @Override
        public void onFailure(Call<AuthResponse> call, Throwable t) {
            // Handle error
        }
    });
```

---

## ✅ BƯỚC 4: TEST ANDROID APP

1. **Build project:** Build → Rebuild Project
2. **Run app** trên device/emulator
3. **Login:**
   - Email: `admin@gmail.com`
   - Password: `admin123`
4. **Check Logcat:**
   ```
   Response: {"accessToken":"eyJ...","refreshToken":"eyJ..."}
   ```
5. **Navigate** đến Products/Categories
6. **Check Logcat** xem API calls có header:
   ```
   Authorization: Bearer eyJhbGciOiJIUzI1NiIs...
   ```

---

## 🎯 KẾT QUẢ

### ✅ Backend (Web)

- Form login vẫn hoạt động bình thường
- Session-based authentication
- URL: `http://localhost:8080/login`

### ✅ Android App

- JWT authentication
- Tự động thêm token vào header
- Access token: 24h, Refresh token: 7 days

### ✅ Đồng bộ

- Cùng database
- Cùng user table
- Web + App hoạt động song song

---

## 🐛 TROUBLESHOOTING

### Backend không chạy

```bash
# Kill port 8080
./kill-port-8080.bat

# Run lại
./gradlew bootRun
```

### Android không connect

1. Check `Constants.BASE_URL`:
   - Emulator: `http://10.0.2.2:8080/`
   - Device: `http://192.168.56.1:8080/`
2. Ping từ device: `ping 192.168.56.1`
3. Backend logs: Xem có request từ app không

### 401 Unauthorized

- Token hết hạn → Implement refresh token
- Token sai → Login lại

---

## 📚 CHI TIẾT HƠN

- Backend: `JWT_API_GUIDE.md` (trong Spring Boot project)
- Android: `ANDROID_JWT_SYNC_GUIDE.md` (trong Android project)
- Tổng quan: `JWT_WEB_APP_SYNC_COMPLETE.md`

---

**Done! 🎉** JWT authentication đã sẵn sàng cho cả web và app.
