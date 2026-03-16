package com.example.ecommecer_project;

import android.app.Application;
import android.util.Log;

import com.example.ecommecer_project.data.api.RetrofitClient;

/**
 * Custom Application class for initializing app-wide components
 */
public class MyApplication extends Application {
    private static final String TAG = "MyApplication";

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "Application onCreate - Initializing RetrofitClient");
        
        // Initialize RetrofitClient with application context
        RetrofitClient.init(this);
        
        Log.d(TAG, "RetrofitClient initialized successfully");
    }
}
