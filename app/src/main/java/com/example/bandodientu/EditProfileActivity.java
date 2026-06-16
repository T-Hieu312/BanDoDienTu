package com.example.bandodientu;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.User;
import com.example.bandodientu.util.ToastUtil;

public class EditProfileActivity extends AppCompatActivity {

    private EditText edtFullName, edtPhone, edtAddress;
    private Button btnUpdate;
    private int userId;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        SharedPreferences pref = getSharedPreferences("USER_INFO", MODE_PRIVATE);
        userId = pref.getInt("user_id", -1);

        if (userId == -1) {
            finish();
            return;
        }

        edtFullName = findViewById(R.id.edtFullName);
        edtPhone = findViewById(R.id.edtPhone);
        edtAddress = findViewById(R.id.edtAddress);
        btnUpdate = findViewById(R.id.btnUpdateProfile);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        loadUserData();

        btnUpdate.setOnClickListener(v -> updateProfile());
    }

    private void loadUserData() {
        new Thread(() -> {
            currentUser = AppDatabase.getInstance(this).shopDao().getUserById(userId);
            if (currentUser != null) {
                runOnUiThread(() -> {
                    edtFullName.setText(currentUser.full_name);
                    edtPhone.setText(currentUser.phone);
                    edtAddress.setText(currentUser.address);
                });
            }
        }).start();
    }

    private void updateProfile() {
        String fullName = edtFullName.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();
        String address = edtAddress.getText().toString().trim();

        if (fullName.isEmpty()) {
            ToastUtil.showCustomToast(this, "Họ tên không được để trống");
            return;
        }

        new Thread(() -> {
            currentUser.full_name = fullName;
            currentUser.phone = phone;
            currentUser.address = address;

            AppDatabase.getInstance(this).shopDao().updateUser(currentUser);

            // Update SharedPreferences
            SharedPreferences pref = getSharedPreferences("USER_INFO", MODE_PRIVATE);
            SharedPreferences.Editor editor = pref.edit();
            editor.putString("full_name", fullName);
            editor.apply();

            runOnUiThread(() -> {
                ToastUtil.showCustomToast(this, "Cập nhật thông tin thành công!");
                finish();
            });
        }).start();
    }
}
