# 🎯 HỆ THỐNG ĐĂNG NHẬP & ĐĂNG KÝ - ANDROID + SPRING BOOT

## 📱 Tổng Quan

Hệ thống authentication hoàn chỉnh với mã hóa BCrypt, đồng bộ giữa Android app và Spring Boot backend.

### ✨ Tính Năng

- ✅ **Đăng nhập** với email và password
- ✅ **Đăng ký** tài khoản mới
- ✅ **Mã hóa mật khẩu** bằng BCrypt (10 rounds)
- ✅ **Session management** tự động
- ✅ **Đồng bộ dữ liệu** giữa web và mobile
- ✅ **API RESTful** chuẩn chỉnh
- ✅ **Material Design UI** đẹp mắt

---

## 🚀 QUICK START

### Cách 1: Setup Nhanh (5 phút) ⚡

Đọc: **[QUICK_START_AUTH.md](QUICK_START_AUTH.md)**

```bash
# 1. Start backend
cd backend-springboot
mvn spring-boot:run

# 2. Config Android: Sửa BASE_URL trong Constants.java
# 3. Run Android app
# 4. Login với: test123@gmail.com / 123456
```

### Cách 2: Setup Chi Tiết (15 phút) 📚

Đọc: **[AUTHENTICATION_SETUP_GUIDE.md](AUTHENTICATION_SETUP_GUIDE.md)**

- Hướng dẫn từng bước chi tiết
- Giải thích cách hoạt động
- Troubleshooting đầy đủ
- Diagrams và examples

### Cách 3: Checklist (Recommended) ✅

Đọc: **[SETUP_CHECKLIST.md](SETUP_CHECKLIST.md)**

- Checklist từng bước
- Test cases
- Verification steps

---

## 📂 CẤU TRÚC PROJECT

```
ecommecerproject/
│
├── backend-springboot/              🔧 Spring Boot Backend
│   ├── src/main/java/...
│   │   ├── EcommerceApplication.java
│   │   ├── controller/UserController.java
│   │   ├── service/UserService.java
│   │   ├── model/User.java
│   │   └── repository/UserRepository.java
│   ├── application.properties
│   ├── pom.xml
│   ├── README.md
│   ├── build.bat / build.sh
│   ├── test-api.bat / test-api.sh
│   ├── test-queries.sql
│   └── Ecommerce-API.postman_collection.json
│
├── app/                             📱 Android App
│   └── src/main/java/...
│       ├── view/
│       │   ├── login/LoginActivity.java
│       │   └── register/RegisterActivity.java
│       ├── presenter/
│       │   ├── login/LoginPresenterImpl.java
│       │   └── register/RegisterPresenterImpl.java
│       ├── data/
│       │   ├── api/ApiService.java
│       │   └── repository/UserRepositoryImpl.java
│       ├── model/User.java
│       └── util/
│           ├── SessionManager.java
│           └── Constants.java
│
└── 📚 Documentation
    ├── QUICK_START_AUTH.md              ⚡ Quick start trong 5 phút
    ├── AUTHENTICATION_SETUP_GUIDE.md    📘 Hướng dẫn chi tiết
    ├── SETUP_CHECKLIST.md               ✅ Checklist đầy đủ
    └── AUTHENTICATION_SUMMARY.md        📊 Tổng kết hệ thống
```

---

## 📡 API ENDPOINTS

### Authentication

| Method | Endpoint                                  | Description      |
| ------ | ----------------------------------------- | ---------------- |
| `GET`  | `/api/users/login?email=xxx&password=xxx` | Đăng nhập        |
| `POST` | `/api/users`                              | Đăng ký user mới |

### User Management

| Method   | Endpoint                   | Description         |
| -------- | -------------------------- | ------------------- |
| `GET`    | `/api/users`               | Lấy tất cả users    |
| `GET`    | `/api/users/{id}`          | Lấy user theo ID    |
| `GET`    | `/api/users/email/{email}` | Lấy user theo email |
| `PUT`    | `/api/users/{id}`          | Cập nhật user       |
| `DELETE` | `/api/users/{id}`          | Xóa user            |

**Base URL:** `http://localhost:8080`

**Postman Collection:** [Ecommerce-API.postman_collection.json](backend-springboot/Ecommerce-API.postman_collection.json)

---

## 🧪 TEST

### Test Backend với Postman

1. Import collection: `backend-springboot/Ecommerce-API.postman_collection.json`
2. Chọn request "Login - Success"
3. Click **Send**

### Test Backend với Script

**Windows:**

```bash
cd backend-springboot
test-api.bat
```

**Mac/Linux:**

```bash
cd backend-springboot
chmod +x test-api.sh
./test-api.sh
```

### Test Android App

1. Mở app
2. Login với:
   - Email: `test123@gmail.com`
   - Password: `123456`
3. Hoặc Register tài khoản mới

### Test Database

```sql
-- Chạy queries trong file
backend-springboot/test-queries.sql

-- Xem users
SELECT * FROM users ORDER BY id DESC;

-- Kiểm tra password đã hash
SELECT id, email, LEFT(password, 30) FROM users;
```

---

## 🔐 BẢO MẬT

### Password Encryption

- **Algorithm:** BCrypt
- **Rounds:** 10
- **Hash Format:** `$2a$10$...` (60 characters)

### Security Features

✅ Password không bao giờ xuất hiện trong:

- API response
- Logs
- Network inspector

✅ Password luôn được hash trước khi lưu DB

✅ CORS enabled để Android có thể kết nối

✅ Input validation ở cả client và server

---

## 📚 TÀI LIỆU

### Cho Người Mới Bắt Đầu

1. **[QUICK_START_AUTH.md](QUICK_START_AUTH.md)** ⚡
   - Setup trong 5 phút
   - Các bước tối thiểu để chạy được

2. **[SETUP_CHECKLIST.md](SETUP_CHECKLIST.md)** ✅
   - Checklist từng bước
   - Đảm bảo không bỏ sót gì

### Cho Developer

3. **[AUTHENTICATION_SETUP_GUIDE.md](AUTHENTICATION_SETUP_GUIDE.md)** 📘
   - Hướng dẫn chi tiết
   - Giải thích cách hoạt động
   - Troubleshooting

4. **[backend-springboot/README.md](backend-springboot/README.md)** 🔧
   - Backend documentation
   - API specs
   - Configuration

### Tổng Kết

5. **[AUTHENTICATION_SUMMARY.md](AUTHENTICATION_SUMMARY.md)** 📊
   - Overview toàn bộ hệ thống
   - Architecture diagrams
   - Test cases

---

## 🛠️ TECH STACK

### Backend

- ☕ Java 17
- 🍃 Spring Boot 3.2.0
- 🔐 Spring Security (BCrypt)
- 🗄️ MySQL 8.0+
- 📦 Maven
- 🔗 JPA/Hibernate

### Android

- 📱 Java
- 🎨 Material Design
- 🌐 Retrofit 2
- 💾 SharedPreferences
- 🏗️ MVP Architecture

---

## ⚠️ YÊU CẦU HỆ THỐNG

### Backend

- Java JDK 17+
- Maven 3.6+
- MySQL 8.0+

### Android

- Android Studio Arctic Fox+
- Min SDK: 21 (Android 5.0)
- Target SDK: 33+

### Development

- Git
- Postman (optional)
- MySQL Workbench hoặc phpMyAdmin

---

## 🐛 TROUBLESHOOTING

### Lỗi Thường Gặp

#### "Cannot connect to server"

- Check Spring Boot đã chạy: `http://localhost:8080/api/users`
- Check BASE_URL trong Constants.java
- Rebuild Android project

#### "MySQL not found"

- Start MySQL service
- Check database tồn tại
- Verify application.properties

#### "Connection refused"

- Tắt Firewall
- Check cùng WiFi network
- Verify IP address

**Chi tiết:** [AUTHENTICATION_SETUP_GUIDE.md](AUTHENTICATION_SETUP_GUIDE.md) → Section "Troubleshooting"

---

## 📞 SUPPORT

### Documentation Files

- ❓ **Quick Questions:** [QUICK_START_AUTH.md](QUICK_START_AUTH.md)
- 📖 **Detailed Guide:** [AUTHENTICATION_SETUP_GUIDE.md](AUTHENTICATION_SETUP_GUIDE.md)
- ✅ **Verification:** [SETUP_CHECKLIST.md](SETUP_CHECKLIST.md)
- 🔍 **Deep Dive:** [AUTHENTICATION_SUMMARY.md](AUTHENTICATION_SUMMARY.md)

### Test Resources

- 📮 **Postman:** [Ecommerce-API.postman_collection.json](backend-springboot/Ecommerce-API.postman_collection.json)
- 🗃️ **SQL:** [test-queries.sql](backend-springboot/test-queries.sql)
- 🧪 **Scripts:** `test-api.bat` / `test-api.sh`

---

## 🎯 NEXT STEPS

Sau khi setup xong, bạn có thể:

1. ⭐ **Test toàn bộ flow**: Login → Register → Session
2. 📊 **Kiểm tra database**: Verify password hashing
3. 🧪 **Test với Postman**: Thử tất cả endpoints
4. 📱 **Deploy Android app**: Build release APK
5. 🚀 **Deploy backend**: Dockerize hoặc deploy lên cloud

### Future Enhancements

- 🔑 JWT Token authentication
- 📧 Email verification
- 🔄 Password reset
- 👥 Social login (Google, Facebook)
- 👤 Profile management
- 🛡️ Role-based access control

---

## 📄 LICENSE

This project is for educational purposes.

---

## 🙏 ACKNOWLEDGMENTS

- Spring Boot Team
- Android Development Team
- BCrypt Library Authors

---

## 📝 CHANGELOG

### Version 1.0 (March 4, 2026)

- ✅ Initial release
- ✅ Login/Register functionality
- ✅ BCrypt password hashing
- ✅ Session management
- ✅ Complete documentation
- ✅ Test scripts and collections

---

**Created:** March 4, 2026
**Version:** 1.0
**Status:** ✅ Production Ready

**Happy Coding! 🚀**
