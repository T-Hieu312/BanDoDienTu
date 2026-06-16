package com.example.bandodientu;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.User;
import com.example.bandodientu.util.ToastUtil;

public class ChangePasswordActivity extends AppCompatActivity {

    private EditText edtOldPassword, edtNewPassword, edtConfirmNewPassword;
    private Button btnChangePass;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        SharedPreferences pref = getSharedPreferences("USER_INFO", MODE_PRIVATE);
        userId = pref.getInt("user_id", -1);

        if (userId == -1) {
            finish();
            return;
        }

        edtOldPassword = findViewById(R.id.edtOldPassword);
        edtNewPassword = findViewById(R.id.edtNewPassword);
        edtConfirmNewPassword = findViewById(R.id.edtConfirmNewPassword);
        btnChangePass = findViewById(R.id.btnChangePass);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        btnChangePass.setOnClickListener(v -> {
            String oldPass = edtOldPassword.getText().toString().trim();
            String newPass = edtNewPassword.getText().toString().trim();
            String confirmPass = edtConfirmNewPassword.getText().toString().trim();

            if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                ToastUtil.showCustomToast(this, "Vui lòng nhập đầy đủ thông tin");
                return;
            }

            if (!newPass.equals(confirmPass)) {
                ToastUtil.showCustomToast(this, "Mật khẩu mới không khớp");
                return;
            }

            if (newPass.length() < 6) {
                ToastUtil.showCustomToast(this, "Mật khẩu mới phải từ 6 ký tự");
                return;
            }

            new Thread(() -> {
                AppDatabase db = AppDatabase.getInstance(this);
                User user = db.shopDao().getUserById(userId);

                if (user != null) {
                    if (user.password.equals(oldPass)) {
                        user.password = newPass;
                        db.shopDao().updateUser(user);
                        runOnUiThread(() -> {
                            ToastUtil.showCustomToast(this, "Đổi mật khẩu thành công!");
                            finish();
                        });
                    } else {
                        runOnUiThread(() -> ToastUtil.showCustomToast(this, "Mật khẩu cũ không chính xác"));
                    }
                }
            }).start();
        });
    }
}
