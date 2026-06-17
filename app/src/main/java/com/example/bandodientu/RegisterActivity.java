package com.example.bandodientu;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.User;
import com.example.bandodientu.util.ToastUtil;

public class RegisterActivity extends BaseActivity {

    private EditText edtFullName, edtEmail, edtPassword, edtConfirmPassword, edtPhone, edtAddress;
    private Button btnRegister;
    private TextView txtLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        edtFullName = findViewById(R.id.edtFullName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPhone = findViewById(R.id.edtPhone);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        edtAddress = findViewById(R.id.edtAddress);
        btnRegister = findViewById(R.id.btnRegister);
        txtLogin = findViewById(R.id.txtLogin);

        btnRegister.setOnClickListener(v -> {
            String fullName = edtFullName.getText().toString().trim();
            String email = edtEmail.getText().toString().trim();
            String phone = edtPhone.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();
            String confirmPassword = edtConfirmPassword.getText().toString().trim();
            String address = edtAddress.getText().toString().trim();

            if (fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
                ToastUtil.showCustomToast(this, "Vui lòng nhập các trường bắt buộc");
                return;
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                ToastUtil.showCustomToast(this, "Email không đúng định dạng");
                return;
            }

            if (password.length() < 6) {
                ToastUtil.showCustomToast(this, "Mật khẩu phải có ít nhất 6 ký tự");
                return;
            }

            if (!password.equals(confirmPassword)) {
                ToastUtil.showCustomToast(this, "Mật khẩu xác nhận không khớp");
                return;
            }

            new Thread(() -> {
                User existing = AppDatabase.getInstance(RegisterActivity.this).shopDao().getUserByEmail(email);
                if (existing != null) {
                    runOnUiThread(() -> ToastUtil.showCustomToast(RegisterActivity.this, "Email này đã được đăng ký"));
                    return;
                }

                User user = new User();
                user.full_name = fullName;
                user.email = email;
                user.password = password;
                user.phone = phone;
                user.address = address;
                user.role = 0;

                AppDatabase.getInstance(RegisterActivity.this).shopDao().insertUser(user);
                runOnUiThread(() -> {
                    ToastUtil.showCustomToast(RegisterActivity.this, "Đăng ký thành công");
                    finish();
                });
            }).start();
        });

        txtLogin.setOnClickListener(v -> finish());
    }
}
