# 🚀 QUICK START - Category Feature

## ✅ Đã Hoàn Thành

### Backend Spring Boot
- ✅ Category.java (Entity)
- ✅ CategoryRepository.java (JPA Repository)
- ✅ CategoryService.java (Business Logic)
- ✅ CategoryController.java (REST API)
- ✅ category-schema.sql (Database Schema)
- ✅ Category-API.postman_collection.json (API Tests)

### Android App
- ✅ CategoryRepository.java (Interface)
- ✅ CategoryRepositoryImpl.java (API Implementation)
- ✅ HomeView.java (Updated - showCategories)
- ✅ HomePresenter.java (Updated - loadCategories)
- ✅ HomePresenterImpl.java (Category loading logic)
- ✅ HomeActivity.java (Full MVP integration)

## 🎯 Bước Tiếp Theo (3 Bước Đơn Giản)

### Bước 1: Cài Đặt Database

**Option A: Sử dụng MySQL Command Line**
```bash
cd D:\ecommecerproject\backend-springboot
mysql -u root -p ecommerce < category-schema.sql
```

**Option B: Sử dụng MySQL Workbench/phpMyAdmin**
1. Mở file `category-schema.sql`
2. Copy nội dung
3. Paste vào SQL editor và chạy

**Option C: Chạy API để khởi tạo**
```bash
# Sau khi start backend, chạy:
curl -X POST http://localhost:8080/api/categories/initialize
```

### Bước 2: Khởi Động Backend

```bash
cd D:\ecommecerproject\backend-springboot
.\build.bat
```

Hoặc:
```bash
mvn spring-boot:run
```

**Kiểm tra backend hoạt động:**
```bash
curl http://localhost:8080/api/categories
```

Bạn sẽ thấy:
```json
[
  {
    "id": 1,
    "name": "New",
    "imageUrl": "new_img",
    "displayOrder": 1,
    "active": true
  },
  ...
]
```

### Bước 3: Chạy Android App

**A. Sync Project trong Android Studio**
1. Mở Android Studio
2. Click `File → Sync Project with Gradle Files`
3. Đợi sync hoàn tất

**B. Rebuild Project**
1. `Build → Rebuild Project`
2. Đợi build xong

**C. Cấu hình BASE_URL (nếu cần)**

Mở `Constants.java` và chọn URL phù hợp:

```java
// Nếu dùng Emulator (AVD)
public static final String BASE_URL = "http://10.0.2.2:8080/";

// Nếu dùng Device thật
public static final String BASE_URL = "http://192.168.56.1:8080/";
// ↑ Thay 192.168.56.1 bằng IP của PC (chạy ipconfig để xem)
```

**D. Run App**
1. Chọn device/emulator
2. Click Run (▶️)
3. Mở Home screen

## ✨ Kết Quả Mong Đợi

Khi mở Home screen, bạn sẽ thấy:
- ✅ Danh sách categories hiển thị ngang (horizontal)
- ✅ 5 categories mặc định: New, Dresses, Outerwear, Shoes, Bags
- ✅ Category được chọn có border màu vàng
- ✅ Click category để lọc sản phẩm

## 🧪 Test API với Postman

**Import Postman Collection:**
1. Mở Postman
2. Click `Import`
3. Chọn file: `backend-springboot/Category-API.postman_collection.json`
4. Chạy các test requests

**Các API quan trọng:**
- GET `/api/categories` - Lấy tất cả categories
- POST `/api/categories/initialize` - Khởi tạo dữ liệu mặc định
- GET `/api/categories/{id}` - Lấy category theo ID
- POST `/api/categories` - Tạo category mới

## 🔍 Troubleshooting

### 1. Categories không hiển thị trong app

**Kiểm tra backend:**
```bash
curl http://localhost:8080/api/categories
```

Nếu trả về `[]` (empty), chạy:
```bash
curl -X POST http://localhost:8080/api/categories/initialize
```

**Kiểm tra Android Logcat:**
```
Tag: CategoryRepository
Level: All
```

Tìm lỗi network hoặc parsing.

### 2. Cannot connect to backend

**Kiểm tra BASE_URL:**
- Emulator → `http://10.0.2.2:8080/`
- Device thật → `http://YOUR_PC_IP:8080/`

**Lấy IP của PC:**
```bash
ipconfig
# Tìm dòng IPv4 Address
```

**Test kết nối từ device:**
```bash
# Trên PC
ipconfig
# Note: 192.168.x.x

# Trên device, mở browser và vào:
http://192.168.x.x:8080/api/categories
```

### 3. Database errors

**Kiểm tra database tồn tại:**
```sql
USE ecommerce;
SHOW TABLES;
SELECT * FROM categories;
```

Nếu bảng không tồn tại, chạy lại `category-schema.sql`.

### 4. Build errors trong Android Studio

```bash
# Click:
Build → Clean Project
Build → Rebuild Project

# Hoặc:
./gradlew clean build
```

## 📁 Files Quan Trọng

```
ecommecerproject/
├── backend-springboot/
│   ├── Category.java ⭐ NEW
│   ├── CategoryRepository.java ⭐ NEW
│   ├── CategoryService.java ⭐ NEW
│   ├── CategoryController.java ⭐ NEW
│   ├── category-schema.sql ⭐ NEW
│   └── Category-API.postman_collection.json ⭐ NEW
│
├── app/src/main/java/.../
│   ├── data/repository/
│   │   ├── CategoryRepository.java ⭐ NEW
│   │   └── CategoryRepositoryImpl.java ⭐ NEW
│   │
│   ├── presenter/home/
│   │   ├── HomePresenter.java ✏️ UPDATED
│   │   └── HomePresenterImpl.java ✏️ UPDATED
│   │
│   └── view/home/
│       ├── HomeView.java ✏️ UPDATED
│       └── HomeActivity.java ✏️ UPDATED
│
├── CATEGORY_FEATURE_GUIDE.md ⭐ DOCUMENTATION
└── CATEGORY_QUICK_START.md ⭐ THIS FILE
```

## 🎨 Demo Flow

1. **User mở app** → Home screen load
2. **HomeActivity.onCreate()** → Khởi tạo presenter
3. **presenter.loadCategories()** → Gọi API
4. **CategoryRepositoryImpl** → Retrofit call
5. **Spring Boot CategoryController** → Xử lý request
6. **CategoryService** → Lấy dữ liệu từ DB
7. **Response trả về** → Android nhận List<Category>
8. **showCategories()** → Update UI
9. **User thấy categories** ✨

## 📚 Chi Tiết Hơn

Xem file `CATEGORY_FEATURE_GUIDE.md` để biết:
- Database schema chi tiết
- Tất cả API endpoints
- Customization options
- Security considerations
- Advanced usage

## ✅ Checklist Hoàn Thành

- [ ] Database có bảng `categories`
- [ ] Database có 5 categories mặc định
- [ ] Backend server chạy
- [ ] API `/api/categories` trả về dữ liệu
- [ ] Android app sync và build thành công
- [ ] BASE_URL cấu hình đúng
- [ ] App hiển thị categories
- [ ] Click category hoạt động

## 🎯 Bước Tiếp Theo (Mở Rộng)

1. ✅ Categories hoạt động ← **Đã xong**
2. 🔄 Thêm Products API (để lọc theo category thực sự)
3. 📦 Upload category images lên server
4. 🔒 Authentication & Authorization
5. 🎨 Admin panel quản lý categories

## 🆘 Cần Giúp?

1. Check logs: Backend console & Android Logcat
2. Test API với curl/Postman
3. Verify database có dữ liệu
4. Kiểm tra network connectivity

---

**Prepared by:** GitHub Copilot
**Date:** March 5, 2026
**Status:** ✅ Ready to Use
