package com.example.bandodientu;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandodientu.adapter.CartAdapter;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Order;
import com.example.bandodientu.model.OrderDetail;
import com.example.bandodientu.model.Product;
import com.example.bandodientu.util.ToastUtil;

import java.util.ArrayList;
import java.util.List;

public class CheckoutActivity extends AppCompatActivity {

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
                performOrder();
            } else {
                ToastUtil.showCustomToast(this, "Vui lòng nhập đầy đủ thông tin");
            }
        });
    }

    private void performOrder() {
        AppDatabase db = AppDatabase.getInstance(this);
        SharedPreferences pref = getSharedPreferences("USER_INFO", Context.MODE_PRIVATE);
        int userId = pref.getInt("user_id", -1);

        if (directProductId != -1) {
            Product p = db.shopDao().getProductById(directProductId);
            if (p != null) {
                Order newOrder = new Order();
                newOrder.user_id = userId;
                newOrder.status = 1; // Pending
                newOrder.total_amount = p.getPrice() + 20000;
                newOrder.receiver_name = edtBuyerName.getText().toString().trim();
                newOrder.receiver_phone = edtBuyerPhone.getText().toString().trim();
                newOrder.receiver_address = edtAddress.getText().toString().trim();
                newOrder.note = edtNote.getText().toString().trim();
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
                }
            }
        } else if (currentOrder != null && !list.isEmpty()) {
            currentOrder.status = 1; // Pending
            currentOrder.total_amount = currentCalculatedTotal;
            currentOrder.receiver_name = edtBuyerName.getText().toString().trim();
            currentOrder.receiver_phone = edtBuyerPhone.getText().toString().trim();
            currentOrder.receiver_address = edtAddress.getText().toString().trim();
            currentOrder.note = edtNote.getText().toString().trim();
            db.shopDao().updateOrder(currentOrder);
        }

        ToastUtil.showCustomToast(this, "Đặt hàng thành công!");
        finish();
    }

    private void initViews() {
        rvProducts = findViewById(R.id.rvCheckoutProducts);
        txtSubtotal = findViewById(R.id.txtSubtotal);
        txtTotal = findViewById(R.id.txtTotal);
        edtBuyerName = findViewById(R.id.edtBuyerName);
        edtBuyerPhone = findViewById(R.id.edtBuyerPhone);
        edtAddress = findViewById(R.id.edtAddress);
        edtNote = findViewById(R.id.edtNote);
        txtProductCount = findViewById(R.id.txtProductCount);
        btnOrderNow = findViewById(R.id.btnOrderNow);
    }

    private void loadData() {
        SharedPreferences pref = getSharedPreferences("USER_INFO", Context.MODE_PRIVATE);
        int userId = pref.getInt("user_id", -1);
        String fullName = pref.getString("full_name", "");
        
        edtBuyerName.setText(fullName);
        AppDatabase db = AppDatabase.getInstance(this);

        if (directProductId != -1) {
            Product p = db.shopDao().getProductById(directProductId);
            if (p != null) {
                list = new ArrayList<>();
                OrderDetail d = new OrderDetail();
                d.product_id = p.getProduct_id();
                d.quantity = 1;
                d.price = p.getPrice();
                list.add(d);
                
                txtProductCount.setText("Sản phẩm (1)");
                currentCalculatedTotal = p.getPrice() + 20000;
                txtSubtotal.setText(String.format("%,d₫", p.getPrice()));
                txtTotal.setText(String.format("%,.0f₫", currentCalculatedTotal));
                btnOrderNow.setText("Đặt hàng • " + String.format("%,.0f₫", currentCalculatedTotal));

                CartAdapter adapter = new CartAdapter(list, () -> {});
                rvProducts.setLayoutManager(new LinearLayoutManager(this));
                rvProducts.setAdapter(adapter);
            }
        } else if (userId != -1) {
            currentOrder = db.shopDao().getCurrentCart(userId);
            if (currentOrder != null) {
                list = db.shopDao().getOrderDetails(currentOrder.order_id);
                txtProductCount.setText("Sản phẩm (" + list.size() + ")");
                
                double itemsTotal = 0;
                for (OrderDetail d : list) itemsTotal += d.price * d.quantity;
                currentCalculatedTotal = itemsTotal + 20000;
                
                txtSubtotal.setText(String.format("%,.0f₫", itemsTotal));
                txtTotal.setText(String.format("%,.0f₫", currentCalculatedTotal));
                btnOrderNow.setText("Đặt hàng • " + String.format("%,.0f₫", currentCalculatedTotal));

                CartAdapter adapter = new CartAdapter(list, () -> {});
                rvProducts.setLayoutManager(new LinearLayoutManager(this));
                rvProducts.setAdapter(adapter);
            }
        }
    }

    private boolean validateForm() {
        boolean isValid = true;
        edtBuyerName.setBackgroundResource(android.R.drawable.editbox_background);
        edtBuyerPhone.setBackgroundResource(android.R.drawable.editbox_background);
        edtAddress.setBackgroundResource(android.R.drawable.editbox_background);

        if (edtBuyerName.getText().toString().trim().isEmpty()) {
            edtBuyerName.setBackgroundResource(R.drawable.bg_edittext_error);
            isValid = false;
        }
        if (edtBuyerPhone.getText().toString().trim().isEmpty()) {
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
