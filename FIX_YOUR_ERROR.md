# 🔴 LỖI: "Server Not Responding" - HƯỚNG DẪN FIX

## 📋 THÔNG TIN CỦA BẠN

Từ ipconfig, IP máy tính của bạn:

- **IP 1**: `192.168.56.1` (Ethernet 3)
- **IP 2**: `192.168.56.2` (Ethernet 4)

---

## ⚡ FIX NGAY - CHỌN 1 TRONG 2 TRƯỜNG HỢP

### 🟢 TRƯỜNG HỢP 1: Đang dùng **ANDROID EMULATOR** (AVD)

#### Bước 1: Khởi động Spring Boot Server

Mở Command Prompt mới:

```cmd
cd D:\path\to\spring-boot-project
mvnw spring-boot:run
```

Hoặc nếu dùng Gradle:

```cmd
gradlew bootRun
```

**Chờ cho đến khi thấy:** `Started Application in X seconds`

#### Bước 2: Test Server trong Browser

Mở browser: http://localhost:8080/index

- ✅ **Thấy page** → Server đang chạy OK
- ❌ **"This site can't be reached"** → Server chưa chạy, quay lại Bước 1

#### Bước 3: Giữ nguyên BASE_URL

File [Constants.java](app/src/main/java/com/example/ecommecer_project/util/Constants.java) đã OK:

```java
public static final String BASE_URL = "http://10.0.2.2:8080/";
```

#### Bước 4: Rebuild App

```
Android Studio → Build → Clean Project
Android Studio → Build → Rebuild Project
```

#### Bước 5: Chạy App và Test

1. Chạy app trên emulator
2. Click "**Forgot Password?**" trong LoginActivity
3. Sẽ hiện dialog test connection
4. ✅ Thành công → Có thể login
5. ❌ Thất bại → Kiểm tra Firewall (bước 6)

#### Bước 6: Nếu vẫn lỗi - Tắt Firewall

```
Settings → Windows Security → Firewall & network protection
→ Private network → Turn OFF
```

**Test lại, sau đó BẬT LẠI firewall!**

---

### 🟡 TRƯỜNG HỢP 2: Đang dùng **ĐIỆN THOẠI THẬT** (Physical Device)

#### Bước 1: Khởi động Spring Boot Server

```cmd
cd D:\path\to\spring-boot-project
mvnw spring-boot:run
```

Chờ: `Started Application in X seconds`

#### Bước 2: Test Server

Browser: http://localhost:8080/index

✅ Phải thấy page load OK

#### Bước 3: Đổi BASE_URL trong Constants.java

Mở [Constants.java](app/src/main/java/com/example/ecommecer_project/util/Constants.java)

**Thay đổi từ:**

```java
public static final String BASE_URL = "http://10.0.2.2:8080/";
```

**Thành (chọn 1 trong 2):**

```java
// Thử IP 1 trước
public static final String BASE_URL = "http://192.168.56.1:8080/";

// Nếu không được, thử IP 2
public static final String BASE_URL = "http://192.168.56.2:8080/";
```

#### Bước 4: Đảm bảo cùng WiFi

**QUAN TRỌNG:**

- Máy tính và điện thoại phải kết nối **CÙNG MỘT MẠNG WIFI**
- Không được dùng data sim

#### Bước 5: Rebuild App

```
Build → Clean Project → Rebuild Project
```

#### Bước 6: Tắt Firewall Windows

```
Settings → Windows Security → Firewall
→ Private network → Turn OFF
```

#### Bước 7: Chạy App trên điện thoại

1. Run app
2. Click "**Forgot Password?**"
3. Test connection
4. ✅ Success → Login được
5. ❌ Failed → Thử đổi IP sang 192.168.56.2

#### Bước 8: Nếu 192.168.56.1 không được

Quay lại Constants.java, đổi sang:

```java
public static final String BASE_URL = "http://192.168.56.2:8080/";
```

Rebuild → Test lại

---

## 🧪 TEST NHANH - Biết đang dùng gì?

### Xác định Emulator hay Device:

**Emulator:**

- Chạy trong Android Studio (AVD Manager)
- Cửa sổ ảo trên máy tính
- → Dùng `http://10.0.2.2:8080/`

**Device thật:**

- Điện thoại thực, cắm USB
- Or connect qua WiFi
- → Dùng `http://192.168.56.1:8080/` hoặc `http://192.168.56.2:8080/`

---

## 🔍 KIỂM TRA SPRING BOOT

### Test 1: Server có chạy không?

Command Prompt:

```cmd
netstat -ano | findstr :8080
```

- **Có output** → Server đang chạy trên port 8080 ✅
- **Không có gì** → Server chưa chạy ❌

### Test 2: Browser

```
http://localhost:8080/api/users
```

- Thấy `[]` hoặc data → Server OK
- "Can't be reached" → Server chưa chạy

### Test 3: Test với curl

```cmd
curl http://localhost:8080/index
```

- Có response → Server OK
- Error → Server chưa chạy

---

## 📱 TEST CONNECTION TRONG APP

### Option 1: Dùng Built-in Test

1. Mở LoginActivity
2. Click "**Forgot Password?**" (link xanh dưới password)
3. Dialog "Kiểm tra kết nối" sẽ xuất hiện
4. Xem kết quả:
   - ✅ Success → Kết nối OK
   - ❌ Failed → Xem message lỗi chi tiết

### Option 2: Dùng ApiTestActivity

Thêm button test vào MainActivity:

```java
Button btnTest = new Button(this);
btnTest.setText("Test API");
btnTest.setOnClickListener(v -> {
    Intent intent = new Intent(this, ApiTestActivity.class);
    startActivity(intent);
});
```

---

## ❌ CÁC LỖI THƯỜNG GẶP

### Lỗi: ConnectException

**Nguyên nhân:**

- Spring Boot chưa chạy
- Port 8080 bị block
- URL sai

**Fix:**

1. Chạy Spring Boot
2. Test http://localhost:8080
3. Tắt Firewall

### Lỗi: UnknownHostException

**Nguyên nhân:**

- IP sai
- Không có network

**Fix:**

1. Kiểm tra IP: `ipconfig`
2. Check WiFi
3. Thử IP khác (192.168.56.2)

### Lỗi: SocketTimeoutException

**Nguyên nhân:**

- Server quá chậm
- Network yếu

**Fix:**

1. Restart Spring Boot
2. Check server logs
3. Kiểm tra network

---

## 🎯 CHECKLIST ĐẦY ĐỦ

**Trước khi chạy app:**

- [ ] Spring Boot đang chạy
- [ ] Test browser: http://localhost:8080 → Thấy page
- [ ] Đã chọn đúng BASE_URL trong Constants.java:
  - [ ] Emulator: `http://10.0.2.2:8080/`
  - [ ] Device: `http://192.168.56.1:8080/` hoặc `.56.2`
- [ ] Rebuild app sau khi sửa Constants.java
- [ ] Cùng WiFi (device thật)
- [ ] Firewall đã tắt (Private network)
- [ ] Test "Forgot Password?" button

---

## 🐛 DEBUG - Xem Logcat

**Android Studio → Logcat tab**

**Filter:** `UserRepository` hoặc `ConnectionTest`

**Tìm dòng lỗi:**

```
❌ Connection failed: java.net.ConnectException: Failed to connect to /10.0.2.2:8080
```

| Exception                | Nghĩa                     | Fix               |
| ------------------------ | ------------------------- | ----------------- |
| `ConnectException`       | Không kết nối được server | Chạy Spring Boot  |
| `UnknownHostException`   | Không tìm thấy server     | Check IP/URL      |
| `SocketTimeoutException` | Server không phản hồi     | Check server logs |

---

## 💡 TIP PRO

### Dùng Spring Boot Log

Khi chạy Spring Boot, xem log:

```
Tomcat started on port(s): 8080 (http)
```

→ Server OK

### Test API trực tiếp

**Browser hoặc Postman:**

```
GET http://localhost:8080/api/users/login?email=test@test.com&password=123456
```

Nếu trả về user data → API works

### Ping Test

**Từ Command Prompt:**

```cmd
# Test emulator
ping 10.0.2.2

# Test device (từ máy tính)
ping 192.168.56.1
```

---

## 🆘 VẪN BỊ LỖI?

### 1. Kiểm tra port 8080 có bị chiếm không

```cmd
netstat -ano | findstr :8080
```

Nếu có process khác đang dùng → Kill hoặc đổi port Spring Boot

### 2. Restart mọi thứ

```
1. Stop Spring Boot (Ctrl+C)
2. Close Emulator/App
3. Stop Gradle daemon: gradlew --stop
4. Start lại Spring Boot
5. Rebuild App
6. Run lại
```

### 3. Đổi port Spring Boot

`application.properties`:

```properties
server.port=8081
```

Và trong Constants.java:

```java
public static final String BASE_URL = "http://10.0.2.2:8081/";
```

---

## 📞 RESOURCES

- **ConnectionTestHelper.java** - Tool test connection tự động
- **ApiTestActivity** - Test console trong app
- **QUICK_FIX_SERVER_ERROR.md** - Quick reference
- **SERVER_NOT_RESPONDING_FIX.md** - Detailed guide

---

## ✅ KẾT LUẬN

**90% lỗi do:**

1. **Spring Boot chưa chạy** (60%)
   → `mvnw spring-boot:run`

2. **BASE_URL sai** (25%)
   → Emulator: `10.0.2.2:8080`
   → Device: `192.168.56.1:8080`

3. **Firewall block** (10%)
   → Tắt Private network firewall

4. **Không cùng WiFi** (5%)
   → Check WiFi settings

**Fix theo thứ tự trên, 99% sẽ work!**

---

## 🎯 ACTION NGAY BÂY GIỜ

### Bước 1: Chạy Spring Boot

```cmd
cd D:\your-spring-project
mvnw spring-boot:run
```

### Bước 2: Test browser

```
http://localhost:8080
```

### Bước 3: Chọn URL trong Constants.java

- Emulator → giữ `10.0.2.2:8080`
- Device → đổi sang `192.168.56.1:8080`

### Bước 4: Rebuild app

```
Build → Rebuild Project
```

### Bước 5: Run và test

Click "Forgot Password?" → Test connection

---

**LƯU Ý:** Sau khi đổi Constants.java, **BẮT BUỘC phải Rebuild** app!

**Hãy làm theo và cho tôi biết kết quả!** 🚀
