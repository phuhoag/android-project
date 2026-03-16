# ✅ CHECKLIST - SETUP HỆ THỐNG ĐĂNG NHẬP

Sử dụng checklist này để đảm bảo bạn đã setup đầy đủ và đúng cách.

---

## 🔧 PHẦN 1: SPRING BOOT BACKEND

### Cài Đặt & Cấu Hình

- [ ] **Java 17+** đã được cài đặt
  - Kiểm tra: `java -version`
  - Expected: `java version "17.x.x"` hoặc cao hơn

- [ ] **Maven** đã được cài hoặc dùng Maven wrapper
  - Kiểm tra: `mvn -version`

- [ ] **MySQL** đang chạy
  - Windows: `net start MySQL80`
  - XAMPP: Start MySQL module

- [ ] **Database** `springmvc_ecommerce` đã tồn tại
  - Kiểm tra: `mysql -u root -p` → `SHOW DATABASES;`

- [ ] **application.properties** đã cấu hình đúng
  - Database URL: `jdbc:mysql://localhost:3306/springmvc_ecommerce`
  - Username: `root`
  - Password: (điền password MySQL của bạn)

### Build & Run

- [ ] Build project thành công

  ```bash
  cd backend-springboot
  mvn clean install
  ```

- [ ] Chạy Spring Boot thành công
  ```bash
  mvn spring-boot:run
  ```
- [ ] Thấy message khởi động:
  ```
  ✅ E-commerce Backend is running on http://localhost:8080
  ```

### Test Backend

- [ ] Test API với browser
  - URL: `http://localhost:8080/api/users`
  - Expected: JSON array of users

- [ ] Import **Postman Collection**
  - File: `Ecommerce-API.postman_collection.json`

- [ ] Test Login trong Postman
  - Request: GET `/api/users/login?email=test123@gmail.com&password=123456`
  - Expected: HTTP 200 với user object

- [ ] Test Register trong Postman
  - Request: POST `/api/users` với JSON body
  - Expected: HTTP 201 Created

- [ ] Verify password trong database đã được hash
  ```sql
  SELECT id, email, LEFT(password, 30) FROM users ORDER BY id DESC LIMIT 5;
  ```

  - Expected: Password bắt đầu bằng `$2a$10$`

---

## 📱 PHẦN 2: ANDROID APP

### Cấu Hình

- [ ] **Xác định địa chỉ IP** của máy tính
  - Windows: `ipconfig` → IPv4 Address
  - Mac/Linux: `ifconfig` hoặc `ip addr`

- [ ] **Cập nhật BASE_URL** trong Constants.java
  - File: `app/src/main/java/.../util/Constants.java`
  - Emulator: `http://10.0.2.2:8080/`
  - Device thật: `http://192.168.x.x:8080/` (IP máy tính)

- [ ] **Rebuild** Android project
  - Build → Clean Project
  - Build → Rebuild Project

### Network Setup

- [ ] **Cùng mạng WiFi** (cho device thật)
  - Android device và máy tính cùng WiFi

- [ ] **Firewall cho phép** port 8080
  - Windows: Tắt firewall tạm thời hoặc add exception
  - Mac: System Preferences → Security & Privacy

- [ ] **Ping test** từ Android (optional)
  ```bash
  adb shell
  ping 192.168.x.x
  ```

### Build & Install

- [ ] Build APK thành công
  - Build → Build Bundle(s) / APK(s) → Build APK(s)

- [ ] Install app trên device/emulator
  - Run app từ Android Studio
  - Hoặc: `adb install app-debug.apk`

---

## 🧪 PHẦN 3: TEST TOÀN BỘ HỆ THỐNG

### Test 1: Đăng Nhập với User Có Sẵn

- [ ] Mở Android app
- [ ] Nhập email: `test123@gmail.com`
- [ ] Nhập password: `123456`
- [ ] Click "Login"
- [ ] **Expected:**
  - Toast message: "Welcome back, ..."
  - Chuyển đến HomeActivity
  - Không có lỗi

### Test 2: Đăng Nhập Sai Password

- [ ] Nhập email đúng
- [ ] Nhập password sai: `wrongpass`
- [ ] Click "Login"
- [ ] **Expected:**
  - Toast error: "Invalid email or password"
  - Vẫn ở màn hình Login

### Test 3: Đăng Ký Tài Khoản Mới

- [ ] Click "Don't have account? Register"
- [ ] Nhập thông tin:
  - Name: `Test User 2026`
  - Email: `testuser2026@gmail.com`
  - Phone: `0123456789`
  - Password: `123456`
  - Confirm Password: `123456`
- [ ] Click "Register"
- [ ] **Expected:**
  - Toast: "Registration successful!"
  - Chuyển về màn hình Login

### Test 4: Đăng Nhập với Tài Khoản Mới

- [ ] Nhập email vừa đăng ký
- [ ] Nhập password
- [ ] Click "Login"
- [ ] **Expected:**
  - Đăng nhập thành công
  - Chuyển đến HomeActivity

### Test 5: Kiểm Tra Database

- [ ] Mở phpMyAdmin hoặc MySQL Workbench
- [ ] Navigate đến database `springmvc_ecommerce`
- [ ] Query:
  ```sql
  SELECT * FROM users ORDER BY id DESC LIMIT 5;
  ```
- [ ] **Verify:**
  - User mới đã được tạo
  - Password đã được hash (bắt đầu bằng `$2a$10$`)
  - created_at có timestamp

### Test 6: Session Management

- [ ] Đăng nhập thành công
- [ ] **Tắt app hoàn toàn** (swipe close)
- [ ] Mở lại app
- [ ] **Expected:**
  - Tự động chuyển đến HomeActivity (đã login)
  - KHÔNG phải login lại

### Test 7: Đăng Xuất

- [ ] Trong app, tìm nút Logout (nếu có)
- [ ] Click Logout
- [ ] **Expected:**
  - Chuyển về màn hình Login
  - Session đã clear

### Test 8: Duplicate Email

- [ ] Thử đăng ký với email đã tồn tại
- [ ] **Expected:**
  - Toast error: "Email already exists"
  - Không tạo user trùng

---

## 📊 PHẦN 4: KIỂM TRA CHI TIẾT

### Logs & Debugging

- [ ] **Spring Boot logs** không có error
  - Check console output
  - Look for exceptions

- [ ] **Android Logcat** không có error
  - Filter: Tag = "Login", "Register", "UserRepository"
  - Check network calls

- [ ] **Database queries** chạy đúng
  - No SQL syntax errors
  - Password hashing works

### Security Checks

- [ ] Password **KHÔNG BAO GIỜ** xuất hiện trong:
  - [ ] API response JSON
  - [ ] Spring Boot logs
  - [ ] Android Logcat
  - [ ] Network inspector

- [ ] Password trong DB:
  - [ ] Luôn là hash (60 chars)
  - [ ] Bắt đầu bằng `$2a$` hoặc `$2b$`
  - [ ] Không phải plain text

### Performance

- [ ] Login response time < 2 giây
- [ ] Register response time < 2 giây
- [ ] API không timeout
- [ ] App không crash

---

## ⚠️ COMMON ISSUES CHECKLIST

Nếu gặp vấn đề, check:

### Backend Issues

- [ ] MySQL đang chạy?
- [ ] Database tồn tại?
- [ ] application.properties đúng?
- [ ] Port 8080 không bị chiếm?
- [ ] Dependencies đã download hết? (`mvn clean install`)

### Android Issues

- [ ] BASE_URL đúng IP?
- [ ] Đã rebuild project?
- [ ] Cùng WiFi network?
- [ ] Firewall tắt?
- [ ] Internet permission trong AndroidManifest.xml?

### Network Issues

- [ ] Ping được IP từ Android?
- [ ] Firewall không block port 8080?
- [ ] Router không block internal requests?
- [ ] VPN tắt?

---

## ✅ HOÀN TẤT

Nếu tất cả checkboxes đều ✅, hệ thống đã sẵn sàng sử dụng!

### Next Steps:

1. [ ] Deploy lên production server
2. [ ] Implement JWT tokens
3. [ ] Add password reset feature
4. [ ] Add email verification
5. [ ] Implement social login
6. [ ] Add profile edit functionality
7. [ ] Create admin panel

---

## 📝 NOTES

Ghi chú các vấn đề gặp phải và cách giải quyết:

```
Date: _________
Issue: _____________________________________________
Solution: __________________________________________

Date: _________
Issue: _____________________________________________
Solution: __________________________________________
```

---

**Checklist Version:** 1.0
**Last Updated:** March 4, 2026
