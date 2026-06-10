package com.example.bandodientu;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandodientu.adapter.AdminOrderAdapter;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Order;
import com.example.bandodientu.util.ToastUtil;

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
            ToastUtil.showCustomToast(this, "Chức năng Quản lý sản phẩm đang phát triển"));

        loadData();
    }

    private void loadData() {
        AppDatabase db = AppDatabase.getInstance(this);
        
        // Revenue logic: Only delivered orders (status 3)
        List<Order> deliveredOrders = db.shopDao().getOrdersByStatusForAdmin(3);
        double total = 0;
        for (Order o : deliveredOrders) total += o.total_amount;
        txtRevenue.setText(String.format("%,.0f₫", total));

        loadOrders();
    }

    private void loadOrders() {
        AppDatabase db = AppDatabase.getInstance(this);
        // Show all active orders for management
        List<Order> activeOrders = db.shopDao().getAllPaidOrders();
        AdminOrderAdapter adapter = new AdminOrderAdapter(activeOrders, this::loadData);
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        rvOrders.setAdapter(adapter);
    }
}
