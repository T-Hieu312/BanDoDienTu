package com.example.bandodientu;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandodientu.adapter.AdminOrderAdapter;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Order;

import java.util.List;

public class AdminActivity extends BaseActivity {

    private RecyclerView rvOrders;
    private TextView txtOrderCount, txtEmpty;
    private Button btnAll, btnPending, btnShipping, btnDelivered, btnCanceled;
    private int currentFilter = -99; // -99 = all

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        rvOrders = findViewById(R.id.rvAdminOrders);
        txtOrderCount = findViewById(R.id.txtOrderCount);
        txtEmpty = findViewById(R.id.txtAdminEmpty);
        btnAll = findViewById(R.id.btnFilterAll);
        btnPending = findViewById(R.id.btnFilterPending);
        btnShipping = findViewById(R.id.btnFilterShipping);
        btnDelivered = findViewById(R.id.btnFilterDelivered);
        btnCanceled = findViewById(R.id.btnFilterCanceled);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        btnAll.setOnClickListener(v -> setFilter(-99));
        btnPending.setOnClickListener(v -> setFilter(1));
        btnShipping.setOnClickListener(v -> setFilter(3));
        btnDelivered.setOnClickListener(v -> setFilter(4));
        btnCanceled.setOnClickListener(v -> setFilter(-1));

        setFilter(-99);
    }

    private void setFilter(int status) {
        currentFilter = status;
        updateFilterButtons(status);
        loadOrders(status);
    }

    private void updateFilterButtons(int active) {
        int activeColor = ContextCompat.getColor(this, android.R.color.holo_blue_dark);
        int inactiveColor = ContextCompat.getColor(this, android.R.color.darker_gray);

        Button[] buttons = {btnAll, btnPending, btnShipping, btnDelivered, btnCanceled};
        int[] statuses = {-99, 1, 3, 4, -1};

        for (int i = 0; i < buttons.length; i++) {
            if (statuses[i] == active) {
                buttons[i].setBackgroundTintList(android.content.res.ColorStateList.valueOf(activeColor));
            } else {
                buttons[i].setBackgroundTintList(android.content.res.ColorStateList.valueOf(inactiveColor));
            }
        }
    }

    private void loadOrders(int status) {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            List<Order> orders;
            if (status == -99) {
                orders = db.shopDao().getAllPaidOrders();
            } else {
                orders = db.shopDao().getAdminOrdersByStatus(status);
            }

            AdminOrderAdapter adapter = new AdminOrderAdapter(orders, () -> loadOrders(currentFilter));
            final int count = orders.size();
            runOnUiThread(() -> {
                txtOrderCount.setText(getString(R.string.admin_orders_label, count));
                if (orders.isEmpty()) {
                    txtEmpty.setVisibility(View.VISIBLE);
                    rvOrders.setVisibility(View.GONE);
                } else {
                    txtEmpty.setVisibility(View.GONE);
                    rvOrders.setVisibility(View.VISIBLE);
                    rvOrders.setLayoutManager(new LinearLayoutManager(this));
                    rvOrders.setAdapter(adapter);
                }
            });
        }).start();
    }
}
