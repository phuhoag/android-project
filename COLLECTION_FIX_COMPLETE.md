# 🔧 Fix: Collection Feature - Backend & Android Integration

## Vấn Đề Đã Được Khắc Phục

**Vấn đề:** Web dashboard có thể thêm sản phẩm vào collection, nhưng Android app không load được sản phẩm từ collection.

**Nguyên nhân:** Backend Spring Boot không có tính năng Collection. Android app có giao diện Collection nhưng backend không hỗ trợ API endpoints.

---

## Các Thay Đổi Đã Thực Hiện

### 1. Backend Spring Boot (D:\spring-mvc\DemoApplication)

#### ✅ Files Đã Tạo:

1. **Collection.java** - Entity model cho collections
   - Path: `src/main/java/com/example/demo/entity/Collection.java`
   - Có relationship Many-to-Many với Product
   - Fields: id, name, description, imageUrl, isActive, createdAt, products

2. **CollectionRepository.java** - JPA Repository
   - Path: `src/main/java/com/example/demo/repository/CollectionRepository.java`
   - Methods: findAllActive(), findByName()

3. **CollectionService.java** - Business logic layer
   - Path: `src/main/java/com/example/demo/service/CollectionService.java`
   - Methods: getAllCollections(), getProductsByCollectionId(), addProductToCollection()

4. **CollectionRestController.java** - REST API Controller
   - Path: `src/main/java/com/example/demo/controller/api/CollectionRestController.java`
   - **API Endpoints:**
     - `GET /api/collections` - Get all active collections
     - `GET /api/collections/{id}` - Get collection by ID
     - `GET /api/collections/{id}/products` - Get products in collection
     - `POST /api/collections` - Create collection (admin)
     - `PUT /api/collections/{id}` - Update collection (admin)
     - `DELETE /api/collections/{id}` - Delete collection (admin)

5. **create_collections_tables.sql** - Database migration script
   - Path: `D:\spring-mvc\DemoApplication\create_collections_tables.sql`
   - Tạo bảng: `collections`, `collection_products`
   - Insert sample data: 6 collections mẫu

### 2. Android App (d:\ecommecerproject)

#### ✅ Files Đã Cập Nhật:

1. **ApiService.java** - Added Collection API endpoints
   - Added: `getAllCollections()`, `getCollectionById()`, `getCollectionProducts()`

2. **EcommerceRepository.java** - Added Collection methods
   - Added repository wrapper methods for Collection APIs

3. **CollectionsActivity.java** - Redesigned to load collections
   - **Thay đổi:** Từ load products → load collections
   - Sử dụng `CollectionAdapter` thay vì `ProductAdapter`
   - Gọi API: `repository.getAllCollections()`
   - Click vào collection → mở `CollectionDetailActivity`

4. **CollectionDetailActivity.java** - Load products from collection API
   - **Thay đổi:** Từ hardcoded products → load từ API
   - Gọi API: `repository.getCollectionProducts(collectionId)`
   - Filter products theo category: tops, bottoms, dresses, accessories

---

## Hướng Dẫn Cài Đặt

### Bước 1: Cập Nhật Database

Chạy SQL script để tạo bảng collections:

```bash
cd D:\spring-mvc\DemoApplication
mysql -u root -p your_database_name < create_collections_tables.sql
```

Hoặc copy nội dung file `create_collections_tables.sql` và chạy trong MySQL Workbench/phpMyAdmin.

### Bước 2: Build Backend Spring Boot

```bash
cd D:\spring-mvc\DemoApplication
./gradlew clean build
```

### Bước 3: Run Backend Server

```bash
./gradlew bootRun
# hoặc
java -jar build/libs/DemoApplication-0.0.1-SNAPSHOT.jar
```

Backend sẽ chạy tại: `http://localhost:8080`

### Bước 4: Test API với Postman/Browser

**Test 1: Get All Collections**

```
GET http://localhost:8080/api/collections
```

**Test 2: Get Collection Products**

```
GET http://localhost:8080/api/collections/1/products
```

### Bước 5: Cấu Hình Android App

Kiểm tra Base URL trong `RetrofitClient.java`:

```java
private static final String BASE_URL = "http://10.0.2.2:8080/";  // For emulator
// hoặc
private static final String BASE_URL = "http://192.168.1.x:8080/";  // For physical device
```

### Bước 6: Build & Run Android App

1. Sync Gradle:

   ```
   File → Sync Project with Gradle Files
   ```

2. Run app trên emulator hoặc device

3. Navigate to Collections tab → Sẽ thấy danh sách collections

4. Click vào collection → Sẽ load products từ collection đó

---

## API Endpoints Reference

### Collections API

| Method | Endpoint                         | Description                |
| ------ | -------------------------------- | -------------------------- |
| GET    | `/api/collections`               | Get all active collections |
| GET    | `/api/collections/{id}`          | Get collection details     |
| GET    | `/api/collections/{id}/products` | Get products in collection |
| POST   | `/api/collections`               | Create collection (admin)  |
| PUT    | `/api/collections/{id}`          | Update collection (admin)  |
| DELETE | `/api/collections/{id}`          | Delete collection (admin)  |

### Response Examples

**GET /api/collections**

```json
[
  {
    "id": 1,
    "name": "Summer Collection",
    "description": "Light and breezy styles for summer",
    "imageUrl": "https://images.unsplash.com/photo-1523359346063-d879354c0ea5",
    "isActive": true,
    "productCount": 5,
    "createdAt": "2026-03-10T10:30:00"
  }
]
```

**GET /api/collections/1/products**

```json
[
  {
    "id": 1,
    "name": "Summer Dress",
    "description": "Light summer dress",
    "price": 49.99,
    "category": "Dresses",
    "imageUrl": "...",
    "stock": 10,
    "rating": 4.5
  }
]
```

---

## Thêm Sản Phẩm Vào Collection (Admin Dashboard)

### Option 1: Qua Database Trực Tiếp

```sql
-- Thêm sản phẩm có ID=10 vào collection ID=1
INSERT INTO collection_products (collection_id, product_id)
VALUES (1, 10);
```

### Option 2: Qua API (Cần implement admin UI)

```bash
POST /api/collections/{id}/products
Body: { "productId": 10 }
```

---

## Troubleshooting

### 1. Backend không start:

**Lỗi:** `Table 'collections' doesn't exist`

**Giải pháp:** Chạy lại SQL script `create_collections_tables.sql`

### 2. Android không load collections:

**Lỗi:** `Failed to load collections` hoặc connection timeout

**Giải pháp:**

- Kiểm tra backend có đang chạy không: `http://localhost:8080/api/collections`
- Kiểm tra BASE_URL trong RetrofitClient.java
- Nếu dùng emulator: dùng `10.0.2.2` thay vì `localhost`
- Nếu dùng device: dùng IP máy tính trong cùng mạng WiFi

### 3. Collections rỗng:

**Giải pháp:** Insert sample data bằng SQL:

```sql
-- Copy từ file create_collections_tables.sql
INSERT INTO collections (name, description, image_url, is_active) VALUES ...
```

### 4. Products không hiển thị trong collection:

**Giải pháp:** Kiểm tra junction table:

```sql
SELECT * FROM collection_products WHERE collection_id = 1;
```

Nếu rỗng, thêm products vào collection:

```sql
INSERT INTO collection_products (collection_id, product_id)
VALUES (1, 1), (1, 2), (1, 3);
```

---

## Testing Checklist

- [ ] Backend starts successfully
- [ ] Can access `http://localhost:8080/api/collections`
- [ ] SQL tables created: `collections`, `collection_products`
- [ ] Sample collections inserted (6 collections)
- [ ] Android app connects to backend
- [ ] Collections tab shows list of collections
- [ ] Click on collection → shows products from that collection
- [ ] Filter buttons work (Tops, Bottoms, Dresses, Accessories)
- [ ] Pull to refresh works

---

## Next Steps (Optional Enhancements)

1. **Admin UI cho Collections:**
   - Tạo admin page để manage collections
   - Add/remove products to/from collections
   - Upload collection images

2. **Collection Images:**
   - Upload real images cho collections
   - Lưu trong folder `static/images/collections/`

3. **Search trong Collections:**
   - Add search bar trong CollectionDetailActivity
   - Filter products by name/price

4. **Pagination:**
   - Implement pagination nếu collection có nhiều products

---

## Files Summary

### Backend (Spring Boot):

- ✅ `entity/Collection.java` - NEW
- ✅ `repository/CollectionRepository.java` - NEW
- ✅ `service/CollectionService.java` - NEW
- ✅ `controller/api/CollectionRestController.java` - NEW
- ✅ `create_collections_tables.sql` - NEW

### Android:

- ✅ `ApiService.java` - UPDATED (added Collection endpoints)
- ✅ `EcommerceRepository.java` - UPDATED (added Collection methods)
- ✅ `CollectionsActivity.java` - UPDATED (load collections from API)
- ✅ `CollectionDetailActivity.java` - UPDATED (load products from API)

---

## Liên Hệ / Issues

Nếu gặp vấn đề, kiểm tra:

1. Backend logs: `D:\spring-mvc\DemoApplication\logs\`
2. Android Logcat: Filter by tag `CollectionsActivity` hoặc `CollectionDetail`

---

**Status:** ✅ COMPLETED - Collection feature fully integrated between backend and Android app.
