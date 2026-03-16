# Collections Feature - Setup Guide

## Tổng Quan (Overview)

Tôi đã thiết kế và triển khai đầy đủ tính năng Collections cho ứng dụng e-commerce của bạn, dựa trên hình ảnh thiết kế bạn cung cấp. Tính năng này bao gồm:

1. **Trang Collections** - Hiển thị danh sách 6 collections (collection_1 đến collection_6)
2. **Trang Collection Detail** - Hiển thị sản phẩm trong từng collection với bộ lọc

## Files Đã Tạo

### 1. Model Class

- **Collection.java** - Model cho collection với các thuộc tính:
  - `id`: ID của collection
  - `name`: Tên collection (VD: "Summer Collections")
  - `imageUrl`: URL hình ảnh
  - `productCount`: Số lượng sản phẩm
  - `products`: Danh sách sản phẩm

### 2. Layout Files

#### activity_collections.xml

Màn hình chính hiển thị danh sách collections:

- Toolbar với tiêu đề "Collections"
- RecyclerView hiển thị grid collections
- Bottom Navigation

#### item_collection.xml

Layout cho mỗi collection item:

- Card view với bo góc
- Hình ảnh collection
- Gradient overlay
- Tên collection và số sản phẩm

#### activity_collection_detail.xml

Màn hình chi tiết collection (giống ảnh Summer Collections):

- Toolbar với search icon
- Thanh filter với các nút: Filter, Tops, Bottoms, More
- RecyclerView hiển thị grid sản phẩm (2 cột)
- Bottom Navigation

### 3. Java Classes

#### CollectionAdapter.java

Adapter cho RecyclerView collections:

- Hiển thị danh sách collections
- Xử lý click vào collection
- Interface `OnCollectionClickListener`

#### CollectionsActivity.java

Activity chính cho collections:

- Hiển thị 6 collections mẫu:
  1. Summer Collections (45 products)
  2. Winter Essentials (38 products)
  3. Spring Arrivals (52 products)
  4. Autumn Trends (41 products)
  5. Premium Selection (29 products)
  6. Best Sellers (67 products)
- Tích hợp bottom navigation
- Navigate đến CollectionDetailActivity khi click

#### CollectionDetailActivity.java

Activity hiển thị sản phẩm trong collection:

- Thanh filter: Filter, Tops, Bottoms, More
- Grid sản phẩm 2 cột
- Lọc sản phẩm theo category (Tops/Bottoms)
- Sản phẩm mẫu:
  - Silk Midi Wrap Dress ($120, 4.8★)
  - Essential Linen Shirt ($85, 4.3★)
  - Cotton Sun Dress ($95, 4.9★)
  - High-Waisted Linen Pants ($78, 4.7★)

### 4. Drawable Resources

#### ic_filter.xml

Icon cho nút Filter

#### ic_more.xml

Icon cho nút More (3 chấm dọc)

#### gradient_overlay.xml

Gradient tối cho overlay trên hình collection

### 5. Strings Resources

Đã thêm vào `strings.xml`:

```xml
<string name="collections_title">Collections</string>
<string name="collection_image">Collection Image</string>
<string name="products_count">%d Products</string>
<string name="summer_collections">Summer Collections</string>
<string name="winter_essentials">Winter Essentials</string>
<string name="spring_arrivals">Spring Arrivals</string>
<string name="autumn_trends">Autumn Trends</string>
<string name="premium_selection">Premium Selection</string>
<string name="best_sellers">Best Sellers</string>
```

### 6. AndroidManifest.xml

Đã đăng ký 2 activities:

- `CollectionsActivity`
- `CollectionDetailActivity`

## Navigation Integration

### Từ HomeActivity:

1. **Shop Collection Button** → CollectionsActivity
2. **Bottom Navigation "Collections"** → CollectionsActivity

### Từ CollectionsActivity:

- Click vào collection → CollectionDetailActivity

### Từ CollectionDetailActivity:

- Bottom Navigation → Navigate to other screens

## Cách Sử Dụng

### 1. Rebuild Project

```bash
./gradlew clean build
```

### 2. Test Navigation

- Mở ứng dụng
- Từ Home screen, click "Shop the Collection" hoặc tab "Collections" ở bottom nav
- Xem danh sách 6 collections
- Click vào bất kỳ collection nào để xem chi tiết
- Thử filter bằng Tops/Bottoms

### 3. Tùy Chỉnh Collections

#### Thêm/Sửa Collections:

Trong `CollectionsActivity.java`, phương thức `loadCollections()`:

```java
collections.add(new Collection("7", "Your Collection Name",
    "https://your-image-url.jpg", 99));
```

#### Thêm Sản Phẩm:

Trong `CollectionDetailActivity.java`, phương thức `loadProducts()`:

```java
Product p7 = new Product("7", "Product Name", "Category", 199.0, "");
p7.setRating(4.8);
products.add(p7);
```

## Tính Năng Đã Triển Khai

✅ Grid layout cho collections (1 cột, có thể tùy chỉnh)
✅ Collection detail với product grid (2 cột)
✅ Filter bar với Tops/Bottoms
✅ Bottom navigation integration
✅ Smooth navigation giữa các màn hình
✅ Responsive design
✅ Material Design components

## Các Tính Năng Cần Bổ Sung (TODO)

### High Priority:

1. **Tích hợp API** - Load collections và products từ server
2. **Load hình ảnh** - Sử dụng Glide/Picasso để load images từ URL
3. **Filter Dialog** - Tạo dialog đầy đủ cho filter (price, size, color)
4. **Product Detail** - Tạo màn hình chi tiết sản phẩm

### Medium Priority:

5. **Favorites** - Lưu sản phẩm yêu thích
6. **Search trong Collection** - Tìm kiếm sản phẩm trong collection
7. **Sort Options** - Sắp xếp theo giá, rating, tên
8. **Empty State** - UI khi collection không có sản phẩm

### Low Priority:

9. **Animation** - Thêm transitions giữa các màn hình
10. **Shimmer Effect** - Loading skeleton cho UX tốt hơn

## Màu Sắc & Theme

Design sử dụng LUXE theme có sẵn:

- Primary: `#E0A929` (Gold)
- Background: `#F8F7F6` (Light gray)
- Text Primary: `#1A1A1A`
- Text Secondary: `#666666`

## Notes

- Collections hiện đang dùng dữ liệu mẫu (mock data)
- Cần tích hợp API để load dữ liệu thực
- Icon và images hiện dùng placeholders
- Filter chỉ hoạt động với Tops/Bottoms categories

## Liên Hệ Support

Nếu cần sửa đổi hoặc thêm tính năng, hãy cho tôi biết!
