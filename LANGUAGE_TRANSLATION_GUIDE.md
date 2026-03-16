# Hướng dẫn chuyển đổi ngôn ngữ ứng dụng

## ✅ Hoàn thành: Hỗ trợ tiếng Việt

### 📁 Cấu trúc file đã tạo

```
app/src/main/res/
├── values/              (English - mặc định)
│   └── strings.xml
└── values-vi/           (Tiếng Việt - MỚI)
    └── strings.xml
```

---

## 🌍 Cách hoạt động

Android tự động sử dụng ngôn ngữ dựa trên **cài đặt hệ thống** của thiết bị:

1. **Thiết bị cài ngôn ngữ Tiếng Việt** → App hiển thị tiếng Việt
2. **Thiết bị cài ngôn ngữ Tiếng Anh** → App hiển thị tiếng Anh
3. **Thiết bị cài ngôn ngữ khác** → App hiển thị tiếng Anh (fallback)

---

## 🔧 Cách thay đổi ngôn ngữ trên thiết bị/emulator

### Trên Android Emulator (AVD):

1. Mở **Settings** (Cài đặt)
2. Chọn **System** > **Languages and input** (Ngôn ngữ và nhập liệu)
3. Chọn **Languages** > **Add a language** (Thêm ngôn ngữ)
4. Chọn **Tiếng Việt (Việt Nam)** / **Vietnamese (Vietnam)**
5. Kéo **Tiếng Việt** lên đầu danh sách (#1)
6. Quay lại app → **Reload** hoặc **Restart app**

### Trên thiết bị thật:

1. **Settings** > **System** > **Languages & input**
2. Thêm **Tiếng Việt** nếu chưa có
3. Đặt làm ngôn ngữ chính
4. Khởi động lại hoặc mở lại app

---

## 📋 Các chuỗi đã dịch

### ✅ Đã dịch (152 chuỗi):

- Login/Register screens
- Validation messages
- Navigation labels
- Profile screens
- Cart screens
- Search screens
- Collections screens
- Settings & Help
- Error messages

**Chi tiết xem**: `app/src/main/res/values-vi/strings.xml`

---

## 🎯 Hướng dẫn tích hợp thêm ngôn ngữ

Nếu muốn thêm ngôn ngữ khác (Tiếng Trung, Tiếng Nhật, vv), làm theo:

### Bước 1: Tạo thư mục

```
app/src/main/res/values-zh/    (Tiếng Trung)
app/src/main/res/values-ja/    (Tiếng Nhật)
app/src/main/res/values-fr/    (Tiếng Pháp)
```

### Bước 2: Sao chép strings.xml

Copy file từ `values/strings.xml` vào thư mục mới

### Bước 3: Dịch các chuỗi

Edit file mới và dịch tất cả `<string>` values

### Bước 4: Test

- Thay đổi ngôn ngữ hệ thống
- Khởi động lại app
- Kiểm tra hiển thị

---

## 🛠️ Xây dựng tính năng chuyển đổi ngôn ngữ trong app (Tùy chọn)

Nếu muốn cho phép người dùng chuyển đổi ngôn ngữ **inside app**, thực hiện:

### Option 1: Tạo SharedPreferences Manager

```java
public class LanguageManager {
    private static final String KEY_LANGUAGE = "selected_language";

    public static void setLanguage(Context context, String languageCode) {
        // languageCode: "en", "vi", "zh", etc.
        SharedPreferences prefs = context.getSharedPreferences("language", Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_LANGUAGE, languageCode).apply();
    }

    public static String getLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("language", Context.MODE_PRIVATE);
        return prefs.getString(KEY_LANGUAGE, "en");
    }
}
```

### Option 2: Áp dụng Locale khi app khởi động

```java
// Trong MyApplication.java hoặc MainActivity.onCreate()
public static void applyLanguage(Context context) {
    String languageCode = LanguageManager.getLanguage(context);
    Locale locale = new Locale(languageCode);
    Locale.setDefault(locale);

    Configuration config = new Configuration();
    config.setLocale(locale);
    context.getResources().updateConfiguration(config, context.getResources().getDisplayMetrics());
}
```

### Option 3: Thêm Language Picker vào Profile

```java
// Trong ProfileActivity, thêm dialog để chọn ngôn ngữ
llLanguage.setOnClickListener(v -> {
    String[] languages = {"English", "Tiếng Việt"};
    String[] codes = {"en", "vi"};

    new AlertDialog.Builder(this)
        .setTitle("Select Language")
        .setItems(languages, (dialog, which) -> {
            LanguageManager.setLanguage(this, codes[which]);
            applyLanguage(this);
            startActivity(new Intent(ProfileActivity.this, ProfileActivity.class));
            finish();
        })
        .show();
});
```

---

## ✨ Strings được dịch sang Tiếng Việt

| Tiếng Anh              | Tiếng Việt        |
| ---------------------- | ----------------- |
| Welcome Back           | Chào mừng trở lại |
| Login                  | Đăng nhập         |
| Register               | Đăng ký           |
| Full Name              | Họ và tên         |
| Phone Number           | Số điện thoại     |
| My Profile             | Hồ sơ của tôi     |
| Edit Profile           | Chỉnh sửa hồ sơ   |
| My Orders              | Đơn hàng của tôi  |
| Logout                 | Đăng xuất         |
| Shopping Cart          | Giỏ hàng          |
| Favorites              | Yêu thích         |
| Collections            | Bộ sưu tập        |
| Search Products        | Tìm kiếm sản phẩm |
| Help & Support         | Trợ giúp & Hỗ trợ |
| ... và 130+ chuỗi khác | ...               |

---

## 🧪 Testing Checklist

- [ ] Emulator/Device cài ngôn ngữ Tiếng Việt
- [ ] App khởi động hiển thị tiếng Việt
- [ ] Tất cả screens hiển thị đúng tiếng Việt
- [ ] Chuyển hệ thống sang English → App hiển thị tiếng Anh
- [ ] Chuyển lại Tiếng Việt → App hiển thị tiếng Việt
- [ ] Không có lỗi crash khi chuyển ngôn ngữ

---

## 📝 Ghi chú

1. **Chuỗi có tham số** (như "%d Orders"):
   - Android tự động thay thế `%d` và `%s` khi hiển thị
   - Câu dịch phải giữ nguyên placeholder

2. **HTML trong chuỗi** (như "&amp;"):
   - `&` được encode thành `&amp;` để tránh lỗi XML
   - **KHÔNG** chỉnh sửa thành `&`

3. **Dòng mới**:
   - Dùng `\n` để xuống dòng nếu cần

4. **Ký tự đặc biệt**:
   - Dùng `\'` cho dấu nháy đơn
   - Dùng `\"` cho dấu nháy kép

---

## 📞 Hỗ trợ

Nếu cần thêm ngôn ngữ hoặc chỉnh sửa bản dịch:

1. Edit file `app/src/main/res/values-vi/strings.xml`
2. Hoặc tạo folder `values-[language_code]` mới
3. Copy & dịch `strings.xml`
4. Test trên emulator/device

**Hoàn tất!** 🎉 Ứng dụng giờ đã hỗ trợ Tiếng Việt.
