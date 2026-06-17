package com.example.bandodientu.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.example.bandodientu.AdminActivity;
import com.example.bandodientu.LoginActivity;
import com.example.bandodientu.OrderTrackingActivity;
import com.example.bandodientu.R;
import com.example.bandodientu.WalletActivity;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.util.LocaleHelper;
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

        view.findViewById(R.id.btnChangeLanguage).setOnClickListener(v -> toggleLanguage());
        view.findViewById(R.id.btnHotline).setOnClickListener(v ->
            startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:0908070605"))));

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

        txtName.setText(getString(R.string.greeting));
        txtName.setVisibility(View.VISIBLE);

        if (userId != -1) {
            String fullName = pref.getString("full_name", "User");
            txtEmail.setText(fullName);
            txtEmail.setTextColor(Color.WHITE);
            txtEmail.setTextSize(16);
            
            btnLogout.setText(getString(R.string.logout));
            btnLogout.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#FFA500")));
            btnLogout.setTextColor(Color.WHITE);
            updateBadges();

            int role = pref.getInt("role", 0);
            if (btnAdminPanel != null) {
                btnAdminPanel.setVisibility(role == 1 ? View.VISIBLE : View.GONE);
                btnAdminPanel.setOnClickListener(v -> startActivity(new Intent(getActivity(), AdminActivity.class)));
            }
        } else {
            txtEmail.setText(getString(R.string.cart_empty_sub)); 
            txtEmail.setTextColor(Color.parseColor("#CCCCCC"));
            txtEmail.setTextSize(12);
            
            btnLogout.setText(getString(R.string.profile_login_btn));
            btnLogout.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#121A33")));
            btnLogout.setTextColor(Color.WHITE);
            hideAllBadges();
            
            if (btnAdminPanel != null) btnAdminPanel.setVisibility(View.GONE);
        }
    }

    private void setupOrderBadges(View view) {
        view.findViewById(R.id.btnPending).setOnClickListener(v -> openTracking(1));
        view.findViewById(R.id.btnProcessing).setOnClickListener(v -> openTracking(2));
        view.findViewById(R.id.btnShipping).setOnClickListener(v -> openTracking(3));
        view.findViewById(R.id.btnRate).setOnClickListener(v -> openTracking(4));
    }

    private void openTracking(int status) {
        if (userId == -1) {
            ToastUtil.showCustomToast(getContext(), getString(R.string.please_sign_in));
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
            int c1 = db.shopDao().getOrderCountByStatus(userId, 1);
            int c2 = db.shopDao().getOrderCountByStatus(userId, 2);
            int c3 = db.shopDao().getOrderCountByStatus(userId, 3);
            int c4 = db.shopDao().getOrderCountByStatus(userId, 4);

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    updateSingleBadge(badgePending, c1);
                    updateSingleBadge(badgeProcessing, c2);
                    updateSingleBadge(badgeShipping, c3);
                    updateSingleBadge(badgeRate, c4);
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
            badge.setTextColor(Color.parseColor("#FF0000"));
            badge.setTextSize(13);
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

    private void toggleLanguage() {
        String currentLang = LocaleHelper.getLanguage(getContext());
        String targetLang = currentLang.equals("vi") ? "en" : "vi";
        String message = "vi".equals(targetLang)
                ? getString(R.string.lang_confirm_msg_to_vi)
                : getString(R.string.lang_confirm_msg);

        new androidx.appcompat.app.AlertDialog.Builder(getContext())
                .setTitle(getString(R.string.lang_confirm_title))
                .setMessage(message)
                .setPositiveButton(getString(R.string.confirm_yes), (dialog, which) -> {
                    LocaleHelper.setLocale(getContext(), targetLang);
                    Intent intent = new Intent(getActivity(), com.example.bandodientu.MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    if (getActivity() != null) getActivity().finish();
                })
                .setNegativeButton(getString(R.string.confirm_no), null)
                .show();
    }

    private void setupClickListeners(View view) {
        btnLogout.setOnClickListener(v -> {
            if (userId != -1) {
                SharedPreferences.Editor editor = getActivity().getSharedPreferences("USER_INFO", Context.MODE_PRIVATE).edit();
                editor.clear();
                editor.apply();
                ToastUtil.showCustomToast(getContext(), getString(R.string.logout_success));
                startActivity(new Intent(getActivity(), LoginActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
            } else {
                startActivity(new Intent(getActivity(), LoginActivity.class));
            }
        });

        view.findViewById(R.id.btnWallet).setOnClickListener(v -> {
            if (userId != -1) startActivity(new Intent(getActivity(), WalletActivity.class));
            else ToastUtil.showCustomToast(getContext(), getString(R.string.please_sign_in_to_view_wallet));
        });

        view.findViewById(R.id.txtViewOrderHistory).setOnClickListener(v -> {
            if (userId != -1) startActivity(new Intent(getActivity(), OrderTrackingActivity.class));
            else ToastUtil.showCustomToast(getContext(), getString(R.string.please_sign_in));
        });

        int[] ids = {R.id.btnGuide, R.id.btnPayment, R.id.btnBank, R.id.btnReturn, R.id.btnDelivery, R.id.btnTerms};
        String[] titles = {
            getString(R.string.guide_online), getString(R.string.payment_method),
            getString(R.string.bank_info), getString(R.string.return_policy),
            getString(R.string.delivery_install), getString(R.string.terms_of_use)
        };
        String[] contents = {
            "1. Choose product\n2. Add to cart\n3. Enter address and pay",
            "We support:\n- Cash on Delivery (COD)\n- Bank Transfer",
            "Vietcombank\nAccount: 0123456789\nName: ELECTRONIC COMPANY",
            "7-day return for manufacturer defects. 12-24 month warranty.",
            "Fast 24h delivery. Free installation for refrigeration devices.",
            "By using the app, you agree to our terms and conditions."
        };

        for (int i = 0; i < ids.length; i++) {
            final String title = titles[i];
            final String content = contents[i];
            View item = view.findViewById(ids[i]);
            if (item != null) {
                item.setOnClickListener(v -> showInfoDialog(title, content));
            }
        }
    }

    private void showInfoDialog(String title, String content) {
        new androidx.appcompat.app.AlertDialog.Builder(getContext()).setTitle(title).setMessage(content).setPositiveButton(getString(R.string.dialog_close), null).show();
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
