package com.example.ecommecer_project.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.ecommecer_project.model.Product;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Manager class for handling favorite products
 */
public class FavoritesManager {
    private static FavoritesManager instance;
    private static final String PREFS_NAME = "favorites_prefs";
    private static final String KEY_FAVORITE_IDS = "favorite_ids";
    private static final String KEY_FAVORITE_PRODUCTS = "favorite_products";
    
    private SharedPreferences prefs;
    private Gson gson;
    private Set<String> favoriteIds;
    private List<Product> favoriteProducts;
    private List<OnFavoritesChangeListener> listeners;

    public interface OnFavoritesChangeListener {
        void onFavoritesChanged();
    }

    private FavoritesManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
        listeners = new ArrayList<>();
        loadFavorites();
    }

    public static synchronized FavoritesManager getInstance(Context context) {
        if (instance == null) {
            instance = new FavoritesManager(context);
        }
        return instance;
    }

    private void loadFavorites() {
        // Load favorite IDs
        Set<String> savedIds = prefs.getStringSet(KEY_FAVORITE_IDS, new HashSet<>());
        favoriteIds = new HashSet<>(savedIds);

        // Load favorite products
        String json = prefs.getString(KEY_FAVORITE_PRODUCTS, null);
        if (json != null) {
            Type type = new TypeToken<List<Product>>(){}.getType();
            favoriteProducts = gson.fromJson(json, type);
        } else {
            favoriteProducts = new ArrayList<>();
        }
    }

    private void saveFavorites() {
        SharedPreferences.Editor editor = prefs.edit();
        
        // Save IDs
        editor.putStringSet(KEY_FAVORITE_IDS, favoriteIds);
        
        // Save products as JSON
        String json = gson.toJson(favoriteProducts);
        editor.putString(KEY_FAVORITE_PRODUCTS, json);
        
        editor.apply();
        notifyListeners();
    }

    public void addFavorite(Product product) {
        if (product == null || product.getId() == null) return;
        
        if (!favoriteIds.contains(product.getId())) {
            favoriteIds.add(product.getId());
            product.setFavorite(true);
            
            // Add product to list if not already there
            boolean exists = false;
            for (Product p : favoriteProducts) {
                if (p.getId().equals(product.getId())) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                favoriteProducts.add(product);
            }
            
            saveFavorites();
        }
    }

    public void removeFavorite(Product product) {
        if (product == null || product.getId() == null) return;
        
        favoriteIds.remove(product.getId());
        product.setFavorite(false);
        
        // Remove from products list
        Product toRemove = null;
        for (Product p : favoriteProducts) {
            if (p.getId().equals(product.getId())) {
                toRemove = p;
                break;
            }
        }
        if (toRemove != null) {
            favoriteProducts.remove(toRemove);
        }
        
        saveFavorites();
    }

    public void toggleFavorite(Product product) {
        if (isFavorite(product)) {
            removeFavorite(product);
        } else {
            addFavorite(product);
        }
    }

    public boolean isFavorite(Product product) {
        return product != null && product.getId() != null && favoriteIds.contains(product.getId());
    }

    public boolean isFavorite(String productId) {
        return productId != null && favoriteIds.contains(productId);
    }

    public List<Product> getFavoriteProducts() {
        return new ArrayList<>(favoriteProducts);
    }

    public int getFavoriteCount() {
        return favoriteIds.size();
    }

    public void clearAllFavorites() {
        favoriteIds.clear();
        favoriteProducts.clear();
        saveFavorites();
    }

    public void addListener(OnFavoritesChangeListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(OnFavoritesChangeListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        for (OnFavoritesChangeListener listener : listeners) {
            listener.onFavoritesChanged();
        }
    }

    // Sync favorite state with product
    public void syncProductFavoriteState(Product product) {
        if (product != null && product.getId() != null) {
            product.setFavorite(favoriteIds.contains(product.getId()));
        }
    }

    public void syncProductsFavoriteState(List<Product> products) {
        if (products != null) {
            for (Product product : products) {
                syncProductFavoriteState(product);
            }
        }
    }
}
