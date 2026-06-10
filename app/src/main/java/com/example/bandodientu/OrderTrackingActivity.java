package com.example.bandodientu;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandodientu.adapter.OrderAdapter;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Order;

import java.util.List;

public class OrderTrackingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_tracking);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        RecyclerView rvOrders = findViewById(R.id.rvOrders);
        TextView txtNoOrder = findViewById(R.id.txtNoOrder);

        SharedPreferences pref = getSharedPreferences("USER_INFO", MODE_PRIVATE);
        int userId = pref.getInt("user_id", -1);
        int statusFilter = getIntent().getIntExtra("status_filter", -1);

        if (userId != -1) {
            List<Order> orders;
            if (statusFilter != -1) {
                orders = AppDatabase.getInstance(this).shopDao().getUserOrdersByStatus(userId, statusFilter);
            } else {
                orders = AppDatabase.getInstance(this).shopDao().getAllUserOrders(userId);
            }
            
            if (orders == null || orders.isEmpty()) {
                rvOrders.setVisibility(View.GONE);
                txtNoOrder.setVisibility(View.VISIBLE);
            } else {
                rvOrders.setVisibility(View.VISIBLE);
                txtNoOrder.setVisibility(View.GONE);
                rvOrders.setLayoutManager(new LinearLayoutManager(this));
                rvOrders.setAdapter(new OrderAdapter(orders));
            }
        }
    }
}
