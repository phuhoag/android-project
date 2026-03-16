# Category Feature - Hướng Dẫn Tích Hợp

## 📋 Tổng Quan

Tính năng Category hiển thị danh mục sản phẩm trên trang Home, với khả năng:

- Hiển thị danh sách categories từ backend API
- Lọc sản phẩm theo category được chọn
- Tích hợp đầy đủ MVP pattern
- Hỗ trợ CRUD operations cho admin

## 🚀 Cài Đặt

### 1. Cấu Hình Database

Chạy SQL script để tạo bảng categories:

```bash
cd backend-springboot
mysql -u root -p ecommerce < category-schema.sql
```

Hoặc chạy trực tiếp trong MySQL:

```sql
source D:/ecommecerproject/backend-springboot/category-schema.sql;
```

### 2. Kiểm Tra Backend

Khởi động Spring Boot server:

```bash
cd backend-springboot
.\build.bat
```

Hoặc sử dụng Maven:

```bash
mvn spring-boot:run
```

### 3. Test API Endpoints

#### Get All Categories

```bash
curl http://localhost:8080/api/categories
```

#### Initialize Default Categories

```bash
curl -X POST http://localhost:8080/api/categories/initialize
```

#### Get Category by ID

```bash
curl http://localhost:8080/api/categories/1
```

## 📱 Cấu Hình Android App

### 1. Cập Nhật BASE_URL

Mở file `Constants.java` và chọn BASE_URL phù hợp:

```java
// Emulator
public static final String BASE_URL = "http://10.0.2.2:8080/";

// Hoặc Device thật (sử dụng IP của bạn)
public static final String BASE_URL = "http://192.168.56.1:8080/";
```

### 2. Rebuild Project

Sau khi thay đổi BASE_URL:

**Android Studio**: `Build → Rebuild Project`

## 🎯 Các Tệp Đã Tạo/Cập Nhật

### Backend (Spring Boot)

**Mới tạo:**

- ✅ `Category.java` - Entity class
- ✅ `CategoryRepository.java` - JPA Repository
- ✅ `CategoryService.java` - Business logic
- ✅ `CategoryController.java` - REST API endpoints
- ✅ `category-schema.sql` - Database schema

### Android (Frontend)

**Mới tạo:**

- ✅ `CategoryRepository.java` - Data layer interface
- ✅ `CategoryRepositoryImpl.java` - API implementation

**Đã cập nhật:**

- ✅ `HomeView.java` - Added showCategories()
- ✅ `HomePresenter.java` - Added loadCategories()
- ✅ `HomePresenterImpl.java` - Implemented category loading
- ✅ `HomeActivity.java` - Integrated API and MVP pattern

**Đã tồn tại (không thay đổi):**

- ✅ `Category.java` (Model)
- ✅ `CategoryAdapter.java` (Adapter)
- ✅ `ApiService.java` (Category endpoints đã có sẵn)

## 🔌 API Endpoints

### Public Endpoints

| Method | Endpoint                      | Description                             |
| ------ | ----------------------------- | --------------------------------------- |
| GET    | `/api/categories`             | Get all active categories               |
| GET    | `/api/categories/all`         | Get all categories (including inactive) |
| GET    | `/api/categories/{id}`        | Get category by ID                      |
| GET    | `/api/categories/name/{name}` | Get category by name                    |
| POST   | `/api/categories/initialize`  | Initialize default categories           |

### Admin Endpoints

| Method | Endpoint               | Description         |
| ------ | ---------------------- | ------------------- |
| POST   | `/api/categories`      | Create new category |
| PUT    | `/api/categories/{id}` | Update category     |
| DELETE | `/api/categories/{id}` | Delete category     |

## 📊 Database Schema

```sql
CREATE TABLE categories (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE,
    image_url VARCHAR(255),
    display_order INT DEFAULT 0,
    active BOOLEAN DEFAULT TRUE,
    description VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

## 🧪 Testing

### 1. Test Backend API

Sử dụng Postman hoặc curl:

```bash
# Get categories
curl http://localhost:8080/api/categories

# Initialize default data
curl -X POST http://localhost:8080/api/categories/initialize

# Create new category
curl -X POST http://localhost:8080/api/categories \
  -H "Content-Type: application/json" \
  -d '{"name":"Accessories","imageUrl":"accessories_img","displayOrder":6,"active":true}'
```

### 2. Test Android App

1. Khởi động backend server
2. Cấu hình đúng BASE_URL trong Constants.java
3. Rebuild và chạy Android app
4. Mở Home screen để xem categories

## 🔍 Troubleshooting

### Categories không hiển thị

**Kiểm tra:**

1. **Backend chạy chưa?**

   ```bash
   curl http://localhost:8080/api/categories
   ```

2. **Database có dữ liệu chưa?**

   ```sql
   SELECT * FROM categories;
   ```

3. **BASE_URL đúng chưa?**
   - Emulator: `http://10.0.2.2:8080/`
   - Device thật: `http://YOUR_PC_IP:8080/`

4. **Kiểm tra Android Logcat:**
   ```
   Tag: CategoryRepository
   Level: Error
   ```

### Connection refused

**Giải pháp:**

1. Kiểm tra firewall Windows
2. Đảm bảo PC và device cùng mạng WiFi
3. Ping để test kết nối:
   ```bash
   ping 192.168.56.1
   ```

### Categories API returns empty

**Khởi tạo dữ liệu:**

```bash
curl -X POST http://localhost:8080/api/categories/initialize
```

## 📝 Cách Sử Dụng

### Load Categories trong Activity

```java
public class HomeActivity extends AppCompatActivity implements HomeView {
    private HomePresenter presenter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize presenter
        presenter = new HomePresenterImpl(
            ProductRepositoryImpl.getInstance(),
            CategoryRepositoryImpl.getInstance()
        );
        presenter.attachView(this);

        // Load categories
        presenter.loadCategories();
    }

    @Override
    public void showCategories(List<Category> categories) {
        categoryAdapter.setCategories(categories);
    }
}
```

### Filter Products by Category

```java
private void handleCategoryClick(Category category) {
    selectedCategory = category.getName();
    presenter.loadProductsByCategory(selectedCategory);
}
```

## 🎨 Customization

### Thêm Category Mới

**Backend:**

```bash
curl -X POST http://localhost:8080/api/categories \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Jewelry",
    "imageUrl": "jewelry_img",
    "displayOrder": 6,
    "active": true,
    "description": "Beautiful jewelry collection"
  }'
```

**Android:** Category sẽ tự động hiển thị sau khi thêm vào backend.

### Thay Đổi Display Order

```bash
curl -X PUT http://localhost:8080/api/categories/1 \
  -H "Content-Type: application/json" \
  -d '{"displayOrder": 10}'
```

## 🔐 Security Notes

- Category endpoints hiện tại là PUBLIC
- Để production, nên bảo vệ POST/PUT/DELETE endpoints
- Chỉ cho phép admin thực hiện CRUD operations
- Implement authentication/authorization

## 📚 Tài Liệu Tham Khảo

- Spring Boot JPA: https://spring.io/projects/spring-data-jpa
- Retrofit: https://square.github.io/retrofit/
- RecyclerView: https://developer.android.com/guide/topics/ui/layout/recyclerview

## ✅ Checklist

- [x] Category entity tạo xong
- [x] Database schema có sẵn
- [x] Backend API endpoints hoạt động
- [x] Android repository layer tích hợp
- [x] HomeActivity sử dụng API
- [x] MVP pattern implemented
- [ ] Product filtering by category (cần backend products API)
- [ ] Category images từ server
- [ ] Admin panel để quản lý categories

## 🎯 Bước Tiếp Theo

1. ✅ Tạo Categories API ← **Đã xong**
2. 🔄 Tạo Products API (để lọc theo category)
3. 📦 Upload category images lên server
4. 🛡️ Add authentication
5. 🎨 Admin panel để quản lý categories

## 🆘 Hỗ Trợ

Nếu gặp vấn đề:

1. Check logs: Backend console và Android Logcat
2. Test API riêng với Postman/curl
3. Kiểm tra network connectivity
4. Verify database có dữ liệu

---

**Lưu ý:** Hiện tại products vẫn dùng mock data. Khi có Products API từ backend, sẽ cập nhật HomeActivity để load products theo category thực sự.
