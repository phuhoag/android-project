# 🎯 HƯỚNG DẪN HOÀN CHỈNH - HỆ THỐNG ĐĂNG NHẬP & ĐĂNG KÝ

## 📱 Android App + 🔧 Spring Boot Backend với Mã Hóa BCrypt

---

## 📚 MỤC LỤC

1. [Tổng Quan Hệ Thống](#tổng-quan-hệ-thống)
2. [Cài Đặt Spring Boot Backend](#cài-đặt-spring-boot-backend)
3. [Cấu Hình Database](#cấu-hình-database)
4. [Chạy Spring Boot Server](#chạy-spring-boot-server)
5. [Cấu Hình Android App](#cấu-hình-android-app)
6. [Test Hệ Thống](#test-hệ-thống)
7. [Troubleshooting](#troubleshooting)

---

## 🎯 TỔNG QUAN HỆ THỐNG

### Kiến Trúc:

```
┌─────────────────────┐         ┌──────────────────────┐
│   Android App       │ ◄─────► │  Spring Boot API     │
│  (Mobile Client)    │  HTTP   │  (Backend Server)    │
│                     │         │                      │
│  - LoginActivity    │         │  - UserController    │
│  - RegisterActivity │         │  - UserService       │
│  - SessionManager   │         │  - BCrypt Encoder    │
└─────────────────────┘         └──────────────────────┘
                                          │
                                          ▼
                                 ┌─────────────────┐
                                 │  MySQL Database │
                                 │  springmvc_     │
                                 │  ecommerce      │
                                 └─────────────────┘
```

### Tính Năng:

✅ **Đăng nhập**: Email + Password (mã hóa BCrypt)
✅ **Đăng ký**: Tạo tài khoản mới với mã hóa password
✅ **Session Management**: Lưu thông tin user sau khi đăng nhập
✅ **Bảo mật**: BCrypt password hashing (10 rounds)
✅ **API RESTful**: Chuẩn REST với status codes đúng
✅ **CORS**: Enabled cho phép Android kết nối

---

## 🔧 CÀI ĐẶT SPRING BOOT BACKEND

### Bước 1: Yêu Cầu Hệ Thống

- ✅ Java JDK 17 hoặc cao hơn
- ✅ Maven 3.6+ (hoặc dùng Maven wrapper đi kèm)
- ✅ MySQL 8.0+ đang chạy
- ✅ IDE: IntelliJ IDEA, Eclipse, hoặc VS Code

### Bước 2: Kiểm Tra Java Version

```bash
java -version
```

Nếu chưa cài Java 17, download tại: https://adoptium.net/

### Bước 3: Tạo Project Structure

```
backend-springboot/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/example/ecommerce/
│       │       ├── EcommerceApplication.java
│       │       ├── controller/
│       │       │   └── UserController.java
│       │       ├── service/
│       │       │   └── UserService.java
│       │       ├── model/
│       │       │   └── User.java
│       │       └── repository/
│       │           └── UserRepository.java
│       └── resources/
│           └── application.properties
├── pom.xml
└── README.md
```

### Bước 4: Copy Files

Tất cả files đã được tạo trong thư mục `backend-springboot/`:

1. `EcommerceApplication.java` - Main application
2. `UserController.java` - REST API endpoints
3. `UserService.java` - Business logic + BCrypt
4. `User.java` - Entity model
5. `UserRepository.java` - Database interface
6. `application.properties` - Configuration
7. `pom.xml` - Dependencies

---

## 🗄️ CẤU HÌNH DATABASE

### Bước 1: Kiểm Tra MySQL

```bash
# Windows
net start MySQL80

# Mac/Linux
sudo service mysql start

# Hoặc dùng XAMPP
- Mở XAMPP Control Panel
- Start "MySQL"
```

### Bước 2: Tạo Database (nếu chưa có)

```sql
CREATE DATABASE IF NOT EXISTS springmvc_ecommerce;
USE springmvc_ecommerce;

-- Kiểm tra table users
SHOW TABLES LIKE 'users';

-- Xem structure
DESCRIBE users;
```

### Bước 3: Cấu Hình application.properties

Mở file: `backend-springboot/src/main/resources/application.properties`

```properties
# Cấu hình Database
spring.datasource.url=jdbc:mysql://localhost:3306/springmvc_ecommerce?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=        # ĐỂ TRỐNG nếu không có password
```

**Lưu ý:** Thay đổi `password` nếu MySQL của bạn có password

### Bước 4: Kiểm Tra Dữ Liệu Hiện Tại

```sql
-- Xem users hiện có
SELECT id, email, role, created_at FROM users;

-- Kiểm tra password đã được hash
SELECT id, email, LEFT(password, 20) as password_hash FROM users LIMIT 5;
```

Password đã hash sẽ có dạng: `$2a$10$EfpJfGF8pnr...`

---

## 🚀 CHẠY SPRING BOOT SERVER

### Cách 1: Dùng Maven (Recommended)

```bash
# Di chuyển vào thư mục backend
cd backend-springboot

# Build và chạy
mvn spring-boot:run
```

### Cách 2: Dùng Maven Wrapper (không cần cài Maven)

```bash
# Windows
mvnw.cmd spring-boot:run

# Mac/Linux
./mvnw spring-boot:run
```

### Cách 3: Build JAR và chạy

```bash
# Build
mvn clean package

# Chạy JAR
java -jar target/ecommerce-backend-1.0.0.jar
```

### Bước 2: Kiểm Tra Server Đã Chạy

Sau khi chạy, bạn sẽ thấy:

```
✅ E-commerce Backend is running on http://localhost:8080
✅ API Base URL: http://localhost:8080/api
✅ Login endpoint: GET /api/users/login?email=xxx&password=xxx
✅ Register endpoint: POST /api/users
```

### Bước 3: Test với Browser

Mở browser và truy cập:

```
http://localhost:8080/api/users
```

Nếu thấy danh sách users (JSON) = Thành công! 🎉

---

## 📱 CẤU HÌNH ANDROID APP

### Bước 1: Xác Định Địa Chỉ IP

**Nếu dùng Android Emulator:**

- Sử dụng IP đặc biệt: `10.0.2.2`

**Nếu dùng thiết bị thật (Physical Device):**

```bash
# Windows - mở CMD
ipconfig

# Tìm "IPv4 Address" của WiFi adapter
# Ví dụ: 192.168.1.100
```

```bash
# Mac/Linux
ifconfig | grep "inet "

# Hoặc
ip addr show
```

### Bước 2: Cập Nhật Constants.java

Mở file: `app/src/main/java/com/example/ecommecer_project/util/Constants.java`

**Cho Emulator:**

```java
public static final String BASE_URL = "http://10.0.2.2:8080/";
```

**Cho thiết bị thật:**

```java
public static final String BASE_URL = "http://192.168.1.100:8080/";
// Thay 192.168.1.100 bằng IP máy tính của bạn
```

### Bước 3: Rebuild Android Project

```
Build → Rebuild Project
```

Hoặc:

```
Build → Clean Project
Build → Rebuild Project
```

### Bước 4: Đảm Bảo Cùng Mạng WiFi

⚠️ **QUAN TRỌNG**: Android device và máy tính phải cùng mạng WiFi!

### Bước 5: Tắt Firewall (nếu cần)

**Windows:**

```
Control Panel → Windows Defender Firewall
→ Turn Windows Defender Firewall off (tạm thời)
```

Hoặc thêm rule cho port 8080:

```
Windows Defender Firewall → Advanced Settings
→ Inbound Rules → New Rule → Port → TCP 8080
```

---

## 🧪 TEST HỆ THỐNG

### Test 1: Test Backend với Postman

#### Test Login:

1. Mở Postman
2. Tạo request mới:
   - Method: **GET**
   - URL: `http://localhost:8080/api/users/login?email=test123@gmail.com&password=123456`
3. Click **Send**

**Kết quả mong đợi:**

```json
{
  "id": 14,
  "email": "test123@gmail.com",
  "name": "Test User",
  "role": "USER",
  "created_at": "2026-02-24T21:36:30",
  "password": null
}
```

#### Test Register:

1. Tạo request mới:
   - Method: **POST**
   - URL: `http://localhost:8080/api/users`
   - Headers:
     - Key: `Content-Type`
     - Value: `application/json`
   - Body (raw JSON):
   ```json
   {
     "email": "newuser2026@gmail.com",
     "password": "123456",
     "name": "New User",
     "phone": "0123456789",
     "role": "USER"
   }
   ```
2. Click **Send**

**Kết quả mong đợi:** Status 201 Created

### Test 2: Test với cURL

```bash
# Test Login
curl "http://localhost:8080/api/users/login?email=test123@gmail.com&password=123456"

# Test Register
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "email": "curluser@gmail.com",
    "password": "123456",
    "name": "cURL User"
  }'
```

### Test 3: Test từ Android App

1. **Build và Run app** trên emulator/device
2. Mở app, bạn sẽ thấy màn hình Login
3. Nhập thông tin:
   - Email: `test123@gmail.com`
   - Password: `123456`
4. Click **Login**

**Nếu thành công:**

- ✅ Hiển thị toast "Welcome back, Test User!"
- ✅ Chuyển đến HomeActivity
- ✅ Session được lưu (SharedPreferences)

5. Test **Register**:
   - Click "Don't have an account? Register"
   - Nhập thông tin mới
   - Click Register
   - Chuyển về Login screen

---

## 🐛 TROUBLESHOOTING

### ❌ Lỗi: "Cannot connect to server"

**Nguyên nhân:** Spring Boot chưa chạy hoặc URL sai

**Giải pháp:**

1. Kiểm tra Spring Boot đang chạy: `http://localhost:8080/api/users`
2. Kiểm tra BASE_URL trong Constants.java
3. Rebuild Android project

### ❌ Lỗi: "Connection refused"

**Nguyên nhân:** Firewall chặn port 8080

**Giải pháp:**

1. Tắt Firewall tạm thời
2. Hoặc thêm exception cho port 8080
3. Kiểm tra antivirus

### ❌ Lỗi: "Invalid email or password"

**Nguyên nhân:**

- Email không tồn tại trong database
- Password không khớp với hash trong database

**Giải pháp:**

1. Kiểm tra database:
   ```sql
   SELECT * FROM users WHERE email = 'test123@gmail.com';
   ```
2. Đăng ký tài khoản mới qua API
3. Hoặc dùng tài khoản có sẵn trong DB

### ❌ Lỗi: "Email already exists"

**Nguyên nhân:** Email đã được đăng ký

**Giải pháp:**

- Dùng email khác
- Hoặc login với email đó

### ❌ Lỗi: Network timeout

**Nguyên nhân:**

- Không cùng mạng WiFi
- IP sai

**Giải pháp:**

1. Kiểm tra cùng WiFi
2. Ping từ device:
   ```
   # Từ terminal Android (adb shell)
   ping 192.168.1.100
   ```
3. Thử các IP khác nhau

### ❌ Lỗi Database Connection

**Nguyên nhân:** MySQL chưa chạy hoặc config sai

**Giải pháp:**

1. Start MySQL
2. Check application.properties
3. Test connection:
   ```bash
   mysql -u root -p
   USE springmvc_ecommerce;
   ```

---

## 📊 KIỂM TRA DATABASE SAU KHI ĐĂNG KÝ

```sql
-- Xem user vừa đăng ký
SELECT * FROM users ORDER BY id DESC LIMIT 1;

-- Kiểm tra password đã được hash
SELECT
    id,
    email,
    LEFT(password, 30) as hashed_password,
    role,
    created_at
FROM users
ORDER BY id DESC
LIMIT 5;
```

**Password hash hợp lệ:**

- Bắt đầu bằng: `$2a$10$` hoặc `$2b$10$`
- Độ dài: 60 ký tự
- Ví dụ: `$2a$10$EfpJfGF8pnrfRnuI6IL8qj...`

---

## 🔐 BẢO MẬT

### Password Flow:

**Đăng ký:**

```
1. User nhập: "123456"
2. Android gửi: "123456" (plain text)
3. Spring Boot hash: "$2a$10$..."
4. Lưu vào DB: "$2a$10$..."
```

**Đăng nhập:**

```
1. User nhập: "123456"
2. Android gửi: "123456" (plain text)
3. Spring Boot lấy hash từ DB: "$2a$10$..."
4. BCrypt compare: matches("123456", "$2a$10$...")
5. Nếu match → Trả về user info
```

### Lưu Ý Bảo Mật:

⚠️ **Không bao giờ:**

- Log password trong console
- Lưu password plain text
- Trả về password trong API response

✅ **Luôn:**

- Sử dụng HTTPS trong production
- Implement JWT tokens
- Add rate limiting
- Validate input

---

## 🎓 FLOW HOÀN CHỈNH

### Luồng Đăng Ký:

```
1. User mở RegisterActivity
2. Nhập: Name, Email, Phone, Password, Confirm Password
3. Click "Register"
4. RegisterPresenter validate input
5. Gọi UserRepository.register()
6. POST /api/users với User object
7. UserService.createUser() hash password
8. Lưu vào database
9. Response 201 Created
10. Android hiển thị "Registration successful!"
11. Chuyển về LoginActivity
```

### Luồng Đăng Nhập:

```
1. User mở LoginActivity
2. Nhập: Email, Password
3. Click "Login"
4. LoginPresenter validate input
5. Gọi UserRepository.login()
6. GET /api/users/login?email=xxx&password=xxx
7. UserService.authenticateUser() so sánh password
8. Nếu đúng: Response 200 OK với User object
9. UserRepositoryImpl.saveUserToPreferences()
10. SessionManager lưu session
11. Android chuyển đến HomeActivity
```

### Kiểm Tra Session:

```
1. MainActivity.onCreate()
2. SessionManager.isLoggedIn()
3. Nếu true: Chuyển HomeActivity
4. Nếu false: Chuyển LoginActivity
```

---

## 📝 CHECKLIST HOÀN TẤT

### Backend:

- [ ] Java 17+ installed
- [ ] MySQL running
- [ ] Database `springmvc_ecommerce` exists
- [ ] `application.properties` configured
- [ ] Spring Boot running on port 8080
- [ ] Test API with Postman/browser

### Android:

- [ ] BASE_URL configured correctly
- [ ] Android project rebuilt
- [ ] Same WiFi network
- [ ] Firewall allows port 8080
- [ ] App installed on device/emulator

### Testing:

- [ ] Login with existing user works
- [ ] Register new user works
- [ ] Session persists after app restart
- [ ] Logout works
- [ ] Password is hashed in database

---

## 🎯 NEXT STEPS

1. **Implement JWT Tokens**: Để bảo mật hơn thay vì dùng session đơn giản
2. **Add Password Reset**: Quên mật khẩu qua email
3. **Email Verification**: Xác thực email khi đăng ký
4. **Social Login**: Google, Facebook login
5. **Profile Management**: Cập nhật thông tin user
6. **Role-Based Access**: Admin panel

---

## 📞 SUPPORT

Nếu gặp lỗi, kiểm tra:

1. **Logs từ Spring Boot**: Xem console output
2. **Logcat từ Android**: Filter tag "Login" hoặc "Register"
3. **Database**: Query trực tiếp để xem data
4. **Network**: Dùng Wireshark hoặc Chrome DevTools

---

## ✅ KẾT LUẬN

Bây giờ bạn đã có:

✅ **Backend hoàn chỉnh** với BCrypt password hashing
✅ **Android app** với Login/Register
✅ **Session management** để lưu user state
✅ **API RESTful** chuẩn chỉnh
✅ **Database synchronization** giữa web và mobile

**Hệ thống đã sẵn sàng sử dụng!** 🚀
