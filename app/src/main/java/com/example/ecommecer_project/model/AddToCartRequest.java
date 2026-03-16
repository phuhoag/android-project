package com.example.ecommecer_project.model;

/**
 * Request body for Add to Cart API
 * Matches Spring Boot CartRestController.AddToCartRequest
 */
public class AddToCartRequest {
    private Integer productId;
    private Integer quantity;
    private String size;
    private String color;

    public AddToCartRequest() {
    }

    public AddToCartRequest(Integer productId, Integer quantity, String size, String color) {
        this.productId = productId;
        this.quantity = quantity;
        this.size = size;
        this.color = color;
    }

    // Getters and Setters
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

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }
}
