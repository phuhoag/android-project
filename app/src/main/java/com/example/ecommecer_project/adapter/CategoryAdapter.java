package com.example.ecommecer_project.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.ecommecer_project.R;
import com.example.ecommecer_project.util.Constants;
import com.google.android.material.card.MaterialCardView;
import com.example.ecommecer_project.model.Category;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for category horizontal list
 */
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    private List<Category> categories = new ArrayList<>();
    private OnCategoryClickListener listener;

    public interface OnCategoryClickListener {
        void onCategoryClick(Category category);
    }

    public CategoryAdapter(OnCategoryClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = categories.get(position);
        holder.bind(category);
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    public void setCategories(List<Category> categories) {
        this.categories = categories;
        notifyDataSetChanged();
    }

    public List<Category> getCategories() {
        return categories;
    }

    class CategoryViewHolder extends RecyclerView.ViewHolder {
        private MaterialCardView cvCategoryImage;
        private ImageView ivCategoryImage;
        private TextView tvCategoryName;

        CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            cvCategoryImage = itemView.findViewById(R.id.cvCategoryImage);
            ivCategoryImage = itemView.findViewById(R.id.ivCategoryImage);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
        }

        void bind(Category category) {
            tvCategoryName.setText(category.getName());
            
            // Set border color and width based on active state
            if (category.isActive()) {
                cvCategoryImage.setStrokeColor(itemView.getContext().getColor(R.color.category_border_active));
                cvCategoryImage.setStrokeWidth(4);
            } else {
                cvCategoryImage.setStrokeColor(itemView.getContext().getColor(R.color.category_border));
                cvCategoryImage.setStrokeWidth(2);
            }
            
            // Load image from URL or drawable
            if (category.getImageUrl() != null && !category.getImageUrl().isEmpty()) {
                String imageUrl = category.getImageUrl();
                
                // Check if it's a URL from backend
                if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://") || imageUrl.startsWith("/")) {
                    // Load from URL using Glide
                    String fullUrl = imageUrl.startsWith("/") 
                        ? Constants.BASE_URL.replaceAll("/$", "") + imageUrl 
                        : imageUrl;
                    
                    android.util.Log.d("CategoryAdapter", "Loading image from URL: " + fullUrl);
                    Glide.with(itemView.getContext())
                        .load(fullUrl)
                        .placeholder(R.drawable.placeholder_category)
                        .error(R.drawable.placeholder_category)
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .centerCrop()
                        .into(ivCategoryImage);
                } else {
                    // Try loading from drawable resources (backward compatibility)
                    int resId = itemView.getContext().getResources()
                        .getIdentifier(imageUrl, "drawable", 
                        itemView.getContext().getPackageName());
                    if (resId != 0) {
                        ivCategoryImage.setImageResource(resId);
                    } else {
                        android.util.Log.e("CategoryAdapter", "Image not found: " + imageUrl);
                        ivCategoryImage.setImageResource(R.drawable.placeholder_category);
                    }
                }
            } else {
                ivCategoryImage.setImageResource(R.drawable.placeholder_category);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCategoryClick(category);
                }
            });
        }
    }
}
