# LUXE Luxury Fashion UI - Setup Guide

## ✅ Đã Hoàn Thành

### 1. Layout Files (XML)

✅ `activity_home.xml` - Main home screen với hero banner, categories, products grid
✅ `item_category.xml` - Category item cho horizontal scroller
✅ `item_product.xml` - Product card cho 2-column grid
✅ `bottom_navigation_menu.xml` - Bottom navigation menu (4 items)

### 2. Drawable Resources

✅ `bottom_nav_color.xml` - Color selector cho navigation items
✅ `bg_badge.xml` - Shopping cart badge background
✅ `gradient_overlay.xml` - Gradient overlay cho hero image
✅ `ic_menu.xml` - Menu hamburger icon
✅ `ic_shopping_bag.xml` - Shopping bag icon
✅ `ic_home.xml` - Home icon
✅ `ic_search.xml` - Search icon
✅ `ic_collections.xml` - Collections icon
✅ `ic_person.xml` - Profile icon
✅ `ic_favorite_border.xml` - Favorite outline icon
✅ `ic_favorite_filled.xml` - Favorite filled icon
✅ `ic_arrow_forward.xml` - Arrow forward icon

### 3. Resource Values

✅ `colors.xml` - Updated với luxury color palette (#E0A929 primary)
✅ `strings.xml` - Added LUXE brand strings, categories, navigation labels
✅ `dimens.xml` - Comprehensive dimensions cho spacing, text sizes

### 4. Java Classes

✅ `Category.java` - Category model
✅ `CategoryAdapter.java` - RecyclerView adapter cho categories
✅ `ProductAdapter.java` - RecyclerView adapter cho products
✅ `HomeActivity.java` - Main activity implementation

---

## 🚀 Cách Sử Dụng

### Bước 1: Thêm HomeActivity vào AndroidManifest.xml

```xml
<activity
    android:name=".view.home.HomeActivity"
    android:theme="@style/Theme.EcommecerProject"
    android:exported="true" />
```

### Bước 2: Navigate từ Login thành công

Trong `LoginActivity.java` hoặc `LoginPresenterImpl.java`, sau khi login thành công:

```java
@Override
public void onLoginSuccess(LoginResponse response) {
    sessionManager.createLoginSession(response);
    Intent intent = new Intent(this, HomeActivity.class);
    startActivity(intent);
    finish();
}
```

### Bước 3: Tích hợp API Backend

Trong `HomeActivity.java`, thay mock data bằng API calls:

```java
private void loadData() {
    // Load categories từ API
    repository.getAllCategories().enqueue(new Callback<List<Category>>() {
        @Override
        public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
            if (response.isSuccessful() && response.body() != null) {
                categoryAdapter.setCategories(response.body());
            }
        }

        @Override
        public void onFailure(Call<List<Category>> call, Throwable t) {
            // Handle error
        }
    });

    // Load products từ API
    repository.getAllProducts().enqueue(new Callback<List<Product>>() {
        @Override
        public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
            if (response.isSuccessful() && response.body() != null) {
                productAdapter.setProducts(response.body());
            }
        }

        @Override
        public void onFailure(Call<List<Product>> call, Throwable t) {
            // Handle error
        }
    });
}
```

### Bước 4: Load Images với Glide

Thêm Glide dependency vào `build.gradle` (nếu chưa có):

```gradle
dependencies {
    implementation 'com.github.bumptech.glide:glide:4.15.1'
    annotationProcessor 'com.github.bumptech.glide:compiler:4.15.1'
}
```

Trong `CategoryAdapter.java`:

```java
Glide.with(itemView.getContext())
    .load(category.getImageUrl())
    .placeholder(R.drawable.placeholder_category)
    .circleCrop()
    .into(ivCategoryImage);
```

Trong `ProductAdapter.java`:

```java
Glide.with(itemView.getContext())
    .load(product.getImageUrl())
    .placeholder(R.drawable.placeholder_product)
    .into(ivProductImage);
```

---

## 🎨 Luxury UI Features

### Hero Banner

- **Height**: 480dp (9:16 aspect ratio giống Instagram story)
- **Gradient overlay**: Dark to transparent (90°)
- **CTA Button**: MaterialButton với primary color

### Categories Scroller

- **Layout**: Horizontal RecyclerView
- **Item Size**: 64dp circular images
- **Border**: 2dp normal, 4dp khi active
- **Active State**: Gold border (#E0A929)

### Products Grid

- **Layout**: 2-column GridLayoutManager
- **Card Height**: 240dp product image
- **Favorite Button**: FloatingActionButton (mini) overlay top-right
- **Price Color**: Primary gold (#E0A929)

### Bottom Navigation

- **Items**: Home, Search, Collections, Profile
- **Active Color**: #E0A929 (gold)
- **Inactive Color**: #757575 (gray)

---

## ⚙️ Customization

### Thay đổi Primary Color

Trong `colors.xml`:

```xml
<color name="luxe_primary">#E0A929</color> <!-- Màu vàng gold -->
```

### Thay đổi Hero Image

Trong `activity_home.xml`:

```xml
<ImageView
    android:id="@+id/ivHeroImage"
    android:src="@drawable/your_hero_image" />
```

### Thêm Categories mới

```java
List<Category> categories = Arrays.asList(
    new Category("1", "New", "url"),
    new Category("2", "Dresses", "url"),
    new Category("3", "Outerwear", "url"),
    new Category("4", "Shoes", "url"),
    new Category("5", "Bags", "url"),
    new Category("6", "Jewelry", "url") // NEW
);
```

---

## 📱 Testing Checklist

- [ ] HomeActivity mở được từ LoginActivity
- [ ] Hero banner hiển thị đúng với gradient overlay
- [ ] Categories scroller cuộn được ngang
- [ ] Click category item có highlight gold border
- [ ] Products grid hiển thị 2 cột
- [ ] Click favorite button toggle icon và color
- [ ] Click product item navigate đến detail
- [ ] Bottom navigation chuyển fragment đúng
- [ ] Shopping cart badge hiển thị số lượng

---

## 🐛 Troubleshooting

### Lỗi: Cannot resolve symbol 'R.layout.activity_home'

**Fix**: Clean và Rebuild project

```bash
./gradlew clean build
```

### Lỗi: RecyclerView không hiển thị items

**Fix**: Kiểm tra layout_height của RecyclerView phải là `wrap_content` hoặc specific dp

### Lỗi: Images không load

**Fix**:

1. Thêm Glide dependency
2. Thêm internet permission trong AndroidManifest.xml:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

### Lỗi: Bottom navigation không đổi màu

**Fix**: Kiểm tra `app:itemIconTint` và `app:itemTextColor` trong activity_home.xml đã set `@color/bottom_nav_color`

---

## 🎯 Next Steps

1. **Implement Search Screen**: Create SearchActivity với search bar và filters
2. **Implement Product Detail**: Create ProductDetailActivity với image carousel, size selector
3. **Implement Collections**: Create CollectionsActivity với collection grid
4. **Implement Profile**: Create ProfileActivity với user info, orders, settings
5. **Add Cart Functionality**: Implement shopping cart với add/remove items
6. **Add Favorites**: Persist favorite items với Room database hoặc API

---

## 📚 Related Documentation

- [ANDROID_API_GUIDE.md](./ANDROID_API_GUIDE.md) - API usage guide
- [SERVER_NOT_RESPONDING_FIX.md](./SERVER_NOT_RESPONDING_FIX.md) - Connection troubleshooting
- [QUICK_START.md](./QUICK_START.md) - 5-step setup guide

---

**Made with ❤️ for LUXE Luxury Fashion**
