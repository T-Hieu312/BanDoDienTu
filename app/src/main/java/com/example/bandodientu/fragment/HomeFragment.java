package com.example.bandodientu.fragment;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Calendar;
import java.util.Locale;

import com.example.bandodientu.CategoryProductsActivity;
import com.example.bandodientu.NotificationActivity;
import com.example.bandodientu.R;
import com.example.bandodientu.SearchActivity;
import com.example.bandodientu.adapter.CategoryAdapter;
import com.example.bandodientu.adapter.ProductAdapter;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Category;
import com.example.bandodientu.model.Product;

import java.util.List;

public class HomeFragment extends Fragment {

    private RecyclerView rvCategories, rvFlashSale, rvTop;
    private EditText edtSearch;
    private View btnSeeAllFlash, btnSeeAllTop;
    private TextView txtHour, txtMinute, txtSecond;
    private CountDownTimer countDownTimer;
    private ImageView imgNotify;
    private TextView badgeNotify;
    private int userId = -1;

    public HomeFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        initViews(view);
        setupSearch();
        startFlashSaleTimer();
        loadData();

        return view;
    }

    private void initViews(View view) {
        rvCategories = view.findViewById(R.id.rvCategories);
        rvFlashSale = view.findViewById(R.id.rvFlashSale);
        rvTop = view.findViewById(R.id.rvTop);
        edtSearch = view.findViewById(R.id.edtSearch);
        btnSeeAllFlash = view.findViewById(R.id.txtSeeAllFlash);
        btnSeeAllTop = view.findViewById(R.id.txtSeeAllTop);
        txtHour = view.findViewById(R.id.txtHour);
        txtMinute = view.findViewById(R.id.txtMinute);
        txtSecond = view.findViewById(R.id.txtSecond);
        imgNotify = view.findViewById(R.id.imgNotify);
        badgeNotify = view.findViewById(R.id.badgeNotify);
        SharedPreferences pref = getActivity().getSharedPreferences("USER_INFO", android.content.Context.MODE_PRIVATE);
        userId = pref.getInt("user_id", -1);
        imgNotify.setOnClickListener(v -> startActivity(new Intent(getActivity(), NotificationActivity.class)));
    }

    private void startFlashSaleTimer() {
        // Đếm ngược đến mốc 4 giờ tiếp theo (00, 04, 08, 12, 16, 20h)
        Calendar cal = Calendar.getInstance();
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int nextBoundaryHour = ((hour / 4) + 1) * 4;
        cal.set(Calendar.HOUR_OF_DAY, Math.min(nextBoundaryHour, 24));
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        long millisLeft = cal.getTimeInMillis() - System.currentTimeMillis();
        if (millisLeft <= 0) millisLeft = 4 * 60 * 60 * 1000L;

        countDownTimer = new CountDownTimer(millisLeft, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long h = millisUntilFinished / 3600000;
                long m = (millisUntilFinished % 3600000) / 60000;
                long s = (millisUntilFinished % 60000) / 1000;
                if (txtHour != null) txtHour.setText(String.format(Locale.getDefault(), "%02d", h));
                if (txtMinute != null) txtMinute.setText(String.format(Locale.getDefault(), "%02d", m));
                if (txtSecond != null) txtSecond.setText(String.format(Locale.getDefault(), "%02d", s));
            }

            @Override
            public void onFinish() {
                if (txtHour != null) txtHour.setText("00");
                if (txtMinute != null) txtMinute.setText("00");
                if (txtSecond != null) txtSecond.setText("00");
            }
        }.start();
    }

    @Override
    public void onResume() {
        super.onResume();
        updateNotificationBadge();
    }

    private void updateNotificationBadge() {
        if (userId == -1 || badgeNotify == null) return;
        new Thread(() -> {
            int count = AppDatabase.getInstance(getContext()).shopDao().getUnreadCount(userId);
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (badgeNotify != null) {
                        if (count > 0) {
                            badgeNotify.setText(count > 99 ? "99+" : String.valueOf(count));
                            badgeNotify.setVisibility(View.VISIBLE);
                        } else {
                            badgeNotify.setVisibility(View.GONE);
                        }
                    }
                });
            }
        }).start();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
    }

    private void setupSearch() {
        edtSearch.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), SearchActivity.class);
            startActivity(intent);
        });

        if (btnSeeAllFlash != null) {
            btnSeeAllFlash.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), CategoryProductsActivity.class);
                intent.putExtra("category_name", getString(R.string.flash_sale));
                startActivity(intent);
            });
        }

        if (btnSeeAllTop != null) {
            btnSeeAllTop.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), CategoryProductsActivity.class);
                intent.putExtra("category_name", getString(R.string.top_selling));
                startActivity(intent);
            });
        }
    }

    private void loadData() {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(getContext());
            List<Category> categories = db.shopDao().getAllCategories();
            List<Product> products = db.shopDao().getAllProducts();

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    CategoryAdapter catAdapter = new CategoryAdapter(categories, category -> {
                        Intent intent = new Intent(getActivity(), CategoryProductsActivity.class);
                        intent.putExtra("category_id", category.category_id);
                        intent.putExtra("category_name", category.name);
                        startActivity(intent);
                    });
                    rvCategories.setLayoutManager(new GridLayoutManager(getContext(), 5));
                    rvCategories.setAdapter(catAdapter);

                    ProductAdapter flashSaleAdapter = new ProductAdapter(products);
                    rvFlashSale.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
                    rvFlashSale.setAdapter(flashSaleAdapter);

                    ProductAdapter topAdapter = new ProductAdapter(products);
                    rvTop.setLayoutManager(new GridLayoutManager(getContext(), 2));
                    rvTop.setAdapter(topAdapter);
                });
            }
        }).start();
    }
}
