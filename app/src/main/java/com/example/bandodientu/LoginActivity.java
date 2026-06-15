package com.example.bandodientu;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.User;
import com.example.bandodientu.util.ToastUtil;

public class LoginActivity extends AppCompatActivity {

    private EditText edtEmail, edtPassword;
    private Button btnLogin;
    private TextView txtRegister, txtSkip;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        txtRegister = findViewById(R.id.txtRegister);
        txtSkip = findViewById(R.id.txtSkip);

        btnLogin.setOnClickListener(v -> {
            String email = edtEmail.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                ToastUtil.showCustomToast(this, "Vui lòng nhập đầy đủ thông tin");
                return;
            }

            User user = AppDatabase.getInstance(this).shopDao().login(email, password);
            if (user != null) {
                // Lưu session
                SharedPreferences pref = getSharedPreferences("USER_INFO", MODE_PRIVATE);
                SharedPreferences.Editor editor = pref.edit();
                editor.putInt("user_id", user.user_id);
                editor.putString("full_name", user.full_name);
                editor.putString("email", user.email);
                editor.putInt("role", user.role); 
                editor.apply();

                ToastUtil.showCustomToast(this, "Đăng nhập thành công");
                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                finish();
            } else {
                ToastUtil.showCustomToast(this, "Sai email hoặc mật khẩu");
            }
        });

        txtRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });

        txtSkip.setOnClickListener(v -> {
            // Chuyển thẳng vào MainActivity với tư cách khách (không lưu session)
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
        });
    }
}
