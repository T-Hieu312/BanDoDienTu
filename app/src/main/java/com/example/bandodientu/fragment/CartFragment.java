package com.example.bandodientu.fragment;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.content.Intent;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandodientu.CheckoutActivity;
import com.example.bandodientu.R;
import com.example.bandodientu.adapter.CartAdapter;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Order;
import com.example.bandodientu.model.OrderDetail;

import java.util.ArrayList;
import java.util.List;
import com.example.bandodientu.util.ToastUtil;

public class CartFragment extends Fragment {

    private RecyclerView rvCart;
    private TextView txtTotal;
    private Button btnCheckout;
    private List<OrderDetail> list = new ArrayList<>();
    private CartAdapter adapter;
    private Order currentOrder;

    public CartFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        rvCart = view.findViewById(R.id.rvCart);
        txtTotal = view.findViewById(R.id.txtTotal);
        btnCheckout = view.findViewById(R.id.btnCheckout);

        loadCart();

        btnCheckout.setOnClickListener(v -> {
            if (currentOrder != null && !list.isEmpty()) {
                Intent intent = new Intent(getActivity(), CheckoutActivity.class);
                startActivity(intent);
            } else {
                ToastUtil.showCustomToast(getContext(), getString(R.string.cart_is_empty_toast));
            }
        });

        return view;
    }

    private void updateCartVisibility(View root) {
        if (root == null) return;
        View scrollEmpty = root.findViewById(R.id.scrollEmptyCart);
        View layoutContent = root.findViewById(R.id.layoutCartContent);

        if (list.isEmpty()) {
            if (scrollEmpty != null) scrollEmpty.setVisibility(View.VISIBLE);
            if (layoutContent != null) layoutContent.setVisibility(View.GONE);
            // Change status bar to blue if empty (optional, matching user's blue theme preference)
        } else {
            if (scrollEmpty != null) scrollEmpty.setVisibility(View.GONE);
            if (layoutContent != null) layoutContent.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCart();
        if (getActivity() != null && getActivity().getWindow() != null) {
            Window window = getActivity().getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            
            // Set status bar based on state
            if (list.isEmpty()) {
                window.setStatusBarColor(Color.BLACK); // Empty cart is dark
            } else {
                window.setStatusBarColor(Color.parseColor("#003399")); // Active cart is blue
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                View decorView = window.getDecorView();
                int flags = decorView.getSystemUiVisibility();
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                decorView.setSystemUiVisibility(flags);
            }
        }
    }

    private void loadCart() {
        SharedPreferences pref = getActivity().getSharedPreferences("USER_INFO", Context.MODE_PRIVATE);
        int userId = pref.getInt("user_id", -1);

        if (userId == -1) {
            list = new ArrayList<>();
            updateCartVisibility(getView());
            return;
        }

        new Thread(() -> {
            currentOrder = AppDatabase.getInstance(getContext()).shopDao().getCurrentCart(userId);
            if (currentOrder != null) {
                list = AppDatabase.getInstance(getContext()).shopDao().getOrderDetails(currentOrder.order_id);
            } else {
                list = new ArrayList<>();
            }

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    adapter = new CartAdapter(list, this::updateTotalUI);
                    rvCart.setLayoutManager(new LinearLayoutManager(getContext()));
                    rvCart.setAdapter(adapter);
                    updateTotalUI();
                    updateCartVisibility(getView());
                });
            }
        }).start();
    }

    private void updateTotalUI() {
        txtTotal.setText(String.format("%,.0f₫", calculateTotal()));
    }

    private double calculateTotal() {
        double total = 0;
        for (OrderDetail detail : list) {
            total += detail.price * detail.quantity;
        }
        return total;
    }
}