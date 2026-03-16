package com.example.ecommecer_project.model;

import android.os.Parcel;
import android.os.Parcelable;
import com.google.gson.annotations.SerializedName;

/**
 * Product model class - Using Parcelable for efficient Android data transfer
 */
public class Product implements Parcelable {
    
    @SerializedName("id")
    private String id;
    
    @SerializedName("name")
    private String name;
    
    @SerializedName("description")
    private String description;
    
    @SerializedName("price")
    private double price;
    
    @SerializedName("imageUrl")
    private String imageUrl;
    
    @SerializedName("galleryImages")  
    private String galleryImages;  // Comma-separated gallery image URLs from backend
    
    @SerializedName("category")
    private String category;
    
    @SerializedName("stock")
    private int stock;
    
    @SerializedName("rating")
    private double rating;
    
    @SerializedName("reviewCount")
    private int reviewCount;
    
    private boolean isFavorite;

    public Product() {
    }

    public Product(String id, String name, String description, double price, String imageUrl) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.imageUrl = imageUrl;
    }

    // Parcelable implementation
    protected Product(Parcel in) {
        id = in.readString();
        name = in.readString();
        description = in.readString();
        price = in.readDouble();
        imageUrl = in.readString();
        galleryImages = in.readString();
        category = in.readString();
        stock = in.readInt();
        rating = in.readDouble();
        reviewCount = in.readInt();
        isFavorite = in.readByte() != 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(name);
        dest.writeString(description);
        dest.writeDouble(price);
        dest.writeString(imageUrl);
        dest.writeString(galleryImages);
        dest.writeString(category);
        dest.writeInt(stock);
        dest.writeDouble(rating);
        dest.writeInt(reviewCount);
        dest.writeByte((byte) (isFavorite ? 1 : 0));
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<Product> CREATOR = new Creator<Product>() {
        @Override
        public Product createFromParcel(Parcel in) {
            return new Product(in);
        }

        @Override
        public Product[] newArray(int size) {
            return new Product[size];
        }
    };

    // Getters
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public double getPrice() {
        return price;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getGalleryImages() {
        return galleryImages;
    }

    /**
     * Get gallery images as array
     * @return Array of gallery image URLs, empty array if none
     */
    public String[] getGalleryImagesArray() {
        if (galleryImages == null || galleryImages.isEmpty()) {
            return new String[0];
        }
        return galleryImages.split(",");
    }

    public String getCategory() {
        return category;
    }

    public int getStock() {
        return stock;
    }

    public double getRating() {
        return rating;
    }

    public int getReviewCount() {
        return reviewCount;
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    // Setters
    public void setId(String id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void setGalleryImages(String galleryImages) {
        this.galleryImages = galleryImages;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public void setReviewCount(int reviewCount) {
        this.reviewCount = reviewCount;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }
}
