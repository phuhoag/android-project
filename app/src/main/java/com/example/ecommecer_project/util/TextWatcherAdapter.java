package com.example.ecommecer_project.util;

import android.text.Editable;
import android.text.TextWatcher;

/**
 * Abstract adapter class for TextWatcher
 * Allows implementing only needed methods
 */
public abstract class TextWatcherAdapter implements TextWatcher {
    
    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        // Optional override
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
        // Optional override
    }

    @Override
    public void afterTextChanged(Editable s) {
        // Optional override
    }
}
