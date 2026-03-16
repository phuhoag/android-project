package com.example.ecommecer_project.view.profile;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ecommecer_project.R;
import com.example.ecommecer_project.base.BaseActivity;
import com.example.ecommecer_project.model.User;
import com.example.ecommecer_project.presenter.profile.ProfilePresenter;
import com.example.ecommecer_project.presenter.profile.ProfilePresenterImpl;
import com.example.ecommecer_project.view.collections.CollectionsActivity;
import com.example.ecommecer_project.view.favorites.FavoritesActivity;
import com.example.ecommecer_project.view.home.HomeActivity;
import com.example.ecommecer_project.view.login.LoginActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Profile Activity - User profile and settings
 */
public class ProfileActivity extends AppCompatActivity implements ProfileView {

    // Views
    private ImageView ivBack;
    private ImageView ivAvatar;
    private MaterialCardView cvEditAvatar;
    private TextView tvUserName;
    private TextView tvUserEmail;
    private TextView tvMemberSince;
    private TextView tvOrdersCount;
    private TextView tvFavoritesCount;
    private TextView tvAddressesCount;

    // Menu items
    private LinearLayout llOrders;
    private LinearLayout llFavorites;
    private LinearLayout llAddresses;
    private LinearLayout llMyOrders;
    private LinearLayout llMyAddresses;
    private LinearLayout llPaymentMethods;
    private LinearLayout llNotifications;
    private LinearLayout llLanguage;
    private LinearLayout llHelpSupport;
    private LinearLayout llAbout;
    private LinearLayout llTermsConditions;
    private LinearLayout llPrivacyPolicy;
    private MaterialButton btnLogout;
    private BottomNavigationView bottomNavigation;

    // Presenter
    private ProfilePresenter presenter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        presenter = new ProfilePresenterImpl(this);
        presenter.attachView(this);

        initViews();
        setupListeners();
        setupBottomNavigation();
        loadProfileData();
    }

    private void initViews() {
        ivBack = findViewById(R.id.ivBack);
        ivAvatar = findViewById(R.id.ivAvatar);
        cvEditAvatar = findViewById(R.id.cvEditAvatar);
        tvUserName = findViewById(R.id.tvUserName);
        tvUserEmail = findViewById(R.id.tvUserEmail);
        tvMemberSince = findViewById(R.id.tvMemberSince);
        tvOrdersCount = findViewById(R.id.tvOrdersCount);
        tvFavoritesCount = findViewById(R.id.tvFavoritesCount);
        tvAddressesCount = findViewById(R.id.tvAddressesCount);

        llOrders = findViewById(R.id.llOrders);
        llFavorites = findViewById(R.id.llFavorites);
        llAddresses = findViewById(R.id.llAddresses);
        llMyOrders = findViewById(R.id.llMyOrders);
        llMyAddresses = findViewById(R.id.llMyAddresses);
        llPaymentMethods = findViewById(R.id.llPaymentMethods);
        llNotifications = findViewById(R.id.llNotifications);
        llLanguage = findViewById(R.id.llLanguage);
        llHelpSupport = findViewById(R.id.llHelpSupport);
        llAbout = findViewById(R.id.llAbout);
        llTermsConditions = findViewById(R.id.llTermsConditions);
        llPrivacyPolicy = findViewById(R.id.llPrivacyPolicy);
        btnLogout = findViewById(R.id.btnLogout);
        bottomNavigation = findViewById(R.id.bottomNavigation);
    }

    private void setupListeners() {
        ivBack.setOnClickListener(v -> onBackPressed());

        cvEditAvatar.setOnClickListener(v -> {
            // Navigate to edit profile
            Intent intent = new Intent(this, EditProfileActivity.class);
            startActivity(intent);
        });

        llOrders.setOnClickListener(v -> navigateToOrders());
        llFavorites.setOnClickListener(v -> navigateToFavorites());
        llAddresses.setOnClickListener(v -> navigateToAddresses());
        llMyOrders.setOnClickListener(v -> navigateToOrders());
        llMyAddresses.setOnClickListener(v -> navigateToAddresses());

        llPaymentMethods.setOnClickListener(v -> {
            Toast.makeText(this, "Payment methods - Coming soon", Toast.LENGTH_SHORT).show();
        });

        llNotifications.setOnClickListener(v -> {
            Toast.makeText(this, "Notifications settings - Coming soon", Toast.LENGTH_SHORT).show();
        });

        llLanguage.setOnClickListener(v -> {
            Toast.makeText(this, "Language settings - Coming soon", Toast.LENGTH_SHORT).show();
        });

        llHelpSupport.setOnClickListener(v -> {
            Toast.makeText(this, "Help & Support - Coming soon", Toast.LENGTH_SHORT).show();
        });

        llAbout.setOnClickListener(v -> {
            showAboutDialog();
        });

        llTermsConditions.setOnClickListener(v -> {
            Toast.makeText(this, "Terms & Conditions - Coming soon", Toast.LENGTH_SHORT).show();
        });

        llPrivacyPolicy.setOnClickListener(v -> {
            Toast.makeText(this, "Privacy Policy - Coming soon", Toast.LENGTH_SHORT).show();
        });

        btnLogout.setOnClickListener(v -> presenter.logout());
    }

    private void setupBottomNavigation() {
        bottomNavigation.setSelectedItemId(R.id.nav_profile);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                navigateToHome();
                return true;
            } else if (itemId == R.id.nav_collection) {
                navigateToCollections();
                return true;
            } else if (itemId == R.id.nav_favorites) {
                navigateToFavorites();
                return true;
            } else if (itemId == R.id.nav_profile) {
                // Already on profile
                return true;
            }
            return false;
        });
    }

    private void loadProfileData() {
        presenter.loadUserProfile();
        presenter.loadUserStats();
    }

    @Override
    public void showUserProfile(User user) {
        if (user.getName() != null && !user.getName().isEmpty()) {
            tvUserName.setText(user.getName());
        } else {
            tvUserName.setText(user.getEmail());
        }

        tvUserEmail.setText(user.getEmail());

        // Show current year as member since (can be enhanced to use actual registration date)
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        tvMemberSince.setText(getString(R.string.member_since, String.valueOf(currentYear)));
    }

    @Override
    public void showUserStats(int ordersCount, int favoritesCount, int addressesCount) {
        tvOrdersCount.setText(String.valueOf(ordersCount));
        tvFavoritesCount.setText(String.valueOf(favoritesCount));
        tvAddressesCount.setText(String.valueOf(addressesCount));
    }

    @Override
    public void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.logout)
                .setMessage(R.string.logout_message)
                .setPositiveButton(R.string.confirm, (dialog, which) -> {
                    ((ProfilePresenterImpl) presenter).performLogout();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    public void showLoading() {
        // Can add progress bar if needed
    }

    @Override
    public void hideLoading() {
        // Can hide progress bar if needed
    }

    @Override
    public void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    // Navigation methods
    private void navigateToHome() {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }

    private void navigateToCollections() {
        Intent intent = new Intent(this, CollectionsActivity.class);
        startActivity(intent);
        finish();
    }

    private void navigateToFavorites() {
        Intent intent = new Intent(this, FavoritesActivity.class);
        startActivity(intent);
        finish();
    }

    private void navigateToOrders() {
        Toast.makeText(this, "Orders page - Coming soon", Toast.LENGTH_SHORT).show();
    }

    private void navigateToAddresses() {
        Toast.makeText(this, "Addresses page - Coming soon", Toast.LENGTH_SHORT).show();
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.about)
                .setMessage("LUXE Fashion\nVersion 1.0\n\nSustainable luxury fashion for the modern conscious consumer.")
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (presenter != null) {
            presenter.detachView();
        }
    }

    @Override
    public void onBackPressed() {
        navigateToHome();
    }
}
