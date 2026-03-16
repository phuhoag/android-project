package com.example.ecommecer_project.util;

import android.app.AlertDialog;
import android.content.Context;

/**
 * Helper class to display debug information
 */
public class DebugHelper {
    
    /**
     * Show API connection debug dialog
     * @param context Context
     * @param baseUrl Base URL being used
     */
    public static void showApiDebugDialog(Context context, String baseUrl) {
        String message = "API Configuration:\n\n" +
                "Base URL: " + baseUrl + "\n\n" +
                "Login Endpoint: " + baseUrl + "api/users/login\n\n" +
                "Network: " + NetworkUtils.getNetworkType(context) + "\n\n" +
                "Tips:\n" +
                "- Emulator: use 10.0.2.2:8080\n" +
                "- Physical device: use computer's IP\n" +
                "- Ensure Spring server is running\n" +
                "- Check firewall settings";
        
        new AlertDialog.Builder(context)
                .setTitle("API Debug Info")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }
    
    /**
     * Show server check instructions
     * @param context Context
     */
    public static void showServerCheckDialog(Context context) {
        String message = "Spring MVC Server Checklist:\n\n" +
                "1. ✓ Server running on port 8080?\n" +
                "2. ✓ Test in browser:\n" +
                "   http://localhost:8080/api/users\n\n" +
                "3. ✓ Endpoint exists:\n" +
                "   GET /api/users/login?email=xxx&password=xxx\n\n" +
                "4. ✓ CORS enabled for mobile?\n\n" +
                "5. ✓ Using correct URL:\n" +
                "   - Emulator: 10.0.2.2:8080\n" +
                "   - Device: Your PC IP address";
        
        new AlertDialog.Builder(context)
                .setTitle("Server Connection Failed")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .setNegativeButton("Copy URL", (dialog, which) -> {
                    // Could add copy to clipboard functionality
                })
                .show();
    }
}
