package com.example.bandodientu.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.example.bandodientu.AdminActivity;
import com.example.bandodientu.AdminProductsActivity;
import com.example.bandodientu.LoginActivity;
import com.example.bandodientu.R;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Order;
import com.example.bandodientu.util.ToastUtil;

import java.util.List;

public class AdminDashboardFragment extends Fragment {

    private TextView txtRevenue, txtEmail;
    private Button btnLogout;

    public AdminDashboardFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_dashboard, container, false);

        txtRevenue = view.findViewById(R.id.txtAdminRevenue);
        txtEmail = view.findViewById(R.id.txtAdminEmail);
        btnLogout = view.findViewById(R.id.btnLogoutAdmin);

        SharedPreferences pref = getActivity().getSharedPreferences("USER_INFO", Context.MODE_PRIVATE);
        txtEmail.setText(pref.getString("email", "admin@gmail.com"));

        btnLogout.setOnClickListener(v -> {
            SharedPreferences.Editor editor = pref.edit();
            editor.clear();
            editor.apply();

            ToastUtil.showCustomToast(getContext(), "Đã đăng xuất Admin");
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        view.findViewById(R.id.cardManageOrders).setOnClickListener(v -> 
            startActivity(new Intent(getActivity(), AdminActivity.class)));

        view.findViewById(R.id.cardManageProducts).setOnClickListener(v -> 
            startActivity(new Intent(getActivity(), AdminProductsActivity.class)));

        view.findViewById(R.id.cardRevenue).setOnClickListener(v -> 
            startActivity(new Intent(getActivity(), AdminActivity.class)));

        loadRevenue();

        return view;
    }

    private void loadRevenue() {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(getContext());
            List<Order> deliveredOrders = db.shopDao().getOrdersByStatusForAdmin(4); // Status 4 = Delivered
            double total = 0;
            for (Order o : deliveredOrders) total += o.total_amount;
            
            final double finalTotal = total;
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> 
                    txtRevenue.setText(String.format("%,.0f₫", finalTotal)));
            }
        }).start();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadRevenue();
    }
}
