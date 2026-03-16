package com.example.ecommecer_project.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Cart Response from Spring Boot API
 * Matches Spring Boot CartRestController.CartResponse
 */
public class CartResponse implements Serializable {
    private Integer id;
    private Integer userId;
    private List<CartItemDTO> items;

    public CartResponse() {
        this.items = new ArrayList<>();
    }

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public List<CartItemDTO> getItems() {
        return items;
    }

    public void setItems(List<CartItemDTO> items) {
        this.items = items != null ? items : new ArrayList<>();
    }

    // Helper methods
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    public int getTotalQuantity() {
        if (items == null) return 0;
        int total = 0;
        for (CartItemDTO item : items) {
            total += item.getQuantity();
        }
        return total;
    }

    public double getTotalPrice() {
        if (items == null) return 0.0;
        double total = 0.0;
        for (CartItemDTO item : items) {
            total += (item.getProductPrice() * item.getQuantity());
        }
        return total;
    }
}
