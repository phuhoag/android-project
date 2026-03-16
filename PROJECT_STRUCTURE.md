# Cấu trúc dự án E-commerce Android - MVP Pattern

## 📁 Cấu trúc thư mục

```
com.example.ecommecer_project/
│
├── base/                           # Các class cơ sở cho MVP
│   ├── BaseView.java              # Interface cơ bản cho tất cả View
│   ├── BasePresenter.java         # Interface cơ bản cho tất cả Presenter
│   ├── BasePresenterImpl.java     # Implementation cơ bản của Presenter
│   └── BaseActivity.java          # Activity cơ bản kế thừa cho các Activity khác
│
├── model/                         # Các model/entity classes
│   ├── Product.java              # Model sản phẩm
│   ├── User.java                 # Model người dùng
│   ├── Cart.java                 # Model giỏ hàng
│   ├── CartItem.java             # Model item trong giỏ hàng
│   └── Order.java                # Model đơn hàng
│
├── view/                          # View interfaces và implementations
│   └── home/
│       └── HomeView.java         # Interface cho Home screen
│
├── presenter/                     # Presenter interfaces và implementations
│   └── home/
│       ├── HomePresenter.java    # Interface cho Home presenter
│       └── HomePresenterImpl.java # Implementation của Home presenter
│
├── data/                          # Data layer
│   ├── repository/               # Repository pattern
│   │   ├── ProductRepository.java       # Interface repository sản phẩm
│   │   ├── ProductRepositoryImpl.java   # Implementation repository sản phẩm
│   │   └── UserRepository.java          # Interface repository người dùng
│   │
│   └── local/                    # Local data sources
│       └── SharedPreferencesManager.java # Quản lý SharedPreferences
│
├── util/                          # Utility classes
│   ├── Constants.java            # Các hằng số của app
│   └── ValidationUtils.java      # Các phương thức validation
│
└── MainActivity.java              # Main activity

```

## 🏗️ Kiến trúc MVP (Model-View-Presenter)

### 1. **Model**

- Chứa business logic và data models
- Xử lý dữ liệu từ API, database, hoặc local storage
- Các class: Product, User, Cart, Order, CartItem

### 2. **View**

- Interface định nghĩa các phương thức để update UI
- Activity/Fragment implement View interface
- Chỉ quan tâm đến việc hiển thị dữ liệu
- Gọi Presenter khi có user interaction

### 3. **Presenter**

- Trung gian giữa View và Model
- Xử lý business logic
- Gọi Model để lấy dữ liệu
- Update View với dữ liệu từ Model
- Sử dụng WeakReference để tránh memory leak

## 📋 Các thành phần chính

### Base Classes

- **BaseView**: Interface cơ bản với các phương thức: showLoading(), hideLoading(), showError(), showMessage()
- **BasePresenter**: Interface quản lý lifecycle của View (attach/detach)
- **BasePresenterImpl**: Implementation với WeakReference để tránh memory leak
- **BaseActivity**: Activity cơ bản tích hợp lifecycle của Presenter

### Repository Pattern

- Tách biệt data sources khỏi business logic
- Dễ dàng thay đổi nguồn dữ liệu (API, Database, Mock)
- ProductRepository: Quản lý dữ liệu sản phẩm
- UserRepository: Quản lý dữ liệu người dùng

### Models

- **Product**: Thông tin sản phẩm (id, name, price, image, category, stock, rating)
- **User**: Thông tin người dùng (id, name, email, phone, address)
- **Cart**: Giỏ hàng với các phương thức add, remove, calculate total
- **CartItem**: Item trong giỏ hàng
- **Order**: Đơn hàng với status tracking

## 🚀 Cách sử dụng

### Tạo một màn hình mới (ví dụ: Product Detail)

1. **Tạo View Interface**

```java
public interface ProductDetailView extends BaseView {
    void showProduct(Product product);
    void showAddToCartSuccess();
}
```

2. **Tạo Presenter Interface**

```java
public interface ProductDetailPresenter extends BasePresenter<ProductDetailView> {
    void loadProduct(String productId);
    void addToCart(Product product, int quantity);
}
```

3. **Implement Presenter**

```java
public class ProductDetailPresenterImpl extends BasePresenterImpl<ProductDetailView>
    implements ProductDetailPresenter {
    // Implementation
}
```

4. **Tạo Activity**

```java
public class ProductDetailActivity extends BaseActivity<ProductDetailPresenter>
    implements ProductDetailView {

    @Override
    protected ProductDetailPresenter createPresenter() {
        return new ProductDetailPresenterImpl(ProductRepositoryImpl.getInstance());
    }

    @Override
    public void showProduct(Product product) {
        // Update UI
    }
}
```

## 🔄 Luồng hoạt động

1. User thao tác trên View (Activity/Fragment)
2. View gọi phương thức của Presenter
3. Presenter gọi Repository để lấy/xử lý dữ liệu
4. Repository trả về dữ liệu qua callback
5. Presenter xử lý và update View
6. View hiển thị dữ liệu cho user

## 📝 Các màn hình cần triển khai tiếp

- [ ] Splash Screen
- [ ] Login/Register
- [ ] Home (Product List) ✓ (đã có presenter)
- [ ] Product Detail
- [ ] Shopping Cart
- [ ] Checkout
- [ ] Order History
- [ ] User Profile
- [ ] Search
- [ ] Categories

## 🛠️ Dependencies cần thêm (tùy chọn)

```gradle
// Retrofit for API calls
implementation 'com.squareup.retrofit2:retrofit:2.9.0'
implementation 'com.squareup.retrofit2:converter-gson:2.9.0'

// Image loading
implementation 'com.github.bumptech.glide:glide:4.15.1'

// RecyclerView
implementation 'androidx.recyclerview:recyclerview:1.3.0'

// Material Design
implementation 'com.google.android.material:material:1.9.0'
```

## ✅ Best Practices

1. **Separation of Concerns**: Mỗi layer có trách nhiệm riêng
2. **Testability**: Dễ dàng unit test Presenter và Repository
3. **Memory Safety**: Sử dụng WeakReference trong Presenter
4. **Lifecycle Management**: Attach/detach View theo lifecycle
5. **Error Handling**: Xử lý lỗi thống nhất qua BaseView

## 📚 Tài liệu tham khảo

- MVP Pattern: https://en.wikipedia.org/wiki/Model%E2%80%93view%E2%80%93presenter
- Android Architecture: https://developer.android.com/topic/architecture
- Repository Pattern: https://developer.android.com/codelabs/basic-android-kotlin-training-repository-pattern
