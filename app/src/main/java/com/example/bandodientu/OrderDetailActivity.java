package com.example.bandodientu;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandodientu.adapter.CartAdapter;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Order;
import com.example.bandodientu.model.OrderDetail;

import java.util.List;

import android.view.View;
import android.widget.Button;
import com.example.bandodientu.util.ToastUtil;

public class OrderDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        int orderId = getIntent().getIntExtra("order_id", -1);
        if (orderId == -1) {
            finish();
            return;
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        loadOrderData(orderId);
    }

    private void loadOrderData(int orderId) {
        AppDatabase db = AppDatabase.getInstance(this);
        Order order = db.shopDao().getOrderById(orderId);
        
        if (order == null) {
            finish();
            return;
        }

        List<OrderDetail> details = db.shopDao().getOrderDetails(orderId);
        
        TextView txtId = findViewById(R.id.txtOrderId);
        TextView txtStatus = findViewById(R.id.txtOrderStatus);
        TextView txtTotal = findViewById(R.id.txtTotalAmount);
        TextView txtFinal = findViewById(R.id.txtFinalTotal);
        Button btnCancel = findViewById(R.id.btnCancelOrder);
        RecyclerView rv = findViewById(R.id.rvOrderProducts);

        txtId.setText("Mã đơn hàng: #" + orderId);
        
        // Show shipping details correctly
        String name = (order.receiver_name != null && !order.receiver_name.isEmpty()) ? order.receiver_name : "N/A";
        String phone = (order.receiver_phone != null && !order.receiver_phone.isEmpty()) ? order.receiver_phone : "N/A";
        String addr = (order.receiver_address != null && !order.receiver_address.isEmpty()) ? order.receiver_address : "N/A";

        String shippingInfo = "Thông tin giao hàng:\n" +
                "• Người nhận: " + name + "\n" +
                "• SĐT: " + phone + "\n" +
                "• Địa chỉ: " + addr;
        
        TextView txtShipping = findViewById(R.id.txtShippingInfo);
        txtShipping.setText(shippingInfo);

        String statusText = "Chờ xác nhận";
        int statusColor = android.graphics.Color.parseColor("#FFA500");
        
        // Show Cancel button ONLY if status is 1 (Pending)
        if (order.status == 1) {
            btnCancel.setVisibility(View.VISIBLE);
            btnCancel.setOnClickListener(v -> {
                order.status = -1; // Canceled
                db.shopDao().updateOrder(order);
                ToastUtil.showCustomToast(this, "Đã hủy đơn hàng thành công");
                loadOrderData(orderId); // Refresh
            });
        } else {
            btnCancel.setVisibility(View.GONE);
        }

        if (order.status == 2) {
            statusText = "Đang giao";
            statusColor = android.graphics.Color.parseColor("#0066FF");
        } else if (order.status == 3) {
            statusText = "Đã giao";
            statusColor = android.graphics.Color.parseColor("#009933");
        } else if (order.status == -1) {
            statusText = "Đã hủy";
            statusColor = android.graphics.Color.parseColor("#999999");
        }
        
        txtStatus.setText("Trạng thái: " + statusText);
        txtStatus.setTextColor(statusColor);

        // Standard shipping fee 20,000
        double itemsTotal = order.total_amount - 20000;
        if (itemsTotal < 0) itemsTotal = 0; // Fallback for direct buy logic if needed

        txtTotal.setText(String.format("%,.0f₫", itemsTotal));
        txtFinal.setText(String.format("%,.0f₫", order.total_amount));
        
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(new CartAdapter(details, true)); // Fixed to use read-only mode
    }
}
