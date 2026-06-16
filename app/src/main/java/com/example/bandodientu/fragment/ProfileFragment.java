package com.example.bandodientu.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.example.bandodientu.AdminActivity;
import com.example.bandodientu.ChangePasswordActivity;
import com.example.bandodientu.EditProfileActivity;
import com.example.bandodientu.LoginActivity;
import com.example.bandodientu.OrderTrackingActivity;
import com.example.bandodientu.R;
import com.example.bandodientu.WalletActivity;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.util.ToastUtil;

public class ProfileFragment extends Fragment {

    private TextView txtName, txtEmail;
    private TextView badgePending, badgeShipping, badgeRate;
    private Button btnLogout;
    private View btnAdminPanel, btnHotline, btnEditProfile, btnChangePassword, layoutAccountSettings;
    private int userId;

    public ProfileFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        initViews(view);
        loadUserData();
        setupOrderBadges(view);
        setupClickListeners(view);
        return view;
    }

    private void initViews(View view) {
        txtName = view.findViewById(R.id.txtProfileName);
        txtEmail = view.findViewById(R.id.txtProfileEmail);
        btnLogout = view.findViewById(R.id.btnLogout);
        badgePending = view.findViewById(R.id.badgePending);
        badgeShipping = view.findViewById(R.id.badgeShipping);
        badgeRate = view.findViewById(R.id.badgeRate);
        btnAdminPanel = view.findViewById(R.id.btnAdminPanel);
        btnEditProfile = view.findViewById(R.id.btnEditProfile);
        btnChangePassword = view.findViewById(R.id.btnChangePassword);
        layoutAccountSettings = view.findViewById(R.id.layoutAccountSettings);

        btnHotline = view.findViewById(R.id.layoutHotline);
    }

    private void loadUserData() {
        if (getActivity() == null) return;
        SharedPreferences pref = getActivity().getSharedPreferences("USER_INFO", Context.MODE_PRIVATE);
        userId = pref.getInt("user_id", -1);

        txtName.setText("Chào mừng bạn!");
        if (userId != -1) {
            String fullName = pref.getString("full_name", "Người dùng");
            txtEmail.setText(fullName);
            txtEmail.setTextColor(Color.WHITE);
            btnLogout.setText("Đăng xuất");
            layoutAccountSettings.setVisibility(View.VISIBLE);
            updateBadges();

            int role = pref.getInt("role", 0);
            if (btnAdminPanel != null) {
                btnAdminPanel.setVisibility(role == 1 ? View.VISIBLE : View.GONE);
                btnAdminPanel.setOnClickListener(v -> startActivity(new Intent(getActivity(), AdminActivity.class)));
            }
        } else {
            txtEmail.setText("Đăng nhập để nhận ưu đãi");
            btnLogout.setText("Đăng nhập / Đăng ký →");
            layoutAccountSettings.setVisibility(View.GONE);
            if (btnAdminPanel != null) btnAdminPanel.setVisibility(View.GONE);
        }
    }

    private void setupOrderBadges(View view) {
        view.findViewById(R.id.btnPending).setOnClickListener(v -> openTracking(1));
        view.findViewById(R.id.btnShipping).setOnClickListener(v -> openTracking(2));
        view.findViewById(R.id.btnRate).setOnClickListener(v -> openTracking(3));
    }

    private void openTracking(int status) {
        if (userId == -1) {
            ToastUtil.showCustomToast(getContext(), "Vui lòng đăng nhập");
            return;
        }
        Intent intent = new Intent(getActivity(), OrderTrackingActivity.class);
        intent.putExtra("status_filter", status);
        startActivity(intent);
    }

    private void setupClickListeners(View view) {
        btnLogout.setOnClickListener(v -> {
            if (userId != -1) {
                SharedPreferences.Editor editor = getActivity().getSharedPreferences("USER_INFO", Context.MODE_PRIVATE).edit();
                editor.clear();
                editor.apply();
                startActivity(new Intent(getActivity(), LoginActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
            } else {
                startActivity(new Intent(getActivity(), LoginActivity.class));
            }
        });

        btnEditProfile.setOnClickListener(v -> startActivity(new Intent(getActivity(), EditProfileActivity.class)));
        btnChangePassword.setOnClickListener(v -> startActivity(new Intent(getActivity(), ChangePasswordActivity.class)));

        if (btnHotline != null) {
            btnHotline.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:09089503636"));
                startActivity(intent);
            });
        }

        view.findViewById(R.id.btnWallet).setOnClickListener(v -> {
            if (userId != -1) startActivity(new Intent(getActivity(), WalletActivity.class));
            else ToastUtil.showCustomToast(getContext(), "Vui lòng đăng nhập");
        });
    }

    private void updateBadges() {
        if (getContext() == null || userId == -1) return;
        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(getContext());
            int pending = db.shopDao().getOrderCountByStatus(userId, 1);
            int shipping = db.shopDao().getOrderCountByStatus(userId, 2);
            int completed = db.shopDao().getOrderCountByStatus(userId, 3);

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    updateSingleBadge(badgePending, pending);
                    updateSingleBadge(badgeShipping, shipping);
                    updateSingleBadge(badgeRate, completed);
                });
            }
        }).start();
    }

    private void updateSingleBadge(TextView badge, int count) {
        if (badge != null) {
            badge.setText(String.valueOf(count));
            badge.setVisibility(count > 0 ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserData();
    }
}
