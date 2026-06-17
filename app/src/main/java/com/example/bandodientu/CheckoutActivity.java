package com.example.bandodientu;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandodientu.adapter.CartAdapter;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Notification;
import com.example.bandodientu.model.Order;
import com.example.bandodientu.model.OrderDetail;
import com.example.bandodientu.model.Product;
import com.example.bandodientu.util.PushNotifHelper;
import com.example.bandodientu.util.ToastUtil;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CheckoutActivity extends BaseActivity {

    private static final long SHIPPING_FEE = 20_000;

    private RecyclerView rvProducts;
    private TextView txtSubtotal, txtTotal, txtProductCount;
    private EditText edtBuyerName, edtBuyerPhone, edtAddress, edtNote;
    private Button btnOrderNow;
    private List<OrderDetail> list = new ArrayList<>();
    private Order currentOrder;
    private int directProductId = -1;
    private double currentCalculatedTotal = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        directProductId = getIntent().getIntExtra("direct_product_id", -1);

        initViews();
        loadData();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnOrderNow.setOnClickListener(v -> {
            if (validateForm()) {
                btnOrderNow.setEnabled(false);
                performOrder();
            } else {
                ToastUtil.showCustomToast(this, getString(R.string.input_required));
            }
        });
    }

    private void performOrder() {
        String receiverName = edtBuyerName.getText().toString().trim();
        String receiverPhone = edtBuyerPhone.getText().toString().trim();
        String receiverAddress = edtAddress.getText().toString().trim();
        String note = edtNote.getText().toString().trim();

        SharedPreferences pref = getSharedPreferences("USER_INFO", Context.MODE_PRIVATE);
        int userId = pref.getInt("user_id", -1);
        String createdAt = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

        new Thread(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(this);

                if (directProductId != -1) {
                    Product p = db.shopDao().getProductById(directProductId);
                    if (p != null) {
                        Order newOrder = new Order();
                        newOrder.user_id = userId;
                        newOrder.status = 1;
                        newOrder.total_amount = p.getPrice() + SHIPPING_FEE;
                        newOrder.receiver_name = receiverName;
                        newOrder.receiver_phone = receiverPhone;
                        newOrder.receiver_address = receiverAddress;
                        newOrder.note = note;
                        newOrder.created_at = createdAt;
                        db.shopDao().insertOrder(newOrder);

                        List<Order> userOrders = db.shopDao().getAllUserOrders(userId);
                        if (!userOrders.isEmpty()) {
                            Order latestOrder = userOrders.get(0);
                            OrderDetail detail = new OrderDetail();
                            detail.order_id = latestOrder.order_id;
                            detail.product_id = directProductId;
                            detail.quantity = 1;
                            detail.price = p.getPrice();
                            db.shopDao().insertOrderDetail(detail);

                            // Notification for direct buy
                            Notification notif = new Notification();
                            notif.user_id = userId;
                            notif.type = "ORDER_CONFIRMED";
                            notif.extra_data = String.valueOf(latestOrder.order_id);
                            notif.timestamp = createdAt;
                            notif.is_read = 0;
                            db.shopDao().insertNotification(notif);
                            final int confirmedOrderId = latestOrder.order_id;
                            runOnUiThread(() -> PushNotifHelper.showOrderConfirmed(this, confirmedOrderId));
                        }
                    }
                } else if (currentOrder != null && !list.isEmpty()) {
                    currentOrder.status = 1;
                    currentOrder.total_amount = currentCalculatedTotal;
                    currentOrder.receiver_name = receiverName;
                    currentOrder.receiver_phone = receiverPhone;
                    currentOrder.receiver_address = receiverAddress;
                    currentOrder.note = note;
                    currentOrder.created_at = createdAt;
                    db.shopDao().updateOrder(currentOrder);

                    // Notification for cart checkout
                    Notification notif = new Notification();
                    notif.user_id = userId;
                    notif.type = "ORDER_CONFIRMED";
                    notif.extra_data = String.valueOf(currentOrder.order_id);
                    notif.timestamp = createdAt;
                    notif.is_read = 0;
                    db.shopDao().insertNotification(notif);
                    final int cartOrderId = currentOrder.order_id;
                    runOnUiThread(() -> PushNotifHelper.showOrderConfirmed(this, cartOrderId));
                }

                runOnUiThread(() -> {
                    ToastUtil.showCustomToast(this, getString(R.string.order_success));
                    finish();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    btnOrderNow.setEnabled(true);
                    ToastUtil.showCustomToast(this, getString(R.string.order_failed));
                });
            }
        }).start();
    }

    private void initViews() {
        rvProducts = findViewById(R.id.rvCheckoutProducts);
        rvProducts.setHasFixedSize(false);
        rvProducts.setNestedScrollingEnabled(false);

        txtSubtotal = findViewById(R.id.txtSubtotal);
        txtTotal = findViewById(R.id.txtTotal);
        edtBuyerName = findViewById(R.id.edtBuyerName);
        edtBuyerPhone = findViewById(R.id.edtBuyerPhone);
        edtAddress = findViewById(R.id.edtAddress);
        edtNote = findViewById(R.id.edtNote);
        txtProductCount = findViewById(R.id.txtProductCount);
        btnOrderNow = findViewById(R.id.btnOrderNow);
        btnOrderNow.setBackgroundTintList(null);
        btnOrderNow.setBackgroundResource(R.drawable.bg_btn_order);
    }

    private void loadData() {
        SharedPreferences pref = getSharedPreferences("USER_INFO", Context.MODE_PRIVATE);
        int userId = pref.getInt("user_id", -1);
        String fullName = pref.getString("full_name", "");
        edtBuyerName.setText(fullName);

        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(this);

            if (directProductId != -1) {
                Product p = db.shopDao().getProductById(directProductId);
                if (p != null) {
                    List<OrderDetail> tempList = new ArrayList<>();
                    OrderDetail d = new OrderDetail();
                    d.product_id = p.getProduct_id();
                    d.quantity = 1;
                    d.price = p.getPrice();
                    tempList.add(d);

                    final double total = p.getPrice() + SHIPPING_FEE;
                    currentCalculatedTotal = total;
                    list = tempList;

                    runOnUiThread(() -> {
                        txtProductCount.setText(getString(R.string.order_count_format, 1));
                        txtSubtotal.setText(String.format("%,.0f₫", (double) p.getPrice()));
                        txtTotal.setText(String.format("%,.0f₫", total));
                        btnOrderNow.setText(getString(R.string.order_confirm_btn, String.format("%,.0f₫", total)));
                        CartAdapter adapter = new CartAdapter(list, true);
                        rvProducts.setLayoutManager(new LinearLayoutManager(this));
                        rvProducts.setAdapter(adapter);
                    });
                }
            } else if (userId != -1) {
                currentOrder = db.shopDao().getCurrentCart(userId);
                if (currentOrder != null) {
                    list = db.shopDao().getOrderDetails(currentOrder.order_id);

                    double itemsTotal = 0;
                    for (OrderDetail d : list) itemsTotal += d.price * d.quantity;
                    currentCalculatedTotal = itemsTotal + SHIPPING_FEE;

                    final double finalItemsTotal = itemsTotal;
                    final double finalTotal = currentCalculatedTotal;
                    final List<OrderDetail> finalList = list;

                    runOnUiThread(() -> {
                        txtProductCount.setText(getString(R.string.order_count_format, finalList.size()));
                        txtSubtotal.setText(String.format("%,.0f₫", finalItemsTotal));
                        txtTotal.setText(String.format("%,.0f₫", finalTotal));
                        btnOrderNow.setText(getString(R.string.order_confirm_btn, String.format("%,.0f₫", finalTotal)));
                        CartAdapter adapter = new CartAdapter(finalList, true);
                        rvProducts.setLayoutManager(new LinearLayoutManager(this));
                        rvProducts.setAdapter(adapter);
                    });
                }
            }
        }).start();
    }

    private boolean validateForm() {
        boolean isValid = true;
        edtBuyerName.setBackground(null);
        edtBuyerPhone.setBackground(null);
        edtAddress.setBackground(null);

        if (edtBuyerName.getText().toString().trim().isEmpty()) {
            edtBuyerName.setBackgroundResource(R.drawable.bg_edittext_error);
            isValid = false;
        }
        String phone = edtBuyerPhone.getText().toString().trim();
        if (!phone.matches("\\d{10}")) {
            edtBuyerPhone.setBackgroundResource(R.drawable.bg_edittext_error);
            isValid = false;
        }
        if (edtAddress.getText().toString().trim().isEmpty()) {
            edtAddress.setBackgroundResource(R.drawable.bg_edittext_error);
            isValid = false;
        }
        return isValid;
    }
}
