package com.example.ecommecer_project.view.cart;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ecommecer_project.R;
import com.example.ecommecer_project.data.api.OrderApi;
import com.example.ecommecer_project.data.api.RetrofitClient;
import com.example.ecommecer_project.model.CartItem;
import com.example.ecommecer_project.model.OrderEmailRequest;
import com.example.ecommecer_project.util.CartManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CheckoutActivity extends AppCompatActivity {

    private static final double SHIPPING_COST = 10.0;
    private static final String ADMIN_EMAIL = "11a8hoangkimquyphu@gmail.com";
    
    private TextView tvItemCount, tvSubtotalAmount, tvShippingAmount, tvTotalAmount;
    private TextInputEditText etEmail, etPhone, etFullName, etAddress, etCity, etPostalCode;
    private RadioGroup rgPaymentMethod;
    private MaterialButton btnPlaceOrder;
    
    private List<CartItem> cartItems;
    private double subtotal;
    private double total;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        // Initialize views
        initViews();
        
        // Setup toolbar
        setupToolbar();
        
        // Load cart data
        loadCartData();
        
        // Setup listeners
        setupListeners();
    }

    private void initViews() {
        tvItemCount = findViewById(R.id.tvItemCount);
        tvSubtotalAmount = findViewById(R.id.tvSubtotalAmount);
        tvShippingAmount = findViewById(R.id.tvShippingAmount);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etFullName = findViewById(R.id.etFullName);
        etAddress = findViewById(R.id.etAddress);
        etCity = findViewById(R.id.etCity);
        etPostalCode = findViewById(R.id.etPostalCode);
        
        rgPaymentMethod = findViewById(R.id.rgPaymentMethod);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void loadCartData() {
        CartManager cartManager = CartManager.getInstance(this);
        cartItems = cartManager.getCartItems();
        
        if (cartItems.isEmpty()) {
            Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Calculate totals
        subtotal = cartManager.getTotalPrice();
        total = subtotal + SHIPPING_COST;
        
        // Update UI
        tvItemCount.setText(String.valueOf(cartItems.size()));
        tvSubtotalAmount.setText(String.format(Locale.US, "$%.2f", subtotal));
        tvShippingAmount.setText(String.format(Locale.US, "$%.2f", SHIPPING_COST));
        tvTotalAmount.setText(String.format(Locale.US, "$%.2f", total));
    }

    private void setupListeners() {
        btnPlaceOrder.setOnClickListener(v -> placeOrder());
    }

    private void placeOrder() {
        // Validate inputs
        if (!validateInputs()) {
            return;
        }
        
        // Disable button to prevent double submission
        btnPlaceOrder.setEnabled(false);
        btnPlaceOrder.setText("Placing order...");
        
        // Get form data
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String fullName = etFullName.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String city = etCity.getText().toString().trim();
        String postalCode = etPostalCode.getText().toString().trim();
        String paymentMethod = getSelectedPaymentMethod();
        
        // Create shipping address string
        String shippingAddress = address + ", " + city + ", " + postalCode;
        
        // Send email via API
        sendOrderEmailViaApi(email, fullName, phone, shippingAddress, paymentMethod);
    }

    private boolean validateInputs() {
        if (TextUtils.isEmpty(etEmail.getText())) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return false;
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(etEmail.getText()).matches()) {
            etEmail.setError("Please enter a valid email");
            etEmail.requestFocus();
            return false;
        }
        
        if (TextUtils.isEmpty(etPhone.getText())) {
            etPhone.setError("Phone number is required");
            etPhone.requestFocus();
            return false;
        }
        
        if (TextUtils.isEmpty(etFullName.getText())) {
            etFullName.setError("Full name is required");
            etFullName.requestFocus();
            return false;
        }
        
        if (TextUtils.isEmpty(etAddress.getText())) {
            etAddress.setError("Address is required");
            etAddress.requestFocus();
            return false;
        }
        
        if (TextUtils.isEmpty(etCity.getText())) {
            etCity.setError("City is required");
            etCity.requestFocus();
            return false;
        }
        
        if (TextUtils.isEmpty(etPostalCode.getText())) {
            etPostalCode.setError("Postal code is required");
            etPostalCode.requestFocus();
            return false;
        }
        
        return true;
    }

    private String getSelectedPaymentMethod() {
        int selectedId = rgPaymentMethod.getCheckedRadioButtonId();
        if (selectedId == R.id.rbCash) {
            return "Cash on Delivery";
        } else if (selectedId == R.id.rbCreditCard) {
            return "Credit/Debit Card";
        } else if (selectedId == R.id.rbBankTransfer) {
            return "Bank Transfer";
        }
        return "Cash on Delivery";
    }

    private void sendOrderEmailViaApi(String customerEmail, String customerName, 
                                      String phone, String shippingAddress, String paymentMethod) {
        // Convert cart items to OrderEmailRequest.OrderItem list
        List<OrderEmailRequest.OrderItem> orderItems = new ArrayList<>();
        for (CartItem item : cartItems) {
            OrderEmailRequest.OrderItem orderItem = new OrderEmailRequest.OrderItem(
                item.getProduct().getName(),
                item.getSize(),
                item.getQuantity(),
                item.getProduct().getPrice(),
                item.getSubtotal()
            );
            orderItems.add(orderItem);
        }
        
        // Create request object
        OrderEmailRequest request = new OrderEmailRequest(
            customerEmail,
            customerName,
            phone,
            shippingAddress,
            paymentMethod,
            orderItems,
            subtotal,
            SHIPPING_COST,
            total
        );
        
        // Call API
        OrderApi orderApi = RetrofitClient.getClient().create(OrderApi.class);
        Call<Void> call = orderApi.sendOrderEmail(request);
        
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                btnPlaceOrder.setEnabled(true);
                btnPlaceOrder.setText("Place Order");
                
                if (response.isSuccessful()) {
                    // Clear cart after placing order
                    CartManager.getInstance(CheckoutActivity.this).clearCart();
                    
                    // Show success message
                    Toast.makeText(CheckoutActivity.this, 
                        "Order placed successfully! Confirmation email sent.", 
                        Toast.LENGTH_LONG).show();
                    
                    // Navigate back to home
                    finish();
                } else {
                    Toast.makeText(CheckoutActivity.this, 
                        "Order placed but email failed to send. Code: " + response.code(), 
                        Toast.LENGTH_SHORT).show();
                    Log.e("CheckoutActivity", "Email API error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                btnPlaceOrder.setEnabled(true);
                btnPlaceOrder.setText("Place Order");
                
                Toast.makeText(CheckoutActivity.this, 
                    "Failed to send order email: " + t.getMessage(), 
                    Toast.LENGTH_SHORT).show();
                Log.e("CheckoutActivity", "Email API failure", t);
            }
        });
    }
}
