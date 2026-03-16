package com.example.ecommecer_project.model;

import java.io.Serializable;

/**
 * Cart Item DTO from Spring Boot API
 * Matches Spring Boot CartRestController.CartItemDTO
 */
public class CartItemDTO implements Serializable {
    private Integer id;
    private Integer productId;
    private String productName;
    private Double productPrice;
    private String productImageUrl;
    private Integer quantity;
    private String color;
    private String size;

    public CartItemDTO() {
    }

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Double getProductPrice() {
        return productPrice;
    }

    public void setProductPrice(Double productPrice) {
        this.productPrice = productPrice;
    }

    public String getProductImageUrl() {
        return productImageUrl;
    }

    public void setProductImageUrl(String productImageUrl) {
        this.productImageUrl = productImageUrl;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    // Helper methods
    public double getSubtotal() {
        return (productPrice != null && quantity != null) ? (productPrice * quantity) : 0.0;
    }

    /**
     * Convert to local CartItem model for compatibility with existing code
     */
    public CartItem toCartItem() {
        Product product = new Product();
        product.setId(String.valueOf(productId));
        product.setName(productName);
        product.setPrice(productPrice);
        product.setImageUrl(productImageUrl);

        CartItem cartItem = new CartItem(product, quantity, size);
        cartItem.setId(String.valueOf(id));
        return cartItem;
    }

    /**
     * Convert to Product object for cart operations
     */
    public Product toProduct() {
        Product product = new Product();
        product.setId(String.valueOf(productId));
        product.setName(productName);
        product.setPrice(productPrice);
        product.setImageUrl(productImageUrl);
        return product;
    }
}
