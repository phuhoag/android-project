# Hướng Dẫn Test Đồng Bộ Giỏ Hàng Android - Web

## ✅ Đã hoàn thành

Đã update Android app để sử dụng JWT authentication khi gọi Cart API, giờ giỏ hàng sẽ đồng bộ giữa Android và Web app.

## 🚀 Cách test

### Bước 1: Build Android app

```bash
cd D:\ecommecerproject
.\gradlew clean assembleDebug
```

### Bước 2: Test trên Android

1. Mở app Android
2. **Login** với tài khoản (ví dụ: user@gmail.com)
3. Vào **Collections** → Chọn sản phẩm
4. Click **Add to Cart**
5. Kiểm tra giỏ hàng đã có sản phẩm

### Bước 3: Test đồng bộ với Web

1. Mở trình duyệt
2. Vào `http://localhost:8080`
3. **Login** với **CÙNG tài khoản** (user@gmail.com)
4. Vào **Giỏ Hàng** (icon túi xách)
5. **Kết quả:** Sẽ thấy sản phẩm đã thêm từ Android!

### Bước 4: Test ngược lại

1. Trên Web app, thêm sản phẩm khác vào giỏ
2. Quay lại Android app
3. Pull to refresh hoặc restart app
4. Vào giỏ hàng
5. **Kết quả:** Sẽ thấy sản phẩm mới từ Web!

## 🎯 API được sử dụng

Cả Android và Web đều gọi:

- `GET /api/cart` - Lấy giỏ hàng (JWT required)
- `POST /api/cart/items` - Thêm vào giỏ (JWT required)
- `PUT /api/cart/items/{id}` - Cập nhật số lượng
- `DELETE /api/cart/items/{id}` - Xóa sản phẩm
- `DELETE /api/cart` - Xóa giỏ hàng

Tất cả đều yêu cầu header: `Authorization: Bearer <JWT_TOKEN>`

## 📦 Data Storage

- **Database:** MySQL table `cart` và `cart_items`
- **User-based:** Mỗi user có giỏ hàng riêng
- **Persistent:** Giỏ hàng lưu trên server, không mất khi đóng app

## ⚠️ Lưu ý

- Phải **login cùng tài khoản** trên cả Android và Web
- Phải có **Internet** và backend đang chạy
- JWT token phải còn hạn (mặc định 24h)

## 🐛 Nếu không đồng bộ

Check:

1. Android có login thành công không? (check SessionManager)
2. Backend có chạy không? (http://localhost:8080)
3. JWT token còn hạn không?
4. Logcat có lỗi gì không?

```bash
# Check Android logs
adb logcat | grep -i "cart"
```
