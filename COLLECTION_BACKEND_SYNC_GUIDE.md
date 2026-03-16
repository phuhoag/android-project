# 🔄 Hướng Dẫn Đồng Bộ Collections: Spring Boot ↔️ Android

**Ngày:** 10/3/2026  
**Spring Boot Project:** `D:\spring-mvc\DemoApplication`  
**Android Project:** `D:\ecommecerproject`

---

## 📋 TÓM TẮT VẤN ĐỀ

### Hiện Tại:
- ✅ Android đã có UI Collections hoàn chỉnh
- ✅ Android đã có API call `getAllCollections()`
- ❌ Spring Boot CHƯA có API `/api/collections`
- ❌ Khi thêm sản phẩm vào collection trên web → Android không thấy

### Mục Tiêu:
Tạo API Collections trong Spring Boot để Android có thể:
1. Load danh sách collections từ database
2. Load products trong mỗi collection
3. Tự động cập nhật khi admin thêm sản phẩm vào collection trên web

---

## 🎯 PHẦN 1: TẠO API COLLECTIONS TRONG SPRING BOOT

### Bước 1: Tạo Entity `Collection.java`

📁 **File:** `src/main/java/com/example/demo/entity/Collection.java`

```java
package com.example.demo.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "collections")
public class Collection {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(length = 500)
    private String description;
    
    @Column(name = "image_url", length = 500)
    private String imageUrl;
    
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "collection_products",
        joinColumns = @JoinColumn(name = "collection_id"),
        inverseJoinColumns = @JoinColumn(name = "product_id")
    )
    private List<Product> products = new ArrayList<>();
    
    // Constructors
    public Collection() {}
    
    public Collection(String name, String description, String imageUrl) {
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    public List<Product> getProducts() {
        return products;
    }
    
    public void setProducts(List<Product> products) {
        this.products = products;
    }
    
    public int getProductCount() {
        return products != null ? products.size() : 0;
    }
}
```

---

### Bước 2: Tạo Repository `CollectionRepository.java`

📁 **File:** `src/main/java/com/example/demo/repository/CollectionRepository.java`

```java
package com.example.demo.repository;

import com.example.demo.entity.Collection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CollectionRepository extends JpaRepository<Collection, Long> {
    
    // Tìm collection theo tên
    Optional<Collection> findByName(String name);
    
    // Tìm collections có chứa product cụ thể
    @Query("SELECT c FROM Collection c JOIN c.products p WHERE p.id = :productId")
    List<Collection> findByProductId(Long productId);
    
    // Load collection với products (eager loading)
    @Query("SELECT DISTINCT c FROM Collection c LEFT JOIN FETCH c.products WHERE c.id = :id")
    Optional<Collection> findByIdWithProducts(Long id);
}
```

---

### Bước 3: Tạo DTO `CollectionDTO.java`

📁 **File:** `src/main/java/com/example/demo/dto/CollectionDTO.java`

```java
package com.example.demo.dto;

import com.example.demo.entity.Collection;
import com.example.demo.entity.Product;

import java.util.List;
import java.util.stream.Collectors;

public class CollectionDTO {
    private String id;
    private String name;
    private String imageUrl;
    private int productCount;
    private List<ProductDTO> products;
    
    // Constructor từ Entity
    public CollectionDTO(Collection collection) {
        this.id = String.valueOf(collection.getId());
        this.name = collection.getName();
        this.imageUrl = collection.getImageUrl();
        this.productCount = collection.getProductCount();
    }
    
    // Constructor với products
    public CollectionDTO(Collection collection, boolean includeProducts) {
        this(collection);
        if (includeProducts && collection.getProducts() != null) {
            this.products = collection.getProducts().stream()
                .map(ProductDTO::new)
                .collect(Collectors.toList());
        }
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    public int getProductCount() {
        return productCount;
    }
    
    public void setProductCount(int productCount) {
        this.productCount = productCount;
    }
    
    public List<ProductDTO> getProducts() {
        return products;
    }
    
    public void setProducts(List<ProductDTO> products) {
        this.products = products;
    }
    
    // Nested ProductDTO class
    public static class ProductDTO {
        private String id;
        private String name;
        private String imageUrl;
        private double price;
        private String category;
        
        public ProductDTO(Product product) {
            this.id = String.valueOf(product.getId());
            this.name = product.getName();
            this.imageUrl = product.getImageUrl();
            this.price = product.getPrice();
            this.category = product.getCategory();
        }
        
        // Getters and Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getImageUrl() { return imageUrl; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
        public double getPrice() { return price; }
        public void setPrice(double price) { this.price = price; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
    }
}
```

---

### Bước 4: Tạo Service `CollectionService.java`

📁 **File:** `src/main/java/com/example/demo/service/CollectionService.java`

```java
package com.example.demo.service;

import com.example.demo.entity.Collection;
import com.example.demo.entity.Product;
import com.example.demo.repository.CollectionRepository;
import com.example.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CollectionService {
    
    @Autowired
    private CollectionRepository collectionRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    // Lấy tất cả collections
    public List<Collection> getAllCollections() {
        return collectionRepository.findAll();
    }
    
    // Lấy collection theo ID
    public Optional<Collection> getCollectionById(Long id) {
        return collectionRepository.findById(id);
    }
    
    // Lấy collection với products
    public Optional<Collection> getCollectionWithProducts(Long id) {
        return collectionRepository.findByIdWithProducts(id);
    }
    
    // Lấy products trong collection
    public List<Product> getCollectionProducts(Long collectionId) {
        Optional<Collection> collection = collectionRepository.findByIdWithProducts(collectionId);
        return collection.map(Collection::getProducts).orElse(List.of());
    }
    
    // Tạo collection mới
    public Collection createCollection(Collection collection) {
        return collectionRepository.save(collection);
    }
    
    // Thêm product vào collection
    public Collection addProductToCollection(Long collectionId, Long productId) {
        Optional<Collection> collectionOpt = collectionRepository.findById(collectionId);
        Optional<Product> productOpt = productRepository.findById(productId);
        
        if (collectionOpt.isPresent() && productOpt.isPresent()) {
            Collection collection = collectionOpt.get();
            Product product = productOpt.get();
            
            if (!collection.getProducts().contains(product)) {
                collection.getProducts().add(product);
                return collectionRepository.save(collection);
            }
        }
        return null;
    }
    
    // Xóa product khỏi collection
    public Collection removeProductFromCollection(Long collectionId, Long productId) {
        Optional<Collection> collectionOpt = collectionRepository.findById(collectionId);
        
        if (collectionOpt.isPresent()) {
            Collection collection = collectionOpt.get();
            collection.getProducts().removeIf(p -> p.getId().equals(productId));
            return collectionRepository.save(collection);
        }
        return null;
    }
    
    // Xóa collection
    public void deleteCollection(Long id) {
        collectionRepository.deleteById(id);
    }
}
```

---

### Bước 5: Tạo Controller `CollectionController.java`

📁 **File:** `src/main/java/com/example/demo/controller/CollectionController.java`

```java
package com.example.demo.controller;

import com.example.demo.dto.CollectionDTO;
import com.example.demo.entity.Collection;
import com.example.demo.entity.Product;
import com.example.demo.service.CollectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/collections")
@CrossOrigin(origins = "*") // Cho phép Android truy cập
public class CollectionController {
    
    @Autowired
    private CollectionService collectionService;
    
    /**
     * GET /api/collections
     * Lấy tất cả collections (không include products để tối ưu)
     */
    @GetMapping
    public ResponseEntity<List<CollectionDTO>> getAllCollections() {
        List<Collection> collections = collectionService.getAllCollections();
        List<CollectionDTO> dtos = collections.stream()
            .map(c -> new CollectionDTO(c))
            .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
    
    /**
     * GET /api/collections/{id}
     * Lấy collection theo ID (include products)
     */
    @GetMapping("/{id}")
    public ResponseEntity<CollectionDTO> getCollectionById(@PathVariable Long id) {
        Optional<Collection> collection = collectionService.getCollectionWithProducts(id);
        
        if (collection.isPresent()) {
            CollectionDTO dto = new CollectionDTO(collection.get(), true);
            return ResponseEntity.ok(dto);
        }
        return ResponseEntity.notFound().build();
    }
    
    /**
     * GET /api/collections/{id}/products
     * Lấy danh sách products trong collection
     */
    @GetMapping("/{id}/products")
    public ResponseEntity<List<Product>> getCollectionProducts(@PathVariable Long id) {
        List<Product> products = collectionService.getCollectionProducts(id);
        return ResponseEntity.ok(products);
    }
    
    /**
     * POST /api/collections
     * Tạo collection mới (Admin only)
     */
    @PostMapping
    public ResponseEntity<CollectionDTO> createCollection(@RequestBody Collection collection) {
        Collection saved = collectionService.createCollection(collection);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new CollectionDTO(saved));
    }
    
    /**
     * POST /api/collections/{collectionId}/products/{productId}
     * Thêm product vào collection (Admin only)
     */
    @PostMapping("/{collectionId}/products/{productId}")
    public ResponseEntity<CollectionDTO> addProductToCollection(
            @PathVariable Long collectionId,
            @PathVariable Long productId) {
        
        Collection updated = collectionService.addProductToCollection(collectionId, productId);
        
        if (updated != null) {
            return ResponseEntity.ok(new CollectionDTO(updated, true));
        }
        return ResponseEntity.notFound().build();
    }
    
    /**
     * DELETE /api/collections/{collectionId}/products/{productId}
     * Xóa product khỏi collection (Admin only)
     */
    @DeleteMapping("/{collectionId}/products/{productId}")
    public ResponseEntity<CollectionDTO> removeProductFromCollection(
            @PathVariable Long collectionId,
            @PathVariable Long productId) {
        
        Collection updated = collectionService.removeProductFromCollection(collectionId, productId);
        
        if (updated != null) {
            return ResponseEntity.ok(new CollectionDTO(updated, true));
        }
        return ResponseEntity.notFound().build();
    }
    
    /**
     * DELETE /api/collections/{id}
     * Xóa collection (Admin only)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCollection(@PathVariable Long id) {
        collectionService.deleteCollection(id);
        return ResponseEntity.noContent().build();
    }
}
```

---

## 🗄️ PHẦN 2: TẠO DATABASE TABLES

### Chạy SQL trong MySQL Workbench:

```sql
-- Tạo bảng collections
CREATE TABLE IF NOT EXISTS collections (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description VARCHAR(500),
    image_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Tạo bảng trung gian collection_products (Many-to-Many)
CREATE TABLE IF NOT EXISTS collection_products (
    collection_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (collection_id, product_id),
    FOREIGN KEY (collection_id) REFERENCES collections(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

-- Insert dữ liệu mẫu
INSERT INTO collections (name, description, image_url) VALUES
('Summer Collections', 'Bộ sưu tập mùa hè 2026', 'https://example.com/summer.jpg'),
('Winter Essentials', 'Thiết yếu mùa đông', 'https://example.com/winter.jpg'),
('Spring Arrivals', 'Hàng mới mùa xuân', 'https://example.com/spring.jpg'),
('Autumn Trends', 'xu hướng mùa thu', 'https://example.com/autumn.jpg'),
('Premium Selection', 'Lựa chọn cao cấp', 'https://example.com/premium.jpg'),
('Best Sellers', 'Bán chạy nhất', 'https://example.com/bestsellers.jpg');

-- Thêm products vào collection (giả sử bạn có product IDs từ 1-10)
INSERT INTO collection_products (collection_id, product_id) VALUES
-- Summer Collections (collection_id = 1)
(1, 1), (1, 2), (1, 3), (1, 4),
-- Winter Essentials (collection_id = 2)
(2, 5), (2, 6), (2, 7),
-- Spring Arrivals (collection_id = 3)
(3, 1), (3, 3), (3, 5), (3, 7),
-- Best Sellers (collection_id = 6)
(6, 1), (6, 2), (6, 5), (6, 8);
```

---

## 🧪 PHẦN 3: TEST API BẰNG POSTMAN

### 1. Test Get All Collections
```
GET http://localhost:8080/api/collections
```

**Response mong đợi:**
```json
[
  {
    "id": "1",
    "name": "Summer Collections",
    "imageUrl": "https://example.com/summer.jpg",
    "productCount": 4,
    "products": null
  },
  {
    "id": "2",
    "name": "Winter Essentials",
    "imageUrl": "https://example.com/winter.jpg",
    "productCount": 3,
    "products": null
  }
]
```

### 2. Test Get Collection By ID (with products)
```
GET http://localhost:8080/api/collections/1
```

**Response mong đợi:**
```json
{
  "id": "1",
  "name": "Summer Collections",
  "imageUrl": "https://example.com/summer.jpg",
  "productCount": 4,
  "products": [
    {
      "id": "1",
      "name": "Product 1",
      "imageUrl": "...",
      "price": 99.99,
      "category": "Tops"
    }
  ]
}
```

### 3. Test Get Products in Collection
```
GET http://localhost:8080/api/collections/1/products
```

### 4. Test Add Product to Collection (Admin)
```
POST http://localhost:8080/api/collections/1/products/5
```

---

## 📱 PHẦN 4: ANDROID ĐÃ SẴN SÀNG

### Android đã có đầy đủ:

✅ **Model:** `Collection.java`
✅ **API Service:** `ApiService.getAllCollections()`
✅ **Repository:** `EcommerceRepository.getAllCollections()`
✅ **Activity:** `CollectionsActivity.java` (đã fix lỗi)
✅ **Adapter:** `CollectionAdapter.java`

### Android sẽ tự động load khi:
1. Mở màn hình Collections
2. `onResume()` được gọi (quay lại từ màn hình khác)

---

## 🔧 PHẦN 5: KIỂM TRA ĐỒNG BỘ

### Test Flow:

1. **Khởi động Spring Boot:**
   ```bash
   cd D:\spring-mvc\DemoApplication
   ./mvnw spring-boot:run
   ```

2. **Test API trong browser:**
   ```
   http://localhost:8080/api/collections
   ```

3. **Chạy Android App:**
   - Đảm bảo `Constants.BASE_URL` đúng (10.0.2.2:8080 cho emulator)
   - Mở màn hình Collections
   - Kiểm tra Logcat: `"Loaded X collections from API"`

4. **Test thêm product vào collection:**
   - Dùng Postman: `POST http://localhost:8080/api/collections/1/products/9`
   - Quay lại Android → Pull to refresh hoặc thoát/vào lại
   - Product mới sẽ xuất hiện!

---

## 🎯 PHẦN 6: XỬ LÝ VẤN ĐỀ THƯỜNG GẶP

### Lỗi 1: Cannot resolve symbol 'Collection'
**Giải pháp:** Đảm bảo import đúng:
```java
import com.example.ecommecer_project.model.Collection;
```

### Lỗi 2: Android không load được từ API
**Kiểm tra:**
1. Spring Boot đã chạy chưa? → `http://localhost:8080/api/collections`
2. BASE_URL đúng chưa?
   - Emulator: `http://10.0.2.2:8080/`
   - Device thật: `http://192.168.x.x:8080/`
3. CORS đã bật chưa? → `@CrossOrigin(origins = "*")` trong Controller

### Lỗi 3: Response trả về nhưng Android không hiển thị
**Debug:**
```java
Log.d(TAG, "Response body: " + response.body());
Log.d(TAG, "Collections size: " + response.body().size());
```

### Lỗi 4: Database error - Table doesn't exist
**Giải pháp:**
- Chạy lại SQL script tạo bảng `collections` và `collection_products`
- Hoặc set trong `application.properties`:
```properties
spring.jpa.hibernate.ddl-auto=update
```

---

## 📊 KẾT QUẢ MONG ĐỢI

Sau khi hoàn thành:

1. ✅ Spring Boot có API `/api/collections` hoạt động
2. ✅ Android load được danh sách collections từ database
3. ✅ Khi admin thêm product vào collection trên web → Android tự động thấy khi refresh
4. ✅ Collection hiển thị đúng số lượng products
5. ✅ Click vào collection → xem chi tiết products

---

## 📝 CHECKLIST THỰC HIỆN

### Spring Boot Backend:
- [ ] Tạo `Collection.java` entity
- [ ] Tạo `CollectionRepository.java`
- [ ] Tạo `CollectionDTO.java`
- [ ] Tạo `CollectionService.java`
- [ ] Tạo `CollectionController.java`
- [ ] Chạy SQL script tạo tables
- [ ] Insert dữ liệu mẫu
- [ ] Test API bằng Postman

### Android App:
- [x] `Collection.java` model - ĐÃ CÓ
- [x] `ApiService.getAllCollections()` - ĐÃ CÓ
- [x] `EcommerceRepository` - ĐÃ CÓ
- [x] `CollectionsActivity` - ĐÃ FIX
- [ ] Test trên emulator/device
- [ ] Kiểm tra Logcat logs
- [ ] Test refresh collections

### Integration Test:
- [ ] API returns data successfully
- [ ] Android loads data from API
- [ ] Add product on web → Android sees it
- [ ] Remove product on web → Android updates
- [ ] Handle offline gracefully (fallback data)

---

## 🚀 NEXT STEPS

Sau khi Collections hoạt động:

1. **Thêm trang Admin quản lý Collections** trên web Spring Boot
2. **Thêm tính năng Upload ảnh** cho collections
3. **Thêm filter/sort** trong CollectionDetailActivity
4. **Cache collections** trong Android để tải nhanh hơn
5. **Push notification** khi có collection mới

---

**🎉 HOÀN THÀNH!**

Nếu có lỗi, kiểm tra:
1. Logcat trong Android Studio
2. Console log trong Spring Boot
3. Network tab trong Android Profiler
4. Postman test API trước

