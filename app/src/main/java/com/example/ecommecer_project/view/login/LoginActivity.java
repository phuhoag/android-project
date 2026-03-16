package com.example.ecommecer_project.view.login;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.TextView;

import com.example.ecommecer_project.R;
import com.example.ecommecer_project.base.BaseActivity;
import com.example.ecommecer_project.data.repository.UserRepositoryImpl;
import com.example.ecommecer_project.model.User;
import com.example.ecommecer_project.presenter.login.LoginPresenter;
import com.example.ecommecer_project.presenter.login.LoginPresenterImpl;
import com.example.ecommecer_project.util.Constants;
import com.example.ecommecer_project.util.DebugHelper;
import com.example.ecommecer_project.util.ValidationUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Login Activity with real-time validation
 */
public class LoginActivity extends BaseActivity<LoginPresenter> implements LoginView {
    
    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private TextView tvRegister, tvForgotPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        
        initViews();
        setupListeners();
        setupRealTimeValidation();
    }

    @Override
    protected LoginPresenter createPresenter() {
        return new LoginPresenterImpl(UserRepositoryImpl.getInstance(this));
    }

    private void initViews() {
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
    }

    private void setupListeners() {
        btnLogin.setOnClickListener(v -> {
            // Check network connection first
            if (!com.example.ecommecer_project.util.NetworkUtils.isNetworkAvailable(this)) {
                showError("No internet connection. Please check your network.");
                return;
            }
            
            String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
            
            // Clear previous errors
            tilEmail.setError(null);
            tilPassword.setError(null);
            
            presenter.login(email, password);
        });

        tvRegister.setOnClickListener(v -> presenter.onRegisterClicked());

        tvForgotPassword.setOnClickListener(v -> {
            // Show connection test dialog
            com.example.ecommecer_project.util.ConnectionTestHelper.showConnectionTestDialog(this);
        });
    }
    
    /**
     * Setup real-time validation for input fields
     */
    private void setupRealTimeValidation() {
        // Email validation
        etEmail.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Clear error when user starts typing
                if (tilEmail.getError() != null) {
                    tilEmail.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Validate after user stops typing
                String email = s.toString().trim();
                if (!email.isEmpty()) {
                    String error = ValidationUtils.getEmailError(email);
                    if (error != null) {
                        tilEmail.setError(error);
                    }
                }
            }
        });
        
        // Password validation
        etPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Clear error when user starts typing
                if (tilPassword.getError() != null) {
                    tilPassword.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Validate after user stops typing
                String password = s.toString();
                if (!password.isEmpty()) {
                    String error = ValidationUtils.getPasswordError(password);
                    if (error != null) {
                        tilPassword.setError(error);
                    }
                }
            }
        });
    }

    @Override
    public void onLoginSuccess(User user) {
        showMessage("Welcome back, " + user.getName() + "!");
    }

    @Override
    public void showEmailError(String error) {
        tilEmail.setError(error);
        etEmail.requestFocus();
    }

    @Override
    public void showPasswordError(String error) {
        tilPassword.setError(error);
        etPassword.requestFocus();
    }

    @Override
    public void navigateToRegister() {
        Intent intent = new Intent(this, com.example.ecommecer_project.view.register.RegisterActivity.class);
        startActivity(intent);
    }

    @Override
    public void navigateToHome() {
        // Navigate to HomeActivity (LUXE UI)
        Intent intent = new Intent(this, com.example.ecommecer_project.view.home.HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
