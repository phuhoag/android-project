package com.example.ecommecer_project.view.test;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ecommecer_project.R;
import com.example.ecommecer_project.data.repository.EcommerceRepository;
import com.example.ecommecer_project.model.Product;
import com.example.ecommecer_project.model.User;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Test Activity để kiểm tra kết nối API với Spring Boot Backend
 * Sử dụng Activity này để test các endpoint trước khi tích hợp vào app chính
 */
public class ApiTestActivity extends AppCompatActivity {
    
    private static final String TAG = "ApiTestActivity";
    
    private EcommerceRepository repository;
    private TextView tvResults;
    private ProgressBar progressBar;
    private Button btnTestConnection;
    private Button btnTestLogin;
    private Button btnTestProducts;
    private Button btnTestRegister;
    private Button btnResetPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_api_test);
        
        initViews();
        repository = EcommerceRepository.getInstance();
        setupListeners();
    }

    private void initViews() {
        tvResults = findViewById(R.id.tv_results);
        progressBar = findViewById(R.id.progress_bar);
        btnTestConnection = findViewById(R.id.btn_test_connection);
        btnTestLogin = findViewById(R.id.btn_test_login);
        btnTestProducts = findViewById(R.id.btn_test_products);
        btnTestRegister = findViewById(R.id.btn_test_register);
        btnResetPassword = findViewById(R.id.btn_reset_password);
    }

    private void setupListeners() {
        btnTestConnection.setOnClickListener(v -> testConnection());
        btnTestLogin.setOnClickListener(v -> testLogin());
        btnTestProducts.setOnClickListener(v -> testProducts());
        btnTestRegister.setOnClickListener(v -> testRegister());
        btnResetPassword.setOnClickListener(v -> testResetPassword());
    }

    /**
     * Test 1: Kiểm tra kết nối với server
     */
    private void testConnection() {
        showLoading(true);
        appendResult("\n=== Test Connection ===");
        appendResult("Đang kết nối đến server...");

        repository.testConnection().enqueue(new Callback<String>() {
            @Override
            public void onResponse(Call<String> call, Response<String> response) {
                showLoading(false);
                if (response.isSuccessful()) {
                    appendResult("✅ Kết nối thành công!");
                    appendResult("Response code: " + response.code());
                    appendResult("Response: " + response.body());
                    showToast("Kết nối thành công!");
                } else {
                    appendResult("❌ Lỗi: " + response.code());
                    showToast("Lỗi: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<String> call, Throwable t) {
                showLoading(false);
                String error = "❌ Kết nối thất bại: " + t.getMessage();
                appendResult(error);
                Log.e(TAG, error, t);
                showToast("Lỗi kết nối! Kiểm tra BASE_URL");
            }
        });
    }

    /**
     * Test 2: Kiểm tra đăng nhập
     */
    private void testLogin() {
        showLoading(true);
        appendResult("\n=== Test Login ===");
        
        // Test với email/password mẫu - thay đổi theo database của bạn
        String testEmail = "user@example.com";
        String testPassword = "password123";
        
        appendResult("Email: " + testEmail);
        appendResult("Đang đăng nhập...");

        repository.login(testEmail, testPassword).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();
                    appendResult("✅ Đăng nhập thành công!");
                    appendResult("User ID: " + user.getId());
                    appendResult("Email: " + user.getEmail());
                    appendResult("Name: " + user.getName());
                    appendResult("Role: " + user.getRole());
                    showToast("Đăng nhập thành công!");
                } else {
                    appendResult("❌ Đăng nhập thất bại!");
                    appendResult("Code: " + response.code());
                    showToast("Email hoặc password không đúng!");
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                showLoading(false);
                String error = "❌ Lỗi: " + t.getMessage();
                appendResult(error);
                Log.e(TAG, error, t);
                showToast("Lỗi kết nối server!");
            }
        });
    }

    /**
     * Test 3: Lấy danh sách sản phẩm
     */
    private void testProducts() {
        showLoading(true);
        appendResult("\n=== Test Products ===");
        appendResult("Đang lấy danh sách sản phẩm...");

        repository.getAllProducts().enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    List<Product> products = response.body();
                    appendResult("✅ Lấy sản phẩm thành công!");
                    appendResult("Tổng số sản phẩm: " + products.size());
                    
                    // Hiển thị 3 sản phẩm đầu
                    int count = Math.min(3, products.size());
                    for (int i = 0; i < count; i++) {
                        Product p = products.get(i);
                        appendResult("\n" + (i+1) + ". " + p.getName());
                        appendResult("   Price: " + p.getPrice());
                        appendResult("   Category: " + p.getCategory());
                    }
                    showToast("Lấy " + products.size() + " sản phẩm!");
                } else {
                    appendResult("❌ Lỗi: " + response.code());
                    showToast("Không lấy được sản phẩm!");
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                showLoading(false);
                String error = "❌ Lỗi: " + t.getMessage();
                appendResult(error);
                Log.e(TAG, error, t);
                showToast("Lỗi kết nối server!");
            }
        });
    }

    /**
     * Test 4: Đăng ký user mới
     */
    private void testRegister() {
        showLoading(true);
        appendResult("\n=== Test Register ===");
        
        // Tạo user test với timestamp để tránh trùng
        String timestamp = String.valueOf(System.currentTimeMillis());
        User testUser = new User();
        testUser.setEmail("test" + timestamp + "@example.com");
        testUser.setPassword("test123");
        testUser.setName("Test User");
        testUser.setRole("USER");
        
        appendResult("Email: " + testUser.getEmail());
        appendResult("Đang đăng ký...");

        repository.register(testUser).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();
                    appendResult("✅ Đăng ký thành công!");
                    appendResult("User ID: " + user.getId());
                    appendResult("Email: " + user.getEmail());
                    showToast("Đăng ký thành công!");
                } else {
                    appendResult("❌ Đăng ký thất bại!");
                    appendResult("Code: " + response.code());
                    showToast("Email đã tồn tại!");
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                showLoading(false);
                String error = "❌ Lỗi: " + t.getMessage();
                appendResult(error);
                Log.e(TAG, error, t);
                showToast("Lỗi kết nối server!");
            }
        });
    }

    /**
     * Test 5: Reset password cho user
     */
    private void testResetPassword() {
        showLoading(true);
        appendResult("\n=== Test Reset Password ===");
        
        // Reset password cho tài khoản phu2026@gmail.com
        String email = "phu2026@gmail.com";
        String newPassword = "123456";
        
        appendResult("Email: " + email);
        appendResult("New Password: " + newPassword);
        appendResult("Đang reset password...");

        repository.resetPassword(email, newPassword).enqueue(new Callback<Object>() {
            @Override
            public void onResponse(Call<Object> call, Response<Object> response) {
                showLoading(false);
                if (response.isSuccessful()) {
                    appendResult("✅ Reset password thành công!");
                    appendResult("Bây giờ bạn có thể đăng nhập với:");
                    appendResult("Email: " + email);
                    appendResult("Password: " + newPassword);
                    showToast("Reset password thành công!");
                } else {
                    appendResult("❌ Reset password thất bại!");
                    appendResult("Code: " + response.code());
                    showToast("Email không tồn tại!");
                }
            }

            @Override
            public void onFailure(Call<Object> call, Throwable t) {
                showLoading(false);
                String error = "❌ Lỗi: " + t.getMessage();
                appendResult(error);
                Log.e(TAG, error, t);
                showToast("Lỗi kết nối server!");
            }
        });
    }

    private void appendResult(String text) {
        runOnUiThread(() -> {
            tvResults.append(text + "\n");
            Log.d(TAG, text);
        });
    }

    private void showLoading(boolean show) {
        runOnUiThread(() -> {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
            btnTestConnection.setEnabled(!show);
            btnTestLogin.setEnabled(!show);
            btnTestProducts.setEnabled(!show);
            btnTestRegister.setEnabled(!show);
            btnResetPassword.setEnabled(!show);
        });
    }

    private void showToast(String message) {
        runOnUiThread(() -> 
            Toast.makeText(ApiTestActivity.this, message, Toast.LENGTH_SHORT).show()
        );
    }
}
