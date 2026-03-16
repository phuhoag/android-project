package com.example.ecommecer_project.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.ecommecer_project.R;
import com.example.ecommecer_project.util.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for product image gallery ViewPager2
 */
public class GalleryAdapter extends RecyclerView.Adapter<GalleryAdapter.GalleryViewHolder> {

    private List<String> imageNames = new ArrayList<>();

    public void setImages(List<String> imageNames) {
        this.imageNames = imageNames != null ? imageNames : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GalleryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_gallery_image, parent, false);
        return new GalleryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GalleryViewHolder holder, int position) {
        holder.bind(imageNames.get(position));
    }

    @Override
    public int getItemCount() {
        return imageNames.size();
    }

    static class GalleryViewHolder extends RecyclerView.ViewHolder {
        private ImageView ivGalleryImage;

        GalleryViewHolder(@NonNull View itemView) {
            super(itemView);
            ivGalleryImage = itemView.findViewById(R.id.ivGalleryImage);
        }

        void bind(String imageName) {
            if (imageName != null && !imageName.isEmpty()) {
                // Check if it's a URL from backend
                if (imageName.startsWith("http://") || imageName.startsWith("https://") || imageName.startsWith("/")) {
                    // Load from URL using Glide
                    String fullUrl = imageName.startsWith("/") 
                        ? Constants.BASE_URL.replaceAll("/$", "") + imageName 
                        : imageName;
                    
                    android.util.Log.d("GalleryAdapter", "Loading image from URL: " + fullUrl);
                    Glide.with(itemView.getContext())
                        .load(fullUrl)
                        .placeholder(R.drawable.placeholder_product)
                        .error(R.drawable.placeholder_product)
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .centerCrop()
                        .into(ivGalleryImage);
                } else {
                    // Try loading from drawable resources
                    int resId = itemView.getContext().getResources()
                            .getIdentifier(imageName, "drawable",
                                    itemView.getContext().getPackageName());
                    if (resId != 0) {
                        ivGalleryImage.setImageResource(resId);
                    } else {
                        android.util.Log.e("GalleryAdapter", "Image not found: " + imageName);
                        ivGalleryImage.setImageResource(R.drawable.placeholder_product);
                    }
                }
            }
        }
    }
}
