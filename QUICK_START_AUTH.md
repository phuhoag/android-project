# 🚀 QUICK START - 5 PHÚT SETUP ĐĂNG NHẬP

Hướng dẫn nhanh để có hệ thống đăng nhập hoạt động trong 5 phút!

---

## ⚡ SETUP CỰC NHANH

### 1️⃣ Start Spring Boot Backend (2 phút)

```bash
# Mở Terminal/CMD, di chuyển vào thư mục backend
cd d:\ecommecerproject\backend-springboot

# Chạy server (Maven tự động download dependencies lần đầu)
mvn spring-boot:run
```

**Chờ thấy message:**

```
✅ E-commerce Backend is running on http://localhost:8080
```

### 2️⃣ Cấu Hình Android App (1 phút)

**Mở file:** `Constants.java`

```
app/src/main/java/com/example/ecommecer_project/util/Constants.java
```

**Sửa BASE_URL:**

```java
// Nếu dùng Android Emulator
public static final String BASE_URL = "http://10.0.2.2:8080/";

// Nếu dùng Device thật (điện thoại)
// Lấy IP bằng lệnh: ipconfig (Windows) hoặc ifconfig (Mac/Linux)
// public static final String BASE_URL = "http://192.168.1.100:8080/";
```

### 3️⃣ Rebuild & Run (2 phút)

**Trong Android Studio:**

1. **Build → Rebuild Project** (chờ 30s)
2. **Run → Run 'app'** (chờ build xong)
3. App sẽ mở trên emulator/device

### 4️⃣ Test Đăng Nhập (30 giây)

**Mở app, nhập:**

- Email: `test123@gmail.com`
- Password: `123456`
- Click **Login**

**✅ Xong! Bạn đã đăng nhập thành công!**

---

## 🔧 NẾU GẶP LỖI

### Lỗi: "Cannot connect to server"

**Giải pháp nhanh:**

1. **Check Spring Boot đã chạy chưa?**
   - Mở browser: `http://localhost:8080/api/users`
   - Phải thấy JSON data

2. **Tắt Firewall tạm thời**
   - Windows: Control Panel → Firewall → Turn off

3. **Rebuild Android app**
   - Build → Clean Project
   - Build → Rebuild Project

### Lỗi: "MySQL not found"

**Giải pháp:**

1. **Start MySQL:**

   ```bash
   # Windows
   net start MySQL80

   # XAMPP: Start MySQL module
   ```

2. **Kiểm tra database tồn tại:**
   ```sql
   mysql -u root -p
   SHOW DATABASES LIKE 'springmvc_ecommerce';
   ```

### Lỗi: "Invalid email or password"

**Giải pháp:**

**Đăng ký tài khoản mới:**

1. Mở app → Click "Register"
2. Nhập thông tin mới
3. Click "Register"
4. Quay lại Login và đăng nhập

---

## 📱 TEST API BẰNG POSTMAN

### Import Collection (10 giây)

1. Mở Postman
2. File → Import
3. Chọn file: `backend-springboot/Ecommerce-API.postman_collection.json`
4. Click collection "E-commerce Authentication API"

### Test Login

1. Click request "Login - Success"
2. Click **Send**
3. Thấy JSON response với user info = Thành công!

---

## 🎯 FLOW HOẠT ĐỘNG

```
┌─────────────┐        ┌──────────────┐        ┌──────────┐
│   Android   │  HTTP  │ Spring Boot  │  SQL   │  MySQL   │
│     App     │ ────►  │   Backend    │ ────►  │ Database │
│             │ ◄────  │              │ ◄────  │          │
└─────────────┘        └──────────────┘        └──────────┘
    │                         │                      │
    │ 1. POST /login         │                      │
    ├────────────────────────►                      │
    │                         │ 2. Query user       │
    │                         ├─────────────────────►
    │                         │ 3. Hash in DB       │
    │                         ◄─────────────────────┤
    │                         │ 4. BCrypt compare   │
    │ 5. User JSON           │                      │
    ◄────────────────────────┤                      │
    │ 6. Save session        │                      │
    │ 7. Navigate Home       │                      │
```

---

## 📚 TÀI LIỆU CHI TIẾT

Sau khi chạy được, đọc thêm:

1. **[AUTHENTICATION_SETUP_GUIDE.md](AUTHENTICATION_SETUP_GUIDE.md)**
   - Hướng dẫn chi tiết từng bước
   - Giải thích cách hoạt động
   - Troubleshooting đầy đủ

2. **[SETUP_CHECKLIST.md](SETUP_CHECKLIST.md)**
   - Checklist hoàn chỉnh
   - Verify từng bước
   - Test cases

3. **[backend-springboot/README.md](backend-springboot/README.md)**
   - Cấu trúc backend
   - API documentation
   - Security details

---

## 🎉 ĐÃ XONG!

Bây giờ bạn có:

✅ Spring Boot backend với BCrypt encryption
✅ Android app với Login/Register
✅ Session management
✅ Database synchronization
✅ API documentation
✅ Test scripts

### Next Steps:

1. ⭐ Test đăng ký user mới
2. ⭐ Kiểm tra database
3. ⭐ Test logout và login lại
4. ⭐ Deploy lên production

---

## 📞 Cần Trợ Giúp?

Check các files:

- 📄 **AUTHENTICATION_SETUP_GUIDE.md** - Hướng dẫn đầy đủ
- ✅ **SETUP_CHECKLIST.md** - Checklist từng bước
- 🔧 **backend-springboot/README.md** - Backend docs
- 📊 **test-queries.sql** - SQL test scripts
- 📮 **Ecommerce-API.postman_collection.json** - Postman tests

**Happy Coding! 🚀**
