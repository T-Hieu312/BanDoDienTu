package com.example.bandodientu;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandodientu.adapter.CartAdapter;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Order;
import com.example.bandodientu.model.OrderDetail;
import com.example.bandodientu.util.ToastUtil;

import java.util.List;

public class OrderDetailActivity extends BaseActivity {

    private static final long SHIPPING_FEE = 20_000;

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
        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            Order order = db.shopDao().getOrderById(orderId);

            if (order == null) {
                runOnUiThread(this::finish);
                return;
            }

            List<OrderDetail> details = db.shopDao().getOrderDetails(orderId);

            runOnUiThread(() -> {
                TextView txtId = findViewById(R.id.txtOrderId);
                TextView txtStatus = findViewById(R.id.txtOrderStatus);
                TextView txtTotal = findViewById(R.id.txtTotalAmount);
                TextView txtFinal = findViewById(R.id.txtFinalTotal);
                Button btnCancel = findViewById(R.id.btnCancelOrder);
                RecyclerView rv = findViewById(R.id.rvOrderProducts);

                txtId.setText(getString(R.string.order_id_prefix, orderId));

                String shippingInfo = getString(R.string.shipping_info_header) + "\n" +
                        getString(R.string.receiver_name, (order.receiver_name != null && !order.receiver_name.isEmpty()) ? order.receiver_name : "N/A") + "\n" +
                        getString(R.string.receiver_phone, (order.receiver_phone != null && !order.receiver_phone.isEmpty()) ? order.receiver_phone : "N/A") + "\n" +
                        getString(R.string.receiver_addr, (order.receiver_address != null && !order.receiver_address.isEmpty()) ? order.receiver_address : "N/A");

                TextView txtShipping = findViewById(R.id.txtShippingInfo);
                txtShipping.setText(shippingInfo);

                // Hiển thị ngày đặt
                TextView txtDate = findViewById(R.id.txtOrderDate);
                if (order.created_at != null && !order.created_at.isEmpty()) {
                    txtDate.setText(getString(R.string.order_date_prefix, order.created_at));
                } else {
                    txtDate.setVisibility(View.GONE);
                }

                // Hiển thị ghi chú nếu có
                if (order.note != null && !order.note.trim().isEmpty()) {
                    findViewById(R.id.dividerNote).setVisibility(View.VISIBLE);
                    LinearLayout layoutNote = findViewById(R.id.layoutNote);
                    layoutNote.setVisibility(View.VISIBLE);
                    ((TextView) layoutNote.findViewById(R.id.txtOrderNote)).setText(order.note);
                }

                String statusText = getString(R.string.status_name_pending);
                int statusColor = android.graphics.Color.parseColor("#FFA500");

                if (order.status == 1) {
                    btnCancel.setVisibility(View.VISIBLE);
                    btnCancel.setOnClickListener(v -> {
                        order.status = -1;
                        new Thread(() -> {
                            db.shopDao().updateOrder(order);
                            runOnUiThread(() -> {
                                ToastUtil.showCustomToast(this, getString(R.string.cancel_success));
                                loadOrderData(orderId);
                            });
                        }).start();
                    });
                } else {
                    btnCancel.setVisibility(View.GONE);
                }

                if (order.status == 2) {
                    statusText = getString(R.string.status_name_pickup);
                    statusColor = android.graphics.Color.parseColor("#4285F4");
                } else if (order.status == 3) {
                    statusText = getString(R.string.status_name_shipping);
                    statusColor = android.graphics.Color.parseColor("#0066FF");
                } else if (order.status == 4) {
                    statusText = getString(R.string.status_name_delivered);
                    statusColor = android.graphics.Color.parseColor("#009933");
                } else if (order.status == -1) {
                    statusText = getString(R.string.status_name_canceled);
                    statusColor = android.graphics.Color.parseColor("#FF0000");
                }

                txtStatus.setText(getString(R.string.order_status_prefix, statusText));
                txtStatus.setTextColor(statusColor);

                double itemsTotal = order.total_amount - SHIPPING_FEE;
                if (itemsTotal < 0) itemsTotal = 0;

                txtTotal.setText(String.format("%,.0f₫", itemsTotal));
                txtFinal.setText(String.format("%,.0f₫", order.total_amount));

                rv.setLayoutManager(new LinearLayoutManager(this));
                rv.setAdapter(new CartAdapter(details, true));
            });
        }).start();
    }
}
