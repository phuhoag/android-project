package com.example.ecommecer_project.util;

import java.net.URI;
import java.net.URISyntaxException;

import android.content.Context;
import android.util.Log;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import com.example.ecommecer_project.util.SessionManager;


/**
 * Manager class for WebSocket connections
 * Handles connection, disconnection, and message sending for cart real-time synchronization
 */
public class WebSocketManager {
    private static final String TAG = "WebSocketManager";
    private static volatile WebSocketManager instance;
    
    private WebSocketClient webSocketClient;
    private final Context context;
    private final SessionManager sessionManager;
    private boolean isConnected = false;
    private WebSocketListener webSocketListener;
    
    private static final String WEBSOCKET_URL = "ws://10.0.2.2:8080/ws-cart";  // For Android Emulator
    // For real device, use: ws://[your-backend-ip]:8080/ws-cart
    
    private WebSocketManager(Context context) {
        this.context = context.getApplicationContext();
        this.sessionManager = SessionManager.getInstance(context);
    }
    
    /**
     * Get singleton instance
     */
    public static WebSocketManager getInstance(Context context) {
        if (instance == null) {
            synchronized (WebSocketManager.class) {
                if (instance == null) {
                    instance = new WebSocketManager(context);
                }
            }
        }
        return instance;
    }
    
    /**
     * Connect to WebSocket server
     */
    public void connect() {
        if (isConnected) {
            Log.d(TAG, "WebSocket already connected");
            return;
        }
        
        if (!sessionManager.isLoggedIn()) {
            Log.e(TAG, "User not logged in, cannot connect to WebSocket");
            return;
        }
        
        try {
            URI serverUri = new URI(WEBSOCKET_URL);
            Log.d(TAG, "Connecting to WebSocket: " + WEBSOCKET_URL);
            
            webSocketClient = new WebSocketClient(serverUri) {
                @Override
                public void onOpen(ServerHandshake handshakedata) {
                    isConnected = true;
                    Log.d(TAG, "✅ WebSocket connected!");
                    
                    // Send authentication token when connected
                    sendAuthToken();
                    
                    if (webSocketListener != null) {
                        webSocketListener.onConnected();
                    }
                }
                
                @Override
                public void onMessage(String message) {
                    Log.d(TAG, "📨 WebSocket message received: " + message);
                    
                    if (webSocketListener != null) {
                        webSocketListener.onMessageReceived(message);
                    }
                }
                
                @Override
                public void onClose(int code, String reason, boolean remote) {
                    isConnected = false;
                    Log.d(TAG, "⚠️ WebSocket closed. Code: " + code + ", Reason: " + reason);
                    
                    if (webSocketListener != null) {
                        webSocketListener.onDisconnected();
                    }
                    
                    // Try to reconnect after 5 seconds
                    reconnectAfterDelay();
                }
                
                @Override
                public void onError(Exception ex) {
                    Log.e(TAG, "❌ WebSocket error: " + ex.getMessage());
                    ex.printStackTrace();
                    
                    if (webSocketListener != null) {
                        webSocketListener.onError(ex.getMessage());
                    }
                }
            };
            
            webSocketClient.connect();
            
        } catch (URISyntaxException e) {
            Log.e(TAG, "❌ Invalid WebSocket URI: " + e.getMessage());
        }
    }
    
    /**
     * Send JWT token to backend for authentication
     */
    private void sendAuthToken() {
        String token = sessionManager.getAccessToken();
        if (token != null && webSocketClient != null && webSocketClient.isOpen()) {
            String authMessage = "AUTH:" + token;
            webSocketClient.send(authMessage);
            Log.d(TAG, "✅ Auth token sent to server");
        }
    }
    
    /**
     * Send message to server
     */
    public void sendMessage(String message) {
        if (webSocketClient != null && webSocketClient.isOpen()) {
            webSocketClient.send(message);
            Log.d(TAG, "📤 Message sent: " + message);
        } else {
            Log.e(TAG, "❌ WebSocket not connected, cannot send message");
        }
    }
    
    /**
     * Send cart update event to server
     */
    public void syncCartItem(String productId, int quantity, String action) {
        String message = String.format("CART_UPDATE:{\"action\":\"%s\",\"productId\":%s,\"quantity\":%d}",
                action, productId, quantity);
        sendMessage(message);
    }
    
    /**
     * Disconnect from WebSocket
     */
    public void disconnect() {
        if (webSocketClient != null && webSocketClient.isOpen()) {
            try {
                webSocketClient.close();
                isConnected = false;
                Log.d(TAG, "WebSocket disconnected");
            } catch (Exception e) {
                Log.e(TAG, "Error closing WebSocket: " + e.getMessage());
            }
        }
    }
    
    /**
     * Check if connected
     */
    public boolean isConnected() {
        return isConnected && webSocketClient != null && webSocketClient.isOpen();
    }
    
    /**
     * Reconnect after delay
     */
    private void reconnectAfterDelay() {
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(
                this::connect, 5000);  // Reconnect after 5 seconds
    }
    
    /**
     * Set WebSocket event listener
     */
    public void setWebSocketListener(WebSocketListener listener) {
        this.webSocketListener = listener;
    }
    
    /**
     * WebSocket event listener interface
     */
    public interface WebSocketListener {
        void onConnected();
        void onDisconnected();
        void onMessageReceived(String message);
        void onError(String error);
    }
}
