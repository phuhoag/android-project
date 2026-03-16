package com.example.ecommecer_project.model;

/**
 * Request body for Update Cart Item API
 * Matches Spring Boot CartRestController.UpdateCartItemRequest
 */
public class UpdateCartItemRequest {
    private Integer quantity;

    public UpdateCartItemRequest() {
    }

    public UpdateCartItemRequest(Integer quantity) {
        this.quantity = quantity;
    }

    // Getters and Setters
    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
