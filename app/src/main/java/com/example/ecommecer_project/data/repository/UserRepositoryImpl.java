package com.example.ecommecer_project.data.repository;

import android.content.Context;

import com.example.ecommecer_project.data.api.ApiResponse;
import com.example.ecommecer_project.data.api.ApiService;
import com.example.ecommecer_project.data.api.RetrofitClient;
import com.example.ecommecer_project.data.local.SharedPreferencesManager;
import com.example.ecommecer_project.model.AuthResponse;
import com.example.ecommecer_project.model.LoginRequest;
import com.example.ecommecer_project.model.LoginResponse;
import com.example.ecommecer_project.model.User;
import com.example.ecommecer_project.util.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Implementation of UserRepository using Retrofit
 */
public class UserRepositoryImpl implements UserRepository {
    private static UserRepositoryImpl instance;
    private final ApiService apiService;
    private final SharedPreferencesManager prefsManager;
    private final SessionManager sessionManager;

    private UserRepositoryImpl(Context context) {
        this.apiService = RetrofitClient.getInstance().getApiService();
        this.prefsManager = SharedPreferencesManager.getInstance(context);
        this.sessionManager = SessionManager.getInstance(context);
    }

    public static synchronized UserRepositoryImpl getInstance(Context context) {
        if (instance == null) {
            instance = new UserRepositoryImpl(context.getApplicationContext());
        }
        return instance;
    }

    public static synchronized UserRepositoryImpl getInstance() {
        if (instance == null) {
            throw new IllegalStateException("UserRepository not initialized. Call getInstance(Context) first.");
        }
        return instance;
    }

    @Override
    public void login(String email, String password, UserRepository.DataCallback<User> callback) {
        // Create login request with email and password
        LoginRequest loginRequest = new LoginRequest(email, password);
        
        // Use JWT authentication endpoint /api/auth/login
        apiService.loginJwt(loginRequest).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authResponse = response.body();
                    
                    // Save JWT tokens
                    if (authResponse.getAccessToken() != null) {
                        prefsManager.saveAccessToken(authResponse.getAccessToken());
                    }
                    if (authResponse.getRefreshToken() != null) {
                        prefsManager.saveRefreshToken(authResponse.getRefreshToken());
                    }
                    
                    // Create User object from AuthResponse
                    User user = new User();
                    user.setEmail(authResponse.getEmail());
                    user.setRole(authResponse.getRole());
                    
                    // Save user data to SharedPreferences
                    saveUserToPreferences(user);

                    // Keep SessionManager in sync because cart/realtime modules read from it.
                    sessionManager.createLoginSession(user);
                    sessionManager.saveJwtTokens(
                            authResponse.getAccessToken(),
                            authResponse.getRefreshToken()
                    );
                    if (authResponse.getRole() != null) {
                        sessionManager.saveUserRole(authResponse.getRole());
                    }
                    
                    callback.onSuccess(user);
                } else {
                    // Handle error response
                    String errorMsg = "Login failed";
                    if (response.code() == 404) {
                        errorMsg = "User not found. Please check your email.";
                    } else if (response.code() == 401) {
                        errorMsg = "Invalid email or password";
                    } else if (response.code() >= 500) {
                        errorMsg = "Server error. Please try again later.";
                    }
                    callback.onError(errorMsg);
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                String errorMsg = "Network error: " + t.getMessage();
                if (t instanceof java.net.ConnectException) {
                    errorMsg = "Cannot connect to server.\n\nPlease ensure:\n1. Spring server is running on port 8080\n2. Using correct URL (10.0.2.2 for emulator)\n3. Firewall allows connections";
                } else if (t instanceof java.net.SocketTimeoutException) {
                    errorMsg = "Connection timeout.\n\nServer is not responding. Check if Spring server is running.";
                } else if (t instanceof java.net.UnknownHostException) {
                    errorMsg = "Cannot resolve server address.\n\nCheck your network connection and server URL.";
                } else if (t instanceof com.google.gson.JsonSyntaxException) {
                    errorMsg = "Invalid server response.\n\nThe backend returned HTML instead of JSON.\nPlease check:\n1. Backend is running\n2. URL is correct: " + com.example.ecommecer_project.util.Constants.BASE_URL + "\n3. Backend has /api/auth/login endpoint";
                }
                callback.onError(errorMsg);
            }
        });
    }

    @Override
    public void register(User user, UserRepository.DataCallback<User> callback) {
        apiService.createUser(user).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User registeredUser = response.body();
                    saveUserToPreferences(registeredUser);
                    callback.onSuccess(registeredUser);
                } else {
                    String errorMsg = "Registration failed";
                    if (response.code() == 409) {
                        errorMsg = "Email already exists";
                    } else if (response.code() >= 500) {
                        errorMsg = "Server error. Please try again later.";
                    }
                    callback.onError(errorMsg);
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }

    @Override
    public void getCurrentUser(UserRepository.DataCallback<User> callback) {
        String userId = prefsManager.getUserId();
        if (userId == null || userId.isEmpty()) {
            callback.onError("No user logged in");
            return;
        }

        apiService.getUserById(Integer.parseInt(userId)).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("User not found");
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }

    @Override
    public void updateProfile(User user, UserRepository.DataCallback<User> callback) {
        // TODO: Implement update profile API call when backend is ready
        // For now, just update local preferences
        saveUserToPreferences(user);
        callback.onSuccess(user);
    }

    @Override
    public void changePassword(int userId, String currentPassword, String newPassword, UserRepository.DataCallback<Boolean> callback) {
        // TODO: Implement change password API call when backend is ready
        // For now, simulate success
        // In production, you would call:
        // apiService.changePassword(userId, currentPassword, newPassword)
        callback.onSuccess(true);
    }

    @Override
    public void logout() {
        prefsManager.clear();
        sessionManager.logout();
    }

    private void saveUserToPreferences(User user) {
        if (user.getId() != null) {
            prefsManager.saveUserId(user.getId());
        }
        if (user.getEmail() != null) {
            prefsManager.saveUserEmail(user.getEmail());
        }
        if (user.getName() != null) {
            prefsManager.saveUserName(user.getName());
        }
        if (user.getPhone() != null) {
            prefsManager.saveUserPhone(user.getPhone());
        }
        prefsManager.setLoggedIn(true);
    }
}
