# ⚡ QUICK FIX - "Server Not Responding"

## 🔥 FIX NHANH TRONG 2 PHÚT

### 1️⃣ Kiểm tra Spring Boot có chạy không?

```bash
# Chạy Spring Boot
./mvnw spring-boot:run
```

**Test trong Browser:**

```
http://localhost:8080/index
```

- ✅ Thấy page → Spring Boot OK
- ❌ "Can't be reached" → Spring Boot chưa chạy!

---

### 2️⃣ Đang dùng gì?

#### 🤖 **EMULATOR** (Android Studio AVD)

```java
// Constants.java - line 11
public static final String BASE_URL = "http://10.0.2.2:8080/";
```

**Rebuild app và test!**

#### 📱 **DEVICE THẬT** (Điện thoại)

**Bước A: Lấy IP máy tính**

```cmd
ipconfig
```

→ Tìm "IPv4 Address": `192.168.1.100` (ví dụ)

**Bước B: Sửa Constants.java**

```java
// Constants.java - line 11
public static final String BASE_URL = "http://192.168.1.100:8080/";
// ^^^^^^^^^^^^^ Thay bằng IP của bạn
```

**Bước C: Cùng WiFi**

- Máy tính và điện thoại phải cùng mạng WiFi!

**Rebuild app và test!**

---

### 3️⃣ Test kết nối trong App

**Trong LoginActivity:**

1. Click "**Forgot Password?**" (link màu xanh)
2. Sẽ hiện dialog "Kiểm tra kết nối"
3. Xem kết quả:
   - ✅ **Success** → OK, có thể login
   - ❌ **Failed** → Đọc message lỗi

---

### 4️⃣ Vẫn lỗi? → Tắt Firewall (Windows)

**Tắt tạm thời để test:**

1. Settings → Windows Security
2. Firewall & network protection
3. **Turn off** (Private network)
4. Test app lại
5. **BẬT LẠI** sau khi test!

---

## 🎯 CHECKLIST 30 GIÂY

```
[ ] Spring Boot đang chạy? (test http://localhost:8080)
[ ] BASE_URL đúng?
    [ ] Emulator: http://10.0.2.2:8080/
    [ ] Device: http://192.168.x.x:8080/
[ ] Rebuild app sau khi sửa Constants.java?
[ ] Cùng WiFi? (nếu device thật)
[ ] Firewall tắt? (nếu vẫn lỗi)
```

---

## 🧪 TEST STEPS

### Test 1: Browser

```
http://localhost:8080/api/users
```

→ Nếu thấy data hoặc error message → Server OK

### Test 2: App

Click "Forgot Password?" → "Test Connection"

### Test 3: Login

Thử login với user có sẵn trong database

---

## ❓ VẪN BỊ LỖI?

### Xem Logcat trong Android Studio

**Filter:** `UserRepository`

**Tìm dòng lỗi:**

```
❌ Connection failed: java.net.ConnectException
```

| Lỗi                      | Fix                          |
| ------------------------ | ---------------------------- |
| `ConnectException`       | Spring Boot chưa chạy        |
| `UnknownHostException`   | IP sai hoặc không có network |
| `SocketTimeoutException` | Server quá chậm              |

---

## 📄 ĐỌC CHI TIẾT

- **[SERVER_NOT_RESPONDING_FIX.md](SERVER_NOT_RESPONDING_FIX.md)** - Hướng dẫn đầy đủ
- **[QUICK_START.md](QUICK_START.md)** - Setup từ đầu

---

## 💡 TIP

**99% lỗi "server not responding" là do:**

1. **Spring Boot chưa chạy** (70%)
2. **BASE_URL sai** (25%)
3. **Firewall** (5%)

→ **Fix theo thứ tự trên!**

---

## ⚙️ EXAMPLE CONFIGS

### Emulator Config

```java
public static final String BASE_URL = "http://10.0.2.2:8080/";
```

### Physical Device Config

```java
// Lấy IP bằng: ipconfig (Windows) hoặc ifconfig (Mac)
public static final String BASE_URL = "http://192.168.1.100:8080/";
```

### Cloud Server Config

```java
public static final String BASE_URL = "https://api.myserver.com/";
```

---

**LƯU Ý:** Mỗi khi thay đổi `Constants.java`, phải **Rebuild** app!

Build → Clean Project → Rebuild Project

---

_Vẫn gặp vấn đề? Xem [SERVER_NOT_RESPONDING_FIX.md](SERVER_NOT_RESPONDING_FIX.md) để troubleshoot chi tiết._
