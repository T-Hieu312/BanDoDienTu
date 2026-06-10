package com.example.bandodientu;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.bandodientu.util.ToastUtil;

public class WalletActivity extends AppCompatActivity {

    private TextView txtBalance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wallet);

        txtBalance = findViewById(R.id.txtBalance);
        
        SharedPreferences pref = getSharedPreferences("USER_INFO", MODE_PRIVATE);
        // Mock wallet balance: 5.000.000đ
        long balance = pref.getLong("wallet_balance", 5000000);
        txtBalance.setText(String.format("%,d₫", balance));

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        
        findViewById(R.id.btnTopUp).setOnClickListener(v -> 
            ToastUtil.showCustomToast(this, "Chức năng nạp tiền đang bảo trì"));
            
        findViewById(R.id.btnHistory).setOnClickListener(v -> 
            ToastUtil.showCustomToast(this, "Chưa có lịch sử giao dịch"));
    }
}
