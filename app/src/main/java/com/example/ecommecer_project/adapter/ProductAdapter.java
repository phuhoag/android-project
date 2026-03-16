package com.example.ecommecer_project.adapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.ecommecer_project.R;
import com.example.ecommecer_project.model.Product;
import com.example.ecommecer_project.util.Constants;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

/**
 * Adapter for product grid
 */
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<Product> products = new ArrayList<>();
    private OnProductClickListener listener;

    public interface OnProductClickListener {
        void onProductClick(Product product);
        void onFavoriteClick(Product product);
    }

    public ProductAdapter(OnProductClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        holder.bind(position);
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    public void setProducts(List<Product> products) {
        this.products = products != null ? products : new ArrayList<>();
        android.util.Log.d("ProductAdapter", "setProducts called with " + this.products.size() + " items");
        notifyDataSetChanged();
    }

    class ProductViewHolder extends RecyclerView.ViewHolder {
        private ImageView ivProductImage;
        private TextView tvProductName;
        private TextView tvProductPrice;
        private TextView tvProductRating;
        private FloatingActionButton fabFavorite;

        ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProductImage = itemView.findViewById(R.id.ivProductImage);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvProductPrice = itemView.findViewById(R.id.tvProductPrice);
            tvProductRating = itemView.findViewById(R.id.tvProductRating);
            fabFavorite = itemView.findViewById(R.id.fabFavorite);
        }

        void bind(int position) {
            // CRITICAL: Always get product from the current position
            if (position < 0 || position >= products.size()) {
                android.util.Log.e("ProductAdapter", "Invalid position: " + position);
                return;
            }
            
            final Product currentProduct = products.get(position);
            
            android.util.Log.d("ProductAdapter", "========================================");
            android.util.Log.d("ProductAdapter", "Binding product at position " + position);
            android.util.Log.d("ProductAdapter", "  ID: " + currentProduct.getId());
            android.util.Log.d("ProductAdapter", "  Name: " + currentProduct.getName());
            android.util.Log.d("ProductAdapter", "  Price: $" + currentProduct.getPrice());
            android.util.Log.d("ProductAdapter", "========================================");
            
            tvProductName.setText(currentProduct.getName());
            tvProductPrice.setText(String.format(Locale.US, "$%.0f", currentProduct.getPrice()));
            
            // Display rating
            if (currentProduct.getRating() > 0) {
                tvProductRating.setText(String.format(Locale.US, "%.1f", currentProduct.getRating()));
            } else {
                tvProductRating.setText("0.0");
            }

            // Load image from URL or drawable
            if (currentProduct.getImageUrl() != null && !currentProduct.getImageUrl().isEmpty()) {
                String imageUrl = currentProduct.getImageUrl();
                
                // Check if it's a URL from backend
                if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://") || imageUrl.startsWith("/")) {
                    // Load from URL using Glide
                    String fullUrl = imageUrl.startsWith("/") 
                        ? Constants.BASE_URL.replaceAll("/$", "") + imageUrl 
                        : imageUrl;
                    
                    android.util.Log.d("ProductAdapter", "Loading image from URL: " + fullUrl);
                    Glide.with(itemView.getContext())
                        .load(fullUrl)
                        .placeholder(R.drawable.placeholder_product)
                        .error(R.drawable.placeholder_product)
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .centerCrop()
                        .into(ivProductImage);
                } else {
                    // Try loading from drawable resources
                    int resId = itemView.getContext().getResources()
                        .getIdentifier(imageUrl, "drawable", 
                        itemView.getContext().getPackageName());
                    android.util.Log.d("ProductAdapter", "Loading image: " + imageUrl + ", resId: " + resId);
                    if (resId != 0) {
                        ivProductImage.setImageResource(resId);
                    } else {
                        android.util.Log.e("ProductAdapter", "Image not found: " + imageUrl);
                        ivProductImage.setImageResource(R.drawable.placeholder_product);
                    }
                }
            } else {
                ivProductImage.setImageResource(R.drawable.placeholder_product);
            }

            // Favorite button
            fabFavorite.setImageResource(currentProduct.isFavorite() 
                ? R.drawable.ic_favorite_filled 
                : R.drawable.ic_favorite_border);

            // CRITICAL FIX: Use getAdapterPosition() in click listener to get correct product
            itemView.setOnClickListener(v -> {
                int clickPosition = getAdapterPosition();
                if (clickPosition != RecyclerView.NO_POSITION && clickPosition < products.size() && listener != null) {
                    Product clickedProduct = products.get(clickPosition);
                    android.util.Log.d("ProductAdapter", "========================================");
                    android.util.Log.d("ProductAdapter", "Product CLICKED at position " + clickPosition);
                    android.util.Log.d("ProductAdapter", "  ID: " + clickedProduct.getId());
                    android.util.Log.d("ProductAdapter", "  Name: " + clickedProduct.getName());
                    android.util.Log.d("ProductAdapter", "  Price: $" + clickedProduct.getPrice());
                    android.util.Log.d("ProductAdapter", "  ImageUrl: " + clickedProduct.getImageUrl());
                    android.util.Log.d("ProductAdapter", "========================================");
                    listener.onProductClick(clickedProduct);
                }
            });

            fabFavorite.setOnClickListener(v -> {
                int clickPosition = getAdapterPosition();
                if (clickPosition != RecyclerView.NO_POSITION && listener != null) {
                    Product clickedProduct = products.get(clickPosition);
                    listener.onFavoriteClick(clickedProduct);
                }
            });
        }
    }
}
