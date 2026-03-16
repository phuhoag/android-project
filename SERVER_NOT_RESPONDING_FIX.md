# 🔧 XỬ LÝ LỖI "SERVER NOT RESPONDING"

## ❌ Vấn Đề

Khi login hoặc gọi API, app báo lỗi:

- "Server not responding"
- "Cannot connect to server"
- "Connection timeout"
- "Unable to resolve host"

---

## ✅ GIẢI PHÁP - 5 BƯỚC

### Bước 1: Kiểm tra Spring Boot Server 🖥️

**Kiểm tra xem server có đang chạy không:**

```bash
# Terminal 1 - Chạy Spring Boot
cd path/to/spring-boot-project
./mvnw spring-boot:run

# Hoặc Gradle
./gradlew bootRun
```

**Verify server đang chạy:**

- Mở browser: http://localhost:8080/index
- Hoặc: http://localhost:8080/api/users

**✅ Nếu thấy page hoặc JSON response → Server OK**  
**❌ Nếu "This site can't be reached" → Server chưa chạy!**

---

### Bước 2: Xác định đang dùng Emulator hay Device thật 📱

#### 🔹 Nếu dùng Android Emulator:

Mở `Constants.java` và dùng:

```java
public static final String BASE_URL = "http://10.0.2.2:8080/";
```

**Lưu ý:** `10.0.2.2` là địa chỉ đặc biệt của emulator trỏ đến localhost máy tính.

#### 🔹 Nếu dùng Device thật (điện thoại):

**Bước 2.1:** Tìm IP máy tính

**Windows:**

```cmd
ipconfig
```

Tìm dòng "IPv4 Address" → VD: `192.168.1.100`

**Mac/Linux:**

```bash
ifconfig
# hoặc
ip addr show
```

**Bước 2.2:** Cập nhật Constants.java

```java
public static final String BASE_URL = "http://192.168.1.100:8080/";
// Thay 192.168.1.100 bằng IP thực của bạn
```

**Bước 2.3:** Đảm bảo cùng mạng WiFi

- Máy tính và điện thoại phải kết nối **cùng một mạng WiFi**

---

### Bước 3: Test Kết Nối Từ Android App 🔍

**Trong LoginActivity:**

1. Nhấn vào **"Forgot Password?"** → Sẽ hiện dialog test connection
2. Xem kết quả:
   - ✅ **Thành công** → Kết nối OK, có thể dùng API
   - ❌ **Thất bại** → Xem message lỗi chi tiết

**Hoặc chạy ApiTestActivity:**

```java
Intent intent = new Intent(this, ApiTestActivity.class);
startActivity(intent);
```

---

### Bước 4: Kiểm tra Firewall 🔥

**Windows Firewall có thể chặn port 8080!**

#### Option 1: Tắt Firewall (tạm thời để test)

1. Settings → Windows Security → Firewall & network protection
2. Turn off (Private network)
3. Test lại app
4. **Nhớ bật lại sau khi test!**

#### Option 2: Cho phép port 8080 (khuyến nghị)

1. Windows Defender Firewall → Advanced Settings
2. Inbound Rules → New Rule
3. Port → TCP → Specific local ports: **8080**
4. Allow the connection → Finish

**Mac/Linux:**

```bash
# Check firewall
sudo ufw status

# Allow port 8080
sudo ufw allow 8080
```

---

### Bước 5: Verify Spring Boot CORS ⚙️

**Spring Boot Controllers phải có `@CrossOrigin`:**

```java
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")  // ← Quan trọng!
public class UserController {

    @GetMapping("/login")
    public ResponseEntity<User> login(
        @RequestParam String email,
        @RequestParam String password) {
        // Your code
    }
}
```

**Nếu thiếu @CrossOrigin:**

- Browser có thể block (CORS policy)
- Android app cũng có thể gặp vấn đề

---

## 🧪 TEST TỪNG BƯỚC

### Test 1: Ping Server từ máy tính

```bash
# Emulator
ping 10.0.2.2

# Device (từ máy tính ping IP của máy)
ping 192.168.1.100
```

### Test 2: Test API bằng Browser/Postman

```
GET http://localhost:8080/api/users/login?email=test@test.com&password=123456
```

### Test 3: Test từ Android App

- Dùng ApiTestActivity
- Hoặc nhấn "Forgot Password?" trong LoginActivity

---

## 📋 CHECKLIST ĐẦY ĐỦ

- [ ] Spring Boot server đang chạy (test bằng browser: http://localhost:8080)
- [ ] Đã xác định dùng Emulator hay Device thật
- [ ] BASE_URL đúng trong Constants.java
  - [ ] Emulator: `http://10.0.2.2:8080/`
  - [ ] Device: `http://192.168.x.x:8080/`
- [ ] Cùng mạng WiFi (nếu dùng device thật)
- [ ] Firewall cho phép port 8080
- [ ] Spring Boot có @CrossOrigin
- [ ] AndroidManifest có INTERNET permission ✅
- [ ] AndroidManifest có usesCleartextTraffic="true" ✅

---

## 🔍 DEBUG TIPS

### 1. Xem Logcat trong Android Studio

```
Filter: "ConnectionTest" hoặc "UserRepository"
```

Tìm các dòng:

- `❌ Connection failed:` → Xem chi tiết lỗi
- `✅ Connection successful!` → Kết nối OK

### 2. Kiểm tra Exception Type

| Exception                | Nguyên nhân                      | Giải pháp                        |
| ------------------------ | -------------------------------- | -------------------------------- |
| `ConnectException`       | Server không chạy hoặc wrong URL | Khởi động server, check BASE_URL |
| `SocketTimeoutException` | Server quá chậm                  | Server đang overload hoặc stuck  |
| `UnknownHostException`   | DNS không resolve được           | Check IP address, network        |
| `SSLHandshakeException`  | HTTPS config sai                 | Dùng HTTP hoặc config SSL        |

### 3. Test API trực tiếp

**cURL:**

```bash
curl http://10.0.2.2:8080/api/users/login?email=test@test.com&password=pass123
```

**Browser:**

```
http://localhost:8080/api/users/login?email=test@test.com&password=pass123
```

---

## 💡 CÁC LỖI THƯỜNG GẶP

### Lỗi 1: "10.0.2.2 refused connection"

```
Nguyên nhân: Spring Boot không chạy
Giải pháp: ./mvnw spring-boot:run
```

### Lỗi 2: Device thật không kết nối được

```
Nguyên nhân:
- Không cùng WiFi
- Firewall chặn
- IP sai

Giải pháp:
1. Kiểm tra cùng WiFi
2. ipconfig để lấy IP đúng
3. Ping test từ điện thoại (dùng app "Ping")
```

### Lỗi 3: "CLEARTEXT communication not permitted"

```
Nguyên nhân: Android 9+ không cho phép HTTP
Giải pháp: Đã fix trong AndroidManifest:
android:usesCleartextTraffic="true"
```

### Lỗi 4: 404 Not Found

```
Nguyên nhân: Endpoint không tồn tại
Giải pháp: Check Spring Boot Controller có endpoint đó không
```

---

## 🎯 SOLUTION CỤ THỂ CHO TỪNG TRƯỜNG HỢP

### Scenario 1: Dùng Emulator, server localhost

```java
// Constants.java
public static final String BASE_URL = "http://10.0.2.2:8080/";
```

```bash
# Terminal - Chạy Spring Boot
./mvnw spring-boot:run
```

✅ Xong! Chạy app và test.

### Scenario 2: Dùng Device thật, server trên máy tính

```bash
# Bước 1: Lấy IP máy tính
ipconfig
# → 192.168.1.100
```

```java
// Bước 2: Constants.java
public static final String BASE_URL = "http://192.168.1.100:8080/";
```

```bash
# Bước 3: Tắt firewall hoặc allow port 8080
# Windows Firewall → Allow port 8080
```

```bash
# Bước 4: Chạy Spring Boot
./mvnw spring-boot:run
```

✅ Đảm bảo cùng WiFi, chạy app và test.

### Scenario 3: Deploy server lên cloud

```java
// Constants.java
public static final String BASE_URL = "https://your-server.com:8080/";
```

✅ Không cần lo về network/firewall local.

---

## 📞 CONTACT & RESOURCES

- **QUICK_START.md** - Hướng dẫn setup ban đầu
- **ANDROID_API_GUIDE.md** - Chi tiết các API
- **ApiTestActivity** - Tool test API trong app

---

## ✅ KẾT LUẬN

**90% lỗi "server not responding" do:**

1. Spring Boot chưa chạy (50%)
2. BASE_URL sai (30%)
3. Firewall chặn (15%)
4. Không cùng WiFi (5%)

**Fix theo thứ tự:**

1. ✅ Chạy Spring Boot
2. ✅ Test browser: http://localhost:8080
3. ✅ Check BASE_URL (10.0.2.2 cho emulator)
4. ✅ Test "Forgot Password?" button
5. ✅ Check Firewall nếu vẫn lỗi

**Sau khi fix, test bằng ApiTestActivity để chắc chắn!**

---

_Nếu vẫn gặp vấn đề, check Logcat để xem exception type cụ thể._
