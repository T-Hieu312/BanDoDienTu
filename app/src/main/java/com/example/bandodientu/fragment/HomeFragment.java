package com.example.bandodientu.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandodientu.CategoryProductsActivity;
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

    public HomeFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        initViews(view);
        setupSearch();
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
                    rvCategories.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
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
