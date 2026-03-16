package com.example.ecommecer_project.model;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

/**
 * User model class - matches database schema
 */
public class User implements Serializable {
    private Integer id;
    private String email;
    private String password;
    private String role;
    
    @SerializedName("created_at")
    private String createdAt;
    
    // Optional fields
    private String name;
    private String phone;
    private String address;
    private String avatarUrl;

    public User() {
    }

    public User(Integer id, String email) {
        this.id = id;
        this.email = email;
    }

    // Getters
    public Integer getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getName() {
        return name != null ? name : email;
    }

    public String getPhone() {
        return phone;
    }

    public String getPhoneNumber() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    // Setters
    public void setId(Integer id) {
        this.id = id;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phone = phoneNumber;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }
}
