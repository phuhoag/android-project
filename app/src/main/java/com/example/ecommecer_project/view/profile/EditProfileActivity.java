package com.example.ecommecer_project.view.profile;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ecommecer_project.R;
import com.example.ecommecer_project.model.User;
import com.example.ecommecer_project.presenter.profile.EditProfilePresenter;
import com.example.ecommecer_project.presenter.profile.EditProfilePresenterImpl;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Edit Profile Activity - Edit user profile information
 */
public class EditProfileActivity extends AppCompatActivity implements EditProfileView {

    // Views
    private ImageView ivBack;
    private TextView tvSave;
    private ImageView ivAvatar;
    private MaterialCardView cvChangePhoto;
    private TextInputEditText etFullName;
    private TextInputEditText etEmail;
    private TextInputEditText etPhoneNumber;
    private TextInputEditText etCurrentPassword;
    private TextInputEditText etNewPassword;
    private TextInputEditText etConfirmNewPassword;
    private MaterialButton btnSaveChanges;

    // Presenter
    private EditProfilePresenter presenter;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        presenter = new EditProfilePresenterImpl(this);
        presenter.attachView(this);

        initViews();
        setupListeners();
        loadUserData();
    }

    private void initViews() {
        ivBack = findViewById(R.id.ivBack);
        tvSave = findViewById(R.id.tvSave);
        ivAvatar = findViewById(R.id.ivAvatar);
        cvChangePhoto = findViewById(R.id.cvChangePhoto);
        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        etCurrentPassword = findViewById(R.id.etCurrentPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmNewPassword = findViewById(R.id.etConfirmNewPassword);
        btnSaveChanges = findViewById(R.id.btnSaveChanges);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Saving changes...");
        progressDialog.setCancelable(false);
    }

    private void setupListeners() {
        ivBack.setOnClickListener(v -> onBackPressed());
        
        tvSave.setOnClickListener(v -> saveChanges());
        
        btnSaveChanges.setOnClickListener(v -> saveChanges());

        cvChangePhoto.setOnClickListener(v -> {
            // TODO: Implement photo picker
            Toast.makeText(this, "Change photo - Coming soon", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadUserData() {
        presenter.loadUserData();
    }

    private void saveChanges() {
        String name = etFullName.getText() != null ? etFullName.getText().toString() : "";
        String phoneNumber = etPhoneNumber.getText() != null ? etPhoneNumber.getText().toString() : "";
        String currentPassword = etCurrentPassword.getText() != null ? etCurrentPassword.getText().toString() : "";
        String newPassword = etNewPassword.getText() != null ? etNewPassword.getText().toString() : "";
        String confirmPassword = etConfirmNewPassword.getText() != null ? etConfirmNewPassword.getText().toString() : "";

        // Update profile first
        presenter.updateProfile(name, phoneNumber);

        // Change password if fields are filled
        if (!TextUtils.isEmpty(currentPassword) || !TextUtils.isEmpty(newPassword) || !TextUtils.isEmpty(confirmPassword)) {
            presenter.changePassword(currentPassword, newPassword, confirmPassword);
        }
    }

    @Override
    public void showUserData(User user) {
        if (user.getName() != null) {
            etFullName.setText(user.getName());
        }

        if (user.getEmail() != null) {
            etEmail.setText(user.getEmail());
        }

        if (user.getPhoneNumber() != null) {
            etPhoneNumber.setText(user.getPhoneNumber());
        }
    }

    @Override
    public void showUpdateSuccess() {
        Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void showPasswordChangeSuccess() {
        Toast.makeText(this, "Password changed successfully", Toast.LENGTH_SHORT).show();
        
        // Clear password fields
        etCurrentPassword.setText("");
        etNewPassword.setText("");
        etConfirmNewPassword.setText("");
    }

    @Override
    public void navigateBack() {
        finish();
    }

    @Override
    public void showFieldError(String field, String error) {
        switch (field) {
            case "name":
                etFullName.setError(error);
                etFullName.requestFocus();
                break;
            case "phone":
                etPhoneNumber.setError(error);
                etPhoneNumber.requestFocus();
                break;
            case "currentPassword":
                etCurrentPassword.setError(error);
                etCurrentPassword.requestFocus();
                break;
            case "newPassword":
                etNewPassword.setError(error);
                etNewPassword.requestFocus();
                break;
            case "confirmPassword":
                etConfirmNewPassword.setError(error);
                etConfirmNewPassword.requestFocus();
                break;
        }
    }

    @Override
    public void showLoading() {
        if (progressDialog != null && !progressDialog.isShowing()) {
            progressDialog.show();
        }
    }

    @Override
    public void hideLoading() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    @Override
    public void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    @Override
    public void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (presenter != null) {
            presenter.detachView();
        }
        if (progressDialog != null) {
            progressDialog.dismiss();
        }
    }
}
