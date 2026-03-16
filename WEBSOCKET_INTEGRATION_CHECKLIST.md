# WebSocket Integration Checklist

## ✅ Pre-Implementation Checklist

- [ ] Android project synced with Gradle
- [ ] Spring Boot backend running or ready to run
- [ ] Device/Emulator has internet access
- [ ] IDE updated and no compilation errors elsewhere
- [ ] Read WEBSOCKET_QUICK_START.md

---

## ✅ Code Integration Checklist

### 1. Dependencies Added

- [ ] Opened `app/build.gradle.kts`
- [ ] Confirmed WebSocket libraries added:
  - [ ] `com.squareup.okhttp3:okhttp:4.11.0`
  - [ ] `org.java-websocket:Java-WebSocket:1.5.4`
- [ ] Build project: `Build → Rebuild Project`
- [ ] No gradle sync errors

### 2. New Files Created

- [ ] `WebSocketManager.java` exists in `util/`
- [ ] `CartWebSocketListener.java` exists in `util/`
- [ ] `CartWebSocketEvent.java` exists in `model/`
- [ ] All files compile without errors

### 3. Files Updated

- [ ] `CartSyncHelper.java` has WebSocket methods:
  - [ ] `initializeWebSocket()`
  - [ ] `closeWebSocket()`
  - [ ] `isWebSocketConnected()`
- [ ] `CartManager.java` has helper methods:
  - [ ] `getContext()`
  - [ ] `removeFromCart(Integer itemId)`
  - [ ] `updateCartItemQuantity(Integer productId, int quantity)`
- [ ] `CartItemDTO.java` has `toProduct()` method
- [ ] All updates compile successfully

### 4. Configuration

- [ ] `WebSocketManager.java` line 25-26 reviewed
- [ ] WebSocket URL configured:
  - [ ] For emulator: `ws://10.0.2.2:8080/ws-cart`
  - [ ] For real device: Updated to correct IP
- [ ] Backend server tested and accessible

---

## ✅ Activity Integration Checklist

### LoginActivity

- [ ] Added field: `private CartSyncHelper cartSyncHelper;`
- [ ] Initialize in `onCreate()`: `cartSyncHelper = new CartSyncHelper(this);`
- [ ] After login success:
  ```java
  cartSyncHelper.initializeWebSocket();
  ```
- [ ] Test: Login and check logs for `✅ WebSocket connected!`

### ProductDetailActivity / CollectionsActivity

- [ ] Added field: `private CartSyncHelper cartSyncHelper;`
- [ ] Initialize in `onCreate()`: `cartSyncHelper = new CartSyncHelper(this);`
- [ ] In add to cart method:
  ```java
  cartSyncHelper.addItemToBackend(product, quantity, size, listener);
  ```
- [ ] Listener handles success/failure
- [ ] Test: Add item and check user feedback

### CartActivity

- [ ] Display connection status (optional):
  ```java
  if (webSocketManager.isConnected()) {
      // Show "Connected" indicator
  } else {
      // Show "Offline" indicator
  }
  ```
- [ ] Refresh/load cart data
- [ ] Test: View cart and confirm items display

### LogoutActivity / SettingsActivity

- [ ] Added field: `private CartSyncHelper cartSyncHelper;`
- [ ] Initialize in `onCreate()`: `cartSyncHelper = new CartSyncHelper(this);`
- [ ] Before logout:
  ```java
  cartSyncHelper.closeWebSocket();
  sessionManager.logout();
  ```
- [ ] Test: Logout and check logs for clean disconnect

### MainActivity (Optional)

- [ ] Load cart on app launch (optional):
  ```java
  cartSyncHelper.loadCartFromBackend(listener);
  ```
- [ ] Test: App launches and cart loads

---

## ✅ Build & Compile Checklist

- [ ] No red error markers in IDE
- [ ] Project builds successfully:
  ```
  Build → Build Project
  ```
- [ ] No warning messages about imports
- [ ] APK builds successfully (if testing release build)

---

## ✅ Backend Readiness Checklist

- [ ] Spring Boot has WebSocket dependency:
  ```gradle
  implementation 'org.springframework.boot:spring-boot-starter-websocket'
  ```
- [ ] Backend has `/ws-cart` endpoint configured
- [ ] CORS enabled (if needed)
- [ ] Backend can accept JWT tokens in WebSocket auth message
- [ ] Database has cart tables:
  - [ ] `carts` table
  - [ ] `cart_items` table
  - [ ] `users` table

---

## ✅ Testing Checklist

### Test 1: Connectivity

- [ ] Launch app on emulator/device
- [ ] Navigate to login
- [ ] Login with valid credentials
- [ ] Check Logcat for: `D/WebSocketManager: ✅ WebSocket connected!`
- [ ] Check Logcat for: `D/WebSocketManager: ✅ Auth token sent to server`

### Test 2: Add to Cart

- [ ] Login successful
- [ ] Browse products screen
- [ ] Select a product
- [ ] Add to cart with size/quantity
- [ ] Check Logcat for: `D/CartSyncHelper: ✅ SUCCESS: Item added to backend cart`
- [ ] Check Logcat for: `D/CartSyncHelper: 📤 Sending WebSocket notification: ITEM_ADDED`
- [ ] Verify cart count updated in UI

### Test 3: Multi-Device Sync (2 devices)

- [ ] Setup: 2 devices/emulators with app installed
- [ ] Device A: Login with user account
- [ ] Device B: Login with **same** user account
- [ ] Device A: Add product to cart
- [ ] Device B: **Without refreshing**, observe if cart updates automatically
- [ ] Pull to refresh on Device B to confirm
- [ ] Check logs on Device B for WebSocket events received

### Test 4: Offline Recovery

- [ ] Start backend server
- [ ] Login on app
- [ ] Add item to cart (verify success)
- [ ] Stop backend (kill gradlew window)
- [ ] Check Logcat: `⚠️ WebSocket closed`
- [ ] Restart backend (gradlew bootRun)
- [ ] Check Logcat: `✅ WebSocket connected! (Reconnected)`
- [ ] Verify cart still has items

### Test 5: Logout

- [ ] Navigate to Settings/Logout
- [ ] Click logout
- [ ] Check Logcat for: WebSocket disconnect message
- [ ] Verify redirected to login screen
- [ ] Check no lingering WebSocket connections

---

## ✅ Debugging Checklist

If issues occur:

- [ ] Check logs in Logcat (filter: "WebSocket")
- [ ] Verify backend server is running
- [ ] Verify WebSocket URL matches backend config
- [ ] Check INTERNET permission in AndroidManifest.xml:
  ```xml
  <uses-permission android:name="android.permission.INTERNET" />
  ```
- [ ] Check network connectivity on device
- [ ] For emulator issues:
  - [ ] Verify `10.0.2.2` (not `localhost`)
  - [ ] Verify backend accessible on same network
- [ ] For real device issues:
  - [ ] Update WebSocketManager.java with correct IP
  - [ ] Both device and backend on same network
  - [ ] Port 8080 not blocked by firewall

### Common Issues & Solutions

| Issue                              | Solution                                            |
| ---------------------------------- | --------------------------------------------------- |
| "WebSocket not connecting"         | Check backend running, URL correct                  |
| "User not logged in"               | Ensure login completed before WebSocket init        |
| "Logcat showing no WebSocket logs" | Check filter includes "WebSocket" and "Debug" level |
| "Backend says 401 Unauthorized"    | JWT token not sent properly - check SessionManager  |
| "Real device WebSocket fails"      | Use device IP instead of `10.0.2.2`                 |
| "Emulator WebSocket fails"         | Use `10.0.2.2` not `localhost`                      |

---

## ✅ Production Readiness Checklist

- [ ] All tests pass locally
- [ ] Logs are clean (no error messages)
- [ ] Graceful fallback if WebSocket unavailable
- [ ] User feedback for sync status
- [ ] No memory leaks in WebSocket connections
- [ ] Performance acceptable (<500ms lag)
- [ ] All activities properly integrated
- [ ] Documentation updated for your team
- [ ] Code reviewed by team lead
- [ ] Ready for beta testing

---

## ✅ Post-Integration Checklist

- [ ] Document WebSocket URL in dev guide
- [ ] Add connection status indicator to UI
- [ ] Monitor logs in production
- [ ] Track any WebSocket errors/issues
- [ ] Plan for WebSocket server scaling if needed
- [ ] Update app version number
- [ ] Create release notes mentioning real-time cart sync

---

## 📝 Notes

```
Date Started: _______________
Date Completed: _______________
Tested By: _______________
Notes:
_____________________________________________________________________
_____________________________________________________________________
_____________________________________________________________________
```

---

## ✅ Final Verification

Run through all steps one more time:

1. **Build:**

   ```
   Build → Clean Project
   Build → Rebuild Project
   ✅ No errors
   ```

2. **Run on Device:**

   ```
   Select device
   Run → Run 'app'
   ✅ App launches
   ```

3. **Test Login:**

   ```
   Enter credentials
   Click login
   ✅ WebSocket connects (check logs)
   ```

4. **Test Add to Cart:**

   ```
   Browse product
   Add to cart
   ✅ Local and backend sync successful
   ```

5. **Test Logout:**
   ```
   Click logout
   ✅ WebSocket disconnects cleanly
   ```

---

## 🎉 Completion Status

- [ ] All checklists completed
- [ ] App tested thoroughly
- [ ] Ready for production deployment
- [ ] Team notified of new feature
- [ ] Monitoring setup for WebSocket health

---

**🚀 Status: READY FOR LAUNCH**

Date: ******\_\_\_******
Signature: ******\_\_\_******

---

## Quick Reference

**Files Created:**

- WebSocketManager.java
- CartWebSocketListener.java
- CartWebSocketEvent.java

**Files Modified:**

- build.gradle.kts
- CartSyncHelper.java
- CartManager.java
- CartItemDTO.java

**Documentation:**

- WEBSOCKET_QUICK_START.md
- WEBSOCKET_IMPLEMENTATION_GUIDE.md
- WEBSOCKET_CODE_EXAMPLES.md
- WEBSOCKET_SUMMARY.md
- This checklist

**Time Estimate:** 2-4 hours for full integration

**Difficulty:** Medium (straightforward integration)

**Support:** See documentation files for detailed help

---

Happy testing! 🎉
