package com.example.bandodientu;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.User;
import com.example.bandodientu.util.ToastUtil;

public class RegisterActivity extends AppCompatActivity {

    private EditText edtFullName, edtEmail, edtPassword, edtConfirmPassword, edtPhone, edtAddress;
    private Button btnRegister;
    private TextView txtLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        edtFullName = findViewById(R.id.edtFullName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        edtPhone = findViewById(R.id.edtPhone);
        edtAddress = findViewById(R.id.edtAddress);
        btnRegister = findViewById(R.id.btnRegister);
        txtLogin = findViewById(R.id.txtLogin);

        btnRegister.setOnClickListener(v -> {
            String fullName = edtFullName.getText().toString().trim();
            String email = edtEmail.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();
            String confirmPassword = edtConfirmPassword.getText().toString().trim();
            String phone = edtPhone.getText().toString().trim();
            String address = edtAddress.getText().toString().trim();

            if (fullName.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                ToastUtil.showCustomToast(this, "Vui lòng nhập đầy đủ thông tin");
                return;
            }

            if (!password.equals(confirmPassword)) {
                ToastUtil.showCustomToast(this, "Mật khẩu xác nhận không khớp");
                return;
            }

            if (password.length() < 6) {
                ToastUtil.showCustomToast(this, "Mật khẩu phải có ít nhất 6 ký tự");
                return;
            }

            User user = new User();
            user.full_name = fullName;
            user.email = email;
            user.password = password;
            user.phone = phone;
            user.address = address;
            user.role = 0; // Customer by default

            try {
                AppDatabase.getInstance(this).shopDao().insertUser(user);
                ToastUtil.showCustomToast(this, "Đăng ký thành công!");
                finish();
            } catch (Exception e) {
                ToastUtil.showCustomToast(this, "Lỗi: Email có thể đã tồn tại");
            }
        });

        txtLogin.setOnClickListener(v -> finish());
    }
}
