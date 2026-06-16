package com.example.bandodientu.fragment;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import com.example.bandodientu.CategoryProductsActivity;
import com.example.bandodientu.R;
import com.example.bandodientu.SearchActivity;
import com.example.bandodientu.adapter.CategoryAdapter;
import com.example.bandodientu.adapter.ProductAdapter;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Category;
import com.example.bandodientu.model.Product;

import java.util.Collections;
import java.util.List;

public class HomeFragment extends Fragment {

    RecyclerView rvFlash, rvTop, rvCategories;
    TextView txtHour, txtMinute, txtSecond;
    CountDownTimer timer;

    public HomeFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        rvFlash = view.findViewById(R.id.rvFlashSale);
        rvTop = view.findViewById(R.id.rvTop);
        rvCategories = view.findViewById(R.id.rvCategories);
        
        txtHour = view.findViewById(R.id.txtHour);
        txtMinute = view.findViewById(R.id.txtMinute);
        txtSecond = view.findViewById(R.id.txtSecond);

        EditText edtSearch = view.findViewById(R.id.edtSearch);
        edtSearch.setFocusable(false);
        edtSearch.setOnClickListener(v -> startActivity(new Intent(getActivity(), SearchActivity.class)));

        view.findViewById(R.id.txtSeeAllFlash).setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CategoryProductsActivity.class);
            intent.putExtra("category_name", "Flash Sale");
            startActivity(intent);
        });

        view.findViewById(R.id.txtSeeAllTop).setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CategoryProductsActivity.class);
            intent.putExtra("category_name", "Sản phẩm bán chạy");
            startActivity(intent);
        });

        startFlashSaleCountdown();
        loadData();

        return view;
    }

    private void loadData() {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(getContext());
            List<Product> allProducts = db.shopDao().getAllProducts();
            List<Category> categories = db.shopDao().getAllCategories();
            
            // Lấy dữ liệu Top bán chạy thật từ DB
            List<Product> topSelling = db.shopDao().getTopSellingProducts();
            
            // Nếu chưa có đơn hàng nào thành công, lấy mặc định vài sản phẩm
            if (topSelling.isEmpty()) {
                topSelling = allProducts.size() > 5 ? allProducts.subList(0, 5) : allProducts;
            }

            // Flash sale: Lấy ngẫu nhiên hoặc theo thứ tự
            List<Product> flashList = allProducts.size() > 10 ? allProducts.subList(0, 10) : allProducts;

            if (getActivity() != null) {
                List<Product> finalTopSelling = topSelling;
                getActivity().runOnUiThread(() -> {
                    // Categories
                    rvCategories.setLayoutManager(new GridLayoutManager(getContext(), 5));
                    rvCategories.setAdapter(new CategoryAdapter(categories));

                    // Flash sale
                    rvFlash.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
                    rvFlash.setAdapter(new ProductAdapter(flashList));

                    // Top Selling
                    rvTop.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
                    rvTop.setAdapter(new ProductAdapter(finalTopSelling));
                });
            }
        }).start();
    }

    private void startFlashSaleCountdown() {
        long duration = 8 * 60 * 60 * 1000; // 8 tiếng
        timer = new CountDownTimer(duration, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long hours = (millisUntilFinished / (1000 * 60 * 60)) % 24;
                long minutes = (millisUntilFinished / (1000 * 60)) % 60;
                long seconds = (millisUntilFinished / 1000) % 60;
                txtHour.setText(String.format("%02d", hours));
                txtMinute.setText(String.format("%02d", minutes));
                txtSecond.setText(String.format("%02d", seconds));
            }
            @Override
            public void onFinish() {}
        }.start();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (timer != null) timer.cancel();
    }
}
