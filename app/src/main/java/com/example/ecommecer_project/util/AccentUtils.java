package com.example.ecommecer_project.util;

import java.text.Normalizer;

/**
 * Utility class to handle Vietnamese accent normalization
 * Converts 'đ', 'Đ', 'ă', 'Ă', etc. to their base form 'd', 'a', etc.
 */
public class AccentUtils {
    
    /**
     * Remove accents from Vietnamese text
     * Example: "Đầm" -> "Dam"
     * 
     * @param text Input text with accents
     * @return Text with accents removed
     */
    public static String removeAccents(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        
        // Normalize to NFD (Decomposed form)
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFD);
        
        // Remove combining diacritical marks (accents)
        return normalized.replaceAll("\\p{M}", "");
    }
    
    /**
     * Normalize text for accent-insensitive comparison
     * Converts to lowercase and removes accents
     * 
     * @param text Input text
     * @return Normalized text
     */
    public static String normalizeForSearch(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return removeAccents(text).toLowerCase();
    }
}
