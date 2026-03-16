package com.example.ecommecer_project.util;

import java.io.IOException;

import android.content.Context;

import com.example.ecommecer_project.util.SessionManager;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Auth Interceptor - Automatically adds JWT token to all requests
 */
public class AuthInterceptor implements Interceptor {
    private final SessionManager sessionManager;

    public AuthInterceptor(Context context) {
        this.sessionManager = SessionManager.getInstance(context);
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request originalRequest = chain.request();
        
        // Skip adding token for public endpoints (login, register)
        String url = originalRequest.url().toString();
        if (url.contains("/api/auth/login") || 
            url.contains("/api/auth/register") ||
            url.contains("/index")) {
            return chain.proceed(originalRequest);
        }

        // Get access token from session
        String accessToken = sessionManager.getAccessToken();
        
        // If no token, proceed without authentication header
        if (accessToken == null || accessToken.isEmpty()) {
            return chain.proceed(originalRequest);
        }

        // Add Authorization header with Bearer token
        Request authenticatedRequest = originalRequest.newBuilder()
                .header("Authorization", "Bearer " + accessToken)
                .build();

        return chain.proceed(authenticatedRequest);
    }
}
