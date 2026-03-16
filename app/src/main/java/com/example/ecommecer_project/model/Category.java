package com.example.ecommecer_project.model;

import com.google.gson.annotations.SerializedName;

/**
 * Category model for home screen
 * Maps to backend Category entity
 */
public class Category {
    private String id;
    private String name;
    
    @SerializedName("thumbnail")
    private String imageUrl;  // Backend sends 'thumbnail', map to imageUrl
    
    private String description;
    private boolean isActive;

    public Category() {
    }

    public Category(String id, String name, String imageUrl) {
        this.id = id;
        this.name = name;
        this.imageUrl = imageUrl;
        this.isActive = false;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}
