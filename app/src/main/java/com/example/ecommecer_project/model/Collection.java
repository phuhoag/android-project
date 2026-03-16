package com.example.ecommecer_project.model;

import java.util.List;

public class Collection {
    private String id;
    private String name;
    private String imageUrl;
    private int productCount;
    private List<Product> products;

    public Collection() {
    }

    public Collection(String id, String name, String imageUrl, int productCount) {
        this.id = id;
        this.name = name;
        this.imageUrl = imageUrl;
        this.productCount = productCount;
    }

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

    public int getProductCount() {
        return productCount;
    }

    public void setProductCount(int productCount) {
        this.productCount = productCount;
    }

    public List<Product> getProducts() {
        return products;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
    }
}
