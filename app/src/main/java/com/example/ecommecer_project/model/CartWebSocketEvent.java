package com.example.ecommecer_project.model;

import com.example.ecommecer_project.model.CartItemDTO;
import com.google.gson.annotations.SerializedName;

/**
 * WebSocket event for cart synchronization
 * Represents cart updates sent from backend via WebSocket
 */
public class CartWebSocketEvent {
    
    @SerializedName("type")
    private String type;  // "ADD", "UPDATE", "REMOVE", "SYNC", "CLEAR"
    
    @SerializedName("action")
    private String action;  // "ITEM_ADDED", "ITEM_UPDATED", "ITEM_REMOVED", "CART_SYNCED"
    
    @SerializedName("cart")
    private CartResponse cart;  // Full cart response
    
    @SerializedName("item")
    private CartItemDTO item;  // Updated item
    
    @SerializedName("productId")
    private Integer productId;  // Product ID
    
    @SerializedName("quantity")
    private Integer quantity;  // New quantity
    
    @SerializedName("message")
    private String message;  // Status message
    
    @SerializedName("userId")
    private Integer userId;  // User ID who made the change
    
    @SerializedName("timestamp")
    private Long timestamp;  // Server timestamp
    
    // Constructors
    public CartWebSocketEvent() {}
    
    public CartWebSocketEvent(String type, String action) {
        this.type = type;
        this.action = action;
    }
    
    // Getters and Setters
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getAction() {
        return action;
    }
    
    public void setAction(String action) {
        this.action = action;
    }
    
    public CartResponse getCart() {
        return cart;
    }
    
    public void setCart(CartResponse cart) {
        this.cart = cart;
    }
    
    public CartItemDTO getItem() {
        return item;
    }
    
    public void setItem(CartItemDTO item) {
        this.item = item;
    }
    
    public Integer getProductId() {
        return productId;
    }
    
    public void setProductId(Integer productId) {
        this.productId = productId;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public Integer getUserId() {
        return userId;
    }
    
    public void setUserId(Integer userId) {
        this.userId = userId;
    }
    
    public Long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }
    
    @Override
    public String toString() {
        return "CartWebSocketEvent{" +
                "type='" + type + '\'' +
                ", action='" + action + '\'' +
                ", productId=" + productId +
                ", quantity=" + quantity +
                ", message='" + message + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
