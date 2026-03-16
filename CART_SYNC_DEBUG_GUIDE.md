# DEBUG GUIDE - Cart Sync Issue

## Problem
- User logs in on Android app (phu2026@gmail.com)
- Adds product to cart in Collections screen
- Logs in on Web app with same account
- Cart is empty on web

## Debug Steps

### 1. Check Android App Login Status

Add this to CollectionsActivity onCreate():
```java
Log.d("CollectionsActivity", "User logged in: " + sessionManager.isLoggedIn());
Log.d("CollectionsActivity", "User ID: " + sessionManager.getUserId());
Log.d("CollectionsActivity", "Access Token: " + sessionManager.getAccessToken());
```

### 2. Check If API Is Being Called

In CartSyncHelper.addItemToBackend(), the logs should show:
- "Item added to backend cart: [product name]" if successful
- "Failed to add item: [error code]" if failed
- "Error adding item: [error message]" if network error

### 3. Check Backend API

Test the API directly:
```bash
# Get user token by logging in
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"phu2026@gmail.com","password":"123456"}'

# Use the accessToken from response
# Add item to cart
curl -X POST http://localhost:8080/api/cart/items \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer [YOUR_ACCESS_TOKEN]" \
  -d '{"productId":1,"quantity":1,"size":"M","color":null}'

# Check cart
curl -X GET http://localhost:8080/api/cart \
  -H "Authorization: Bearer [YOUR_ACCESS_TOKEN]"
```

### 4. Check Web App Cart Loading

In web browser console when logged in:
- Check Network tab for /cart requests
- Check if cart data is being loaded from database

## Common Issues

### Issue 1: sessionManager.isLoggedIn() returns false
- User is not actually logged in
- Session expired
- Token not saved properly

### Issue 2: API returns 401 Unauthorized
- JWT token invalid or expired
- Token not sent with request
- Backend JWT filter not configured

### Issue 3: API returns 404 Not Found
- Wrong endpoint URL
- Backend route not configured

### Issue 4: Product ID mismatch
- Android sending String ID
- Backend expecting Integer ID
- Conversion error

## Quick Fix Test

Try this in ProductDetailActivity.syncCartWithBackend():
```java
private void syncCartWithBackend(Product product, int quantity, String size) {
    Log.d("ProductDetail", "=== SYNC CART DEBUG ===");
    Log.d("ProductDetail", "Product ID: " + product.getId());
    Log.d("ProductDetail", "Product Name: " + product.getName());
    Log.d("ProductDetail", "Quantity: " + quantity);
    Log.d("ProductDetail", "Size: " + size);
    Log.d("ProductDetail", "User logged in: " + sessionManager.isLoggedIn());
    Log.d("ProductDetail", "User ID: " + sessionManager.getUserId());
    Log.d("ProductDetail", "Has token: " + (sessionManager.getAccessToken() != null));
    
    cartSyncHelper.addItemToBackend(product, quantity, size, new CartSyncHelper.OnSyncCompleteListener() {
        @Override
        public void onSyncComplete() {
            Log.d("ProductDetail", "✅ Cart synced successfully!");
            Toast.makeText(ProductDetailActivity.this, "Synced with server", Toast.LENGTH_SHORT).show();
        }

        @Override
        public void onSyncFailed(String error) {
            Log.e("ProductDetail", "❌ Cart sync failed: " + error);
            Toast.makeText(ProductDetailActivity.this, "Sync failed: " + error, Toast.LENGTH_LONG).show();
        }
    });
}
```
