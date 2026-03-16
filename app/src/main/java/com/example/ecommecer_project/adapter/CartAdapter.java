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
import com.example.ecommecer_project.model.CartItem;
import com.example.ecommecer_project.util.Constants;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for shopping cart items
 */
public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private List<CartItem> cartItems = new ArrayList<>();
    private OnCartItemActionListener listener;

    public interface OnCartItemActionListener {
        void onQuantityChanged(CartItem item, int newQuantity);
        void onDeleteItem(CartItem item);
        void onItemClick(CartItem item);
    }

    public CartAdapter(OnCartItemActionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem cartItem = cartItems.get(position);
        holder.bind(cartItem);
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    public void setCartItems(List<CartItem> items) {
        this.cartItems = items != null ? items : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void updateItem(int position, CartItem item) {
        if (position >= 0 && position < cartItems.size()) {
            cartItems.set(position, item);
            notifyItemChanged(position);
        }
    }

    public void removeItem(int position) {
        if (position >= 0 && position < cartItems.size()) {
            cartItems.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, cartItems.size());
        }
    }

    class CartViewHolder extends RecyclerView.ViewHolder {
        private ImageView ivProductImage;
        private TextView tvProductName;
        private TextView tvProductSize;
        private TextView tvProductPrice;
        private TextView tvQuantity;
        private MaterialButton btnDecrease;
        private MaterialButton btnIncrease;
        private ImageView ivDelete;

        CartViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProductImage = itemView.findViewById(R.id.ivProductImage);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvProductSize = itemView.findViewById(R.id.tvProductSize);
            tvProductPrice = itemView.findViewById(R.id.tvProductPrice);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            btnDecrease = itemView.findViewById(R.id.btnDecrease);
            btnIncrease = itemView.findViewById(R.id.btnIncrease);
            ivDelete = itemView.findViewById(R.id.ivDelete);
        }

        void bind(CartItem cartItem) {
            if (cartItem == null || cartItem.getProduct() == null) {
                return;
            }

            // Set product details
            tvProductName.setText(cartItem.getProduct().getName());
            tvProductSize.setText("Size: " + (cartItem.getSize() != null ? cartItem.getSize() : "M"));
            tvProductPrice.setText(String.format(Locale.US, "$%.0f", cartItem.getSubtotal()));
            tvQuantity.setText(String.valueOf(cartItem.getQuantity()));

            // Load product image from URL or drawable
            if (cartItem.getProduct().getImageUrl() != null && !cartItem.getProduct().getImageUrl().isEmpty()) {
                String imageUrl = cartItem.getProduct().getImageUrl();
                
                // Check if it's a URL from backend
                if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://") || imageUrl.startsWith("/")) {
                    // Load from URL using Glide
                    String fullUrl = imageUrl.startsWith("/") 
                        ? Constants.BASE_URL.replaceAll("/$", "") + imageUrl 
                        : imageUrl;
                    
                    android.util.Log.d("CartAdapter", "Loading image from URL: " + fullUrl);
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
                    if (resId != 0) {
                        ivProductImage.setImageResource(resId);
                    } else {
                        android.util.Log.w("CartAdapter", "Image not found: " + imageUrl);
                        ivProductImage.setImageResource(R.drawable.placeholder_product);
                    }
                }
            } else {
                ivProductImage.setImageResource(R.drawable.placeholder_product);
            }

            // Decrease quantity button
            btnDecrease.setOnClickListener(v -> {
                int currentQuantity = cartItem.getQuantity();
                if (currentQuantity > 1) {
                    int newQuantity = currentQuantity - 1;
                    cartItem.setQuantity(newQuantity);
                    tvQuantity.setText(String.valueOf(newQuantity));
                    tvProductPrice.setText(String.format(Locale.US, "$%.0f", cartItem.getSubtotal()));
                    if (listener != null) {
                        listener.onQuantityChanged(cartItem, newQuantity);
                    }
                }
            });

            // Increase quantity button
            btnIncrease.setOnClickListener(v -> {
                int currentQuantity = cartItem.getQuantity();
                int newQuantity = currentQuantity + 1;
                cartItem.setQuantity(newQuantity);
                tvQuantity.setText(String.valueOf(newQuantity));
                tvProductPrice.setText(String.format(Locale.US, "$%.0f", cartItem.getSubtotal()));
                if (listener != null) {
                    listener.onQuantityChanged(cartItem, newQuantity);
                }
            });

            // Delete button
            ivDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteItem(cartItem);
                }
            });

            // Item click
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(cartItem);
                }
            });
        }
    }
}
