package com.example.ecommecer_project.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommecer_project.R;
import com.example.ecommecer_project.model.Collection;

import java.util.ArrayList;
import java.util.List;

public class CollectionAdapter extends RecyclerView.Adapter<CollectionAdapter.CollectionViewHolder> {

    private Context context;
    private List<Collection> collections;
    private OnCollectionClickListener listener;

    public interface OnCollectionClickListener {
        void onCollectionClick(Collection collection);
    }

    public CollectionAdapter(Context context) {
        this.context = context;
        this.collections = new ArrayList<>();
    }

    public void setOnCollectionClickListener(OnCollectionClickListener listener) {
        this.listener = listener;
    }

    public void setCollections(List<Collection> collections) {
        this.collections = collections;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CollectionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_collection, parent, false);
        return new CollectionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CollectionViewHolder holder, int position) {
        Collection collection = collections.get(position);
        holder.bind(collection);
    }

    @Override
    public int getItemCount() {
        return collections.size();
    }

    class CollectionViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCollectionImage;
        TextView tvCollectionName;
        TextView tvProductCount;

        public CollectionViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCollectionImage = itemView.findViewById(R.id.ivCollectionImage);
            tvCollectionName = itemView.findViewById(R.id.tvCollectionName);
            tvProductCount = itemView.findViewById(R.id.tvProductCount);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onCollectionClick(collections.get(position));
                    }
                }
            });
        }

        public void bind(Collection collection) {
            tvCollectionName.setText(collection.getName());
            tvProductCount.setText(collection.getProductCount() + " Products");
            
            // Load collection image from JPG files (collection_1.jpg to collection_6.jpg)
            int imageResource = R.drawable.ic_collections;
            String imageUrl = collection.getImageUrl();
            
            // If imageUrl contains a drawable name, try to load it
            if (imageUrl != null && !imageUrl.isEmpty() && !imageUrl.startsWith("http")) {
                try {
                    int resId = context.getResources().getIdentifier(
                        imageUrl, "drawable", context.getPackageName());
                    if (resId != 0) {
                        imageResource = resId;
                    }
                } catch (Exception e) {
                    // Use default image
                }
            } else {
                // Try to load by collection ID
                try {
                    int collectionId = Integer.parseInt(collection.getId());
                    String resourceName = "collection_" + collectionId;
                    int resId = context.getResources().getIdentifier(
                        resourceName, "drawable", context.getPackageName());
                    if (resId != 0) {
                        imageResource = resId;
                    }
                } catch (NumberFormatException e) {
                    // Use default image
                }
            }
            
            ivCollectionImage.setImageResource(imageResource);
            
            // TODO: Load image from URL using Glide or Picasso for remote images
            // if (imageUrl != null && imageUrl.startsWith("http")) {
            //     Glide.with(context)
            //         .load(imageUrl)
            //         .placeholder(imageResource)
            //         .into(ivCollectionImage);
            // }
        }
    }
}
