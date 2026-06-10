package com.example.bandodientu.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.example.bandodientu.AdminActivity;
import com.example.bandodientu.LoginActivity;
import com.example.bandodientu.OrderTrackingActivity;
import com.example.bandodientu.R;
import com.example.bandodientu.WalletActivity;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.util.ToastUtil;

public class ProfileFragment extends Fragment {

    private TextView txtName, txtEmail;
    private TextView badgePending, badgeProcessing, badgeShipping, badgeRate;
    private Button btnLogout;
    private View btnAdminPanel;
    private int userId;

    public ProfileFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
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
        badgeProcessing = view.findViewById(R.id.badgeProcessing);
        badgeShipping = view.findViewById(R.id.badgeShipping);
        badgeRate = view.findViewById(R.id.badgeRate);
        btnAdminPanel = view.findViewById(R.id.btnAdminPanel);
    }

    private void loadUserData() {
        if (getActivity() == null) return;
        SharedPreferences pref = getActivity().getSharedPreferences("USER_INFO", Context.MODE_PRIVATE);
        userId = pref.getInt("user_id", -1);

        // ALWAYS show "Chào mừng bạn!" as the primary title
        txtName.setText("Chào mừng bạn!");
        txtName.setVisibility(View.VISIBLE);

        if (userId != -1) {
            // Logged in
            String fullName = pref.getString("full_name", "User");
            txtEmail.setText(fullName); // User name as sub-header
            txtEmail.setTextColor(Color.WHITE);
            txtEmail.setTextSize(16);
            
            btnLogout.setText("Đăng xuất");
            btnLogout.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#FFA500"))); // Orange
            btnLogout.setTextColor(Color.WHITE);
            updateBadges();

            int role = pref.getInt("role", 0);
            if (btnAdminPanel != null) {
                btnAdminPanel.setVisibility(role == 1 ? View.VISIBLE : View.GONE);
                btnAdminPanel.setOnClickListener(v -> startActivity(new Intent(getActivity(), AdminActivity.class)));
            }
        } else {
            // Guest
            txtEmail.setText("Theo dõi đơn hàng & nhận ưu đãi độc quyền");
            txtEmail.setTextColor(Color.parseColor("#CCCCCC"));
            txtEmail.setTextSize(12);
            
            btnLogout.setText("Đăng nhập / Đăng ký →");
            btnLogout.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#121A33"))); // Dark Blue
            btnLogout.setTextColor(Color.WHITE);
            hideAllBadges();
            
            if (btnAdminPanel != null) btnAdminPanel.setVisibility(View.GONE);
        }
    }

    private void setupOrderBadges(View view) {
        view.findViewById(R.id.btnPending).setOnClickListener(v -> openTracking(1)); // Chờ xác nhận
        view.findViewById(R.id.btnProcessing).setOnClickListener(v -> openTracking(2)); // Chờ lấy hàng
        view.findViewById(R.id.btnShipping).setOnClickListener(v -> openTracking(2)); // Chờ giao hàng -> Status 2
        view.findViewById(R.id.btnRate).setOnClickListener(v -> openTracking(3)); // Đánh giá -> Status 3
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

    private void updateBadges() {
        if (getContext() == null || userId == -1) return;
        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(getContext());
            // Status: 1: Chờ xác nhận, 2: Đang giao, 3: Đã giao
            int pendingCount = db.shopDao().getOrderCountByStatus(userId, 1);
            int shippingCount = db.shopDao().getOrderCountByStatus(userId, 2);
            int completedCount = db.shopDao().getOrderCountByStatus(userId, 3);

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    updateSingleBadge(badgePending, pendingCount);
                    updateSingleBadge(badgeShipping, shippingCount);
                    updateSingleBadge(badgeRate, completedCount);
                    // Processing badge is hidden or mapped to 2 as well
                    badgeProcessing.setVisibility(View.GONE);
                });
            }
        }).start();
    }

    private void updateSingleBadge(TextView badge, int count) {
        if (badge == null) return;
        if (count > 0) {
            badge.setText(String.valueOf(count));
            badge.setVisibility(View.VISIBLE);
            badge.setBackground(null);
            badge.setTextColor(Color.parseColor("#FF0000")); // Solid Red Text
            badge.setTextSize(13); // Make it visible
            badge.setTypeface(null, android.graphics.Typeface.BOLD);
        } else {
            badge.setVisibility(View.GONE);
        }
    }

    private void hideAllBadges() {
        if (badgePending != null) badgePending.setVisibility(View.GONE);
        if (badgeProcessing != null) badgeProcessing.setVisibility(View.GONE);
        if (badgeShipping != null) badgeShipping.setVisibility(View.GONE);
        if (badgeRate != null) badgeRate.setVisibility(View.GONE);
    }

    private void setupClickListeners(View view) {
        btnLogout.setOnClickListener(v -> {
            if (userId != -1) {
                SharedPreferences.Editor editor = getActivity().getSharedPreferences("USER_INFO", Context.MODE_PRIVATE).edit();
                editor.clear();
                editor.apply();
                ToastUtil.showCustomToast(getContext(), "Đã đăng xuất thành công");
                startActivity(new Intent(getActivity(), LoginActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
            } else {
                startActivity(new Intent(getActivity(), LoginActivity.class));
            }
        });

        view.findViewById(R.id.btnWallet).setOnClickListener(v -> {
            if (userId != -1) startActivity(new Intent(getActivity(), WalletActivity.class));
            else ToastUtil.showCustomToast(getContext(), "Vui lòng đăng nhập để xem ví");
        });

        view.findViewById(R.id.txtViewOrderHistory).setOnClickListener(v -> {
            if (userId != -1) startActivity(new Intent(getActivity(), OrderTrackingActivity.class));
            else ToastUtil.showCustomToast(getContext(), "Vui lòng đăng nhập");
        });

        int[] ids = {R.id.ic1, R.id.ic2, R.id.ic3, R.id.ic4, R.id.ic5, R.id.ic_policy};
        String[] titles = {"Hướng dẫn mua online", "Phương thức thanh toán", "Thông tin chuyển khoản", "Đổi trả, bảo hành", "Giao hàng, lắp đặt", "Điều khoản sử dụng"};
        String[] contents = {
            "1. Chọn sản phẩm\n2. Thêm vào giỏ hàng\n3. Nhập địa chỉ và thanh toán",
            "Chúng tôi hỗ trợ:\n- Thanh toán khi nhận hàng (COD)\n- Chuyển khoản ngân hàng",
            "Ngân hàng Vietcombank\nSố tài khoản: 0123456789\nChủ TK: CONG TY DIEN TU",
            "Chính sách đổi trả trong 7 ngày nếu có lỗi từ nhà sản xuất. Bảo hành chính hãng 12-24 tháng.",
            "Giao hàng nhanh trong 24h nội thành. Miễn phí lắp đặt cho các thiết bị điện lạnh.",
            "Bằng cách sử dụng ứng dụng, bạn đồng ý với các điều khoản bảo mật và quy định mua hàng của chúng tôi."
        };

        for (int i = 0; i < ids.length; i++) {
            final String title = titles[i];
            final String content = contents[i];
            View item = view.findViewById(ids[i]);
            if (item != null && item.getParent() instanceof View) {
                ((View) item.getParent()).setOnClickListener(v -> showInfoDialog(title, content));
            }
        }
    }

    private void showInfoDialog(String title, String content) {
        new androidx.appcompat.app.AlertDialog.Builder(getContext()).setTitle(title).setMessage(content).setPositiveButton("Đóng", null).show();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserData();
        if (getActivity() != null && getActivity().getWindow() != null) {
            Window window = getActivity().getWindow();
            window.setStatusBarColor(Color.parseColor("#003399"));
            View decorView = window.getDecorView();
            int flags = decorView.getSystemUiVisibility();
            flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            decorView.setSystemUiVisibility(flags);
        }
    }
}
