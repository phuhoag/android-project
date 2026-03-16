package com.example.ecommecer_project.util;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.util.Log;

import com.example.ecommecer_project.data.api.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Helper class to test and debug API connection
 */
public class ConnectionTestHelper {
    private static final String TAG = "ConnectionTest";

    /**
     * Test connection to server and show detailed result
     */
    public static void testConnection(Context context, ConnectionCallback callback) {
        Log.d(TAG, "Testing connection to: " + Constants.BASE_URL);
        
        RetrofitClient.getInstance().getApiService().getIndex()
            .enqueue(new Callback<String>() {
                @Override
                public void onResponse(Call<String> call, Response<String> response) {
                    if (response.isSuccessful()) {
                        Log.d(TAG, "✅ Connection successful!");
                        callback.onSuccess("Kết nối thành công với server!");
                    } else {
                        Log.e(TAG, "❌ Response error: " + response.code());
                        callback.onError("Server phản hồi lỗi: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<String> call, Throwable t) {
                    Log.e(TAG, "❌ Connection failed: " + t.getMessage(), t);
                    String errorMsg = getDetailedErrorMessage(t);
                    callback.onError(errorMsg);
                }
            });
    }

    /**
     * Get detailed error message based on exception type
     */
    private static String getDetailedErrorMessage(Throwable t) {
        String baseUrl = Constants.BASE_URL;
        
        if (t instanceof java.net.ConnectException) {
            return "Không thể kết nối đến server!\n\n" +
                    "URL: " + baseUrl + "\n\n" +
                    "Nguyên nhân:\n" +
                    "• Spring Boot server chưa chạy\n" +
                    "• URL không đúng\n" +
                    "• Firewall chặn port 8080\n\n" +
                    "Giải pháp:\n" +
                    "1. Kiểm tra Spring Boot đang chạy\n" +
                    "2. Kiểm tra URL trong Constants.java\n" +
                    "3. Tắt Firewall hoặc cho phép port 8080";
        } else if (t instanceof java.net.SocketTimeoutException) {
            return "Server không phản hồi!\n\n" +
                    "URL: " + baseUrl + "\n\n" +
                    "Timeout sau 60 giây.\n" +
                    "Server có thể đang chạy chậm hoặc không khả dụng.";
        } else if (t instanceof java.net.UnknownHostException) {
            return "Không tìm thấy server!\n\n" +
                    "URL: " + baseUrl + "\n\n" +
                    "Nguyên nhân:\n" +
                    "• Địa chỉ IP không đúng\n" +
                    "• Không có kết nối mạng\n" +
                    "• DNS không phân giải được\n\n" +
                    "Giải pháp:\n" +
                    "- Emulator: dùng 10.0.2.2:8080\n" +
                    "- Device thật: dùng IP máy tính (192.168.x.x)\n" +
                    "- Kiểm tra cùng mạng WiFi";
        } else if (t instanceof javax.net.ssl.SSLHandshakeException) {
            return "Lỗi SSL!\n\nĐảm bảo dùng HTTP (không phải HTTPS) hoặc cấu hình SSL đúng.";
        } else {
            return "Lỗi kết nối: " + t.getClass().getSimpleName() + "\n\n" +
                    "Chi tiết: " + t.getMessage();
        }
    }

    /**
     * Show connection test dialog
     */
    public static void showConnectionTestDialog(Context context) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Kiểm tra kết nối");
        builder.setMessage("Đang test kết nối với server...\n\nURL: " + Constants.BASE_URL);
        
        AlertDialog dialog = builder.create();
        dialog.show();

        testConnection(context, new ConnectionCallback() {
            @Override
            public void onSuccess(String message) {
                dialog.dismiss();
                new AlertDialog.Builder(context)
                    .setTitle("✅ Thành công")
                    .setMessage(message + "\n\nURL: " + Constants.BASE_URL)
                    .setPositiveButton("OK", null)
                    .show();
            }

            @Override
            public void onError(String error) {
                dialog.dismiss();
                new AlertDialog.Builder(context)
                    .setTitle("❌ Kết nối thất bại")
                    .setMessage(error)
                    .setPositiveButton("OK", null)
                    .setNegativeButton("Cài đặt mạng", (d, which) -> {
                        context.startActivity(new Intent(Settings.ACTION_WIRELESS_SETTINGS));
                    })
                    .show();
            }
        });
    }

    /**
     * Get current configuration info
     */
    public static String getConfigInfo(Context context) {
        StringBuilder info = new StringBuilder();
        info.append("=== CẤU HÌNH KẾT NỐI ===\n\n");
        info.append("BASE_URL: ").append(Constants.BASE_URL).append("\n");
        info.append("Login endpoint: ").append(Constants.ENDPOINT_LOGIN).append("\n");
        info.append("Connect timeout: ").append(Constants.CONNECT_TIMEOUT).append("s\n");
        info.append("Read timeout: ").append(Constants.READ_TIMEOUT).append("s\n\n");
        
        info.append("=== NETWORK STATUS ===\n\n");
        if (NetworkUtils.isNetworkAvailable(context)) {
            info.append("Internet: ✅ Có kết nối\n");
        } else {
            info.append("Internet: ❌ Không có kết nối\n");
        }
        
        info.append("\n=== HƯỚNG DẪN ===\n\n");
        info.append("Emulator: http://10.0.2.2:8080/\n");
        info.append("Device thật: http://192.168.x.x:8080/\n");
        info.append("(Thay x.x bằng IP máy tính của bạn)\n\n");
        info.append("Kiểm tra:\n");
        info.append("1. Spring Boot server đang chạy\n");
        info.append("2. Truy cập http://localhost:8080/index\n");
        info.append("3. Cùng mạng WiFi (device thật)\n");
        info.append("4. Firewall cho phép port 8080");
        
        return info.toString();
    }

    /**
     * Callback for connection test
     */
    public interface ConnectionCallback {
        void onSuccess(String message);
        void onError(String error);
    }
}
