package com.example.bandodientu;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandodientu.adapter.AdminOrderAdapter;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Order;

import java.util.List;

public class AdminActivity extends AppCompatActivity {

    private TextView txtRevenue, txtListHeader;
    private RecyclerView rvOrders;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        txtRevenue = findViewById(R.id.txtTotalRevenue);
        txtListHeader = findViewById(R.id.txtListHeader);
        rvOrders = findViewById(R.id.rvAdminOrders);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        
        findViewById(R.id.btnAdminOrders).setOnClickListener(v -> {
            txtListHeader.setText("Quản lý đơn hàng");
            loadOrders();
        });
        
        findViewById(R.id.btnAdminProducts).setOnClickListener(v -> 
            startActivity(new Intent(this, AdminProductsActivity.class)));

        findViewById(R.id.btnAdminUsers).setOnClickListener(v -> 
            startActivity(new Intent(this, AdminUsersActivity.class)));

        findViewById(R.id.btnAdminCategories).setOnClickListener(v -> 
            startActivity(new Intent(this, AdminCategoriesActivity.class)));

        loadData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            // Lấy doanh thu từ các đơn hàng đã giao (status = 3)
            List<Order> deliveredOrders = db.shopDao().getOrdersByStatusForAdmin(3);
            double total = 0;
            for (Order o : deliveredOrders) total += o.total_amount;
            
            final double finalTotal = total;
            runOnUiThread(() -> {
                txtRevenue.setText(String.format("%,.0f₫", finalTotal));
                loadOrders();
            });
        }).start();
    }

    private void loadOrders() {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            List<Order> activeOrders = db.shopDao().getAllPaidOrders();
            
            runOnUiThread(() -> {
                AdminOrderAdapter adapter = new AdminOrderAdapter(activeOrders, this::loadData);
                rvOrders.setLayoutManager(new LinearLayoutManager(this));
                rvOrders.setAdapter(adapter);
            });
        }).start();
    }
}
