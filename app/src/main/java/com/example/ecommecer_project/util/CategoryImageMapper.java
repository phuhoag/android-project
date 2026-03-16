package com.example.ecommecer_project.util;

import com.example.ecommecer_project.R;

import java.util.HashMap;
import java.util.Map;

/**
 * Helper class to map category names to drawable resources
 */
public class CategoryImageMapper {
    
    private static final Map<String, Integer> categoryImageMap = new HashMap<>();
    
    static {
        // Map Vietnamese category names to drawable resources
        categoryImageMap.put("Đầm", R.drawable.cate_dam);
        categoryImageMap.put("Dam", R.drawable.cate_dam);
        categoryImageMap.put("Dresses", R.drawable.cate_dam);
        categoryImageMap.put("Dress", R.drawable.cate_dam);
        
        categoryImageMap.put("Váy", R.drawable.cate_vay);
        categoryImageMap.put("Vay", R.drawable.cate_vay);
        categoryImageMap.put("Skirts", R.drawable.cate_vay);
        categoryImageMap.put("Skirt", R.drawable.cate_vay);
        
        categoryImageMap.put("Quần Tây", R.drawable.cate_quan_tay);
        categoryImageMap.put("Quan Tay", R.drawable.cate_quan_tay);
        categoryImageMap.put("Trousers", R.drawable.cate_quan_tay);
        categoryImageMap.put("Pants", R.drawable.cate_quan_tay);
        
        categoryImageMap.put("Quần Jean", R.drawable.cate_quan_jean);
        categoryImageMap.put("Quan Jean", R.drawable.cate_quan_jean);
        categoryImageMap.put("Jeans", R.drawable.cate_quan_jean);
        
        categoryImageMap.put("Áo Thun", R.drawable.cate_ao_thun);
        categoryImageMap.put("Ao Thun", R.drawable.cate_ao_thun);
        categoryImageMap.put("T-Shirt", R.drawable.cate_ao_thun);
        categoryImageMap.put("T-Shirts", R.drawable.cate_ao_thun);
        categoryImageMap.put("Tshirt", R.drawable.cate_ao_thun);
        
        categoryImageMap.put("Áo Khoác", R.drawable.cate_ao_khoac);
        categoryImageMap.put("Ao Khoac", R.drawable.cate_ao_khoac);
        categoryImageMap.put("Jacket", R.drawable.cate_ao_khoac);
        categoryImageMap.put("Jackets", R.drawable.cate_ao_khoac);
        categoryImageMap.put("Outerwear", R.drawable.cate_ao_khoac);
        
        categoryImageMap.put("Áo Sơ Mi", R.drawable.cate_ao_so_mi);
        categoryImageMap.put("Ao So Mi", R.drawable.cate_ao_so_mi);
        categoryImageMap.put("Shirt", R.drawable.cate_ao_so_mi);
        categoryImageMap.put("Shirts", R.drawable.cate_ao_so_mi);
        
        categoryImageMap.put("Phụ Kiện", R.drawable.cate_phu_kien);
        categoryImageMap.put("Phu Kien", R.drawable.cate_phu_kien);
        categoryImageMap.put("Accessories", R.drawable.cate_phu_kien);
        categoryImageMap.put("Accessory", R.drawable.cate_phu_kien);
    }
    
    /**
     * Get drawable resource ID for a category name
     * @param categoryName Category name to map
     * @return Drawable resource ID, or 0 if not found
     */
    public static int getImageResource(String categoryName) {
        if (categoryName == null || categoryName.isEmpty()) {
            return 0;
        }
        
        // Try exact match first
        Integer resourceId = categoryImageMap.get(categoryName);
        if (resourceId != null) {
            return resourceId;
        }
        
        // Try case-insensitive match
        for (Map.Entry<String, Integer> entry : categoryImageMap.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(categoryName)) {
                return entry.getValue();
            }
        }
        
        // Try contains match (for partial matching)
        for (Map.Entry<String, Integer> entry : categoryImageMap.entrySet()) {
            if (categoryName.toLowerCase().contains(entry.getKey().toLowerCase()) ||
                entry.getKey().toLowerCase().contains(categoryName.toLowerCase())) {
                return entry.getValue();
            }
        }
        
        return 0; // Not found
    }
    
    /**
     * Get drawable name for a category (for backward compatibility with imageUrl field)
     * @param categoryName Category name
     * @return Drawable resource name (e.g., "cate_dam")
     */
    public static String getImageResourceName(String categoryName) {
        int resourceId = getImageResource(categoryName);
        if (resourceId == R.drawable.cate_dam) return "cate_dam";
        if (resourceId == R.drawable.cate_vay) return "cate_vay";
        if (resourceId == R.drawable.cate_quan_tay) return "cate_quan_tay";
        if (resourceId == R.drawable.cate_quan_jean) return "cate_quan_jean";
        if (resourceId == R.drawable.cate_ao_thun) return "cate_ao_thun";
        if (resourceId == R.drawable.cate_ao_khoac) return "cate_ao_khoac";
        if (resourceId == R.drawable.cate_ao_so_mi) return "cate_ao_so_mi";
        if (resourceId == R.drawable.cate_phu_kien) return "cate_phu_kien";
        return null;
    }
}
