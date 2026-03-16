package com.example.ecommecer_project.data.api;

import java.util.concurrent.TimeUnit;

import android.content.Context;

import com.example.ecommecer_project.util.Constants;

import com.example.ecommecer_project.util.AuthInterceptor;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Retrofit client singleton with JWT authentication support
 */
public class RetrofitClient {
    private static RetrofitClient instance;
    private final ApiService apiService;
    private final Retrofit retrofit;
    private static Context appContext;

    /**
     * Initialize RetrofitClient with application context
     * Must be called before getInstance()
     */
    public static void init(Context context) {
        appContext = context.getApplicationContext();
    }

    private RetrofitClient() {
        // Logging interceptor for debugging
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        // Auth interceptor for JWT token
        AuthInterceptor authInterceptor = new AuthInterceptor(appContext);

        // OkHttp client with increased timeout settings and interceptors
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .addInterceptor(loggingInterceptor)
                .addInterceptor(authInterceptor)  // Add JWT auth interceptor
                .connectTimeout(60, TimeUnit.SECONDS)  // Increased to 60s
                .readTimeout(60, TimeUnit.SECONDS)     // Increased to 60s
                .writeTimeout(60, TimeUnit.SECONDS)    // Increased to 60s
                .retryOnConnectionFailure(true)        // Auto retry on failure
                .build();

        // Retrofit instance
        retrofit = new Retrofit.Builder()
                .baseUrl(Constants.BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);
    }

    public static synchronized RetrofitClient getInstance() {
        if (appContext == null) {
            throw new IllegalStateException("RetrofitClient must be initialized with init(context) before use");
        }
        if (instance == null) {
            instance = new RetrofitClient();
        }
        return instance;
    }

    public static Retrofit getClient() {
        return getInstance().retrofit;
    }

    public ApiService getApiService() {
        return apiService;
    }
}
