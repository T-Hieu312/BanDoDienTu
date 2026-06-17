package com.example.bandodientu.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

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
import com.example.bandodientu.util.LocaleHelper;

import java.util.List;

public class CategoryFragment extends Fragment {

    private RecyclerView rvMainCategories, rvSubcategories, rvRecommended;
    private TextView txtHeaderName, txtHeaderCount, txtViewAll;
    private Category selectedCategory;

    public CategoryFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_category, container, false);

        initViews(view);
        loadCategories();
        loadRecommended();

        view.findViewById(R.id.edtSearchCategory).setOnClickListener(v ->
            startActivity(new Intent(getActivity(), SearchActivity.class)));

        return view;
    }

    private void initViews(View view) {
        rvMainCategories = view.findViewById(R.id.rvMainCategories);
        rvSubcategories = view.findViewById(R.id.rvSubcategories);
        rvRecommended = view.findViewById(R.id.rvRecommended);
        txtHeaderName = view.findViewById(R.id.txtHeaderName);
        txtHeaderCount = view.findViewById(R.id.txtHeaderCount);
        txtViewAll = view.findViewById(R.id.txtViewAllInCategory);

        rvSubcategories.setHasFixedSize(false);
        rvSubcategories.setNestedScrollingEnabled(false);
        rvRecommended.setHasFixedSize(false);
        rvRecommended.setNestedScrollingEnabled(false);
    }

    private void loadCategories() {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(getContext());
            List<Category> categories = db.shopDao().getAllCategories();

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    CategoryAdapter adapter = new CategoryAdapter(categories, category -> {
                        selectedCategory = category;
                        loadCategoryProducts();
                    });
                    adapter.setVerticalMode(true);
                    rvMainCategories.setLayoutManager(new LinearLayoutManager(getContext()));
                    rvMainCategories.setAdapter(adapter);

                    if (!categories.isEmpty()) {
                        selectedCategory = categories.get(0);
                        loadCategoryProducts();
                    }
                });
            }
        }).start();
    }

    private void loadCategoryProducts() {
        if (selectedCategory == null) return;

        String lang = LocaleHelper.getLanguage(requireContext());
        String displayName = translateCategory(selectedCategory.name, lang);

        txtHeaderName.setText(displayName);
        txtViewAll.setText(getString(R.string.view_all_in_cat_format, displayName));

        txtViewAll.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CategoryProductsActivity.class);
            intent.putExtra("category_id", selectedCategory.category_id);
            intent.putExtra("category_name", selectedCategory.name);
            startActivity(intent);
        });

        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(getContext());
            List<Product> products = db.shopDao().getProductsByCategory(selectedCategory.category_id);

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    txtHeaderCount.setText(getString(R.string.product_count_format, products.size()));
                    ProductAdapter subAdapter = new ProductAdapter(products);
                    rvSubcategories.setLayoutManager(new GridLayoutManager(getContext(), 2));
                    rvSubcategories.setAdapter(subAdapter);
                });
            }
        }).start();
    }

    private String translateCategory(String viName, String lang) {
        if (!"en".equals(lang)) return viName;
        switch (viName) {
            case "Điện lạnh": return getString(R.string.cat_refrigeration);
            case "Điện tử": return getString(R.string.cat_electronics);
            case "Điện gia dụng": return getString(R.string.cat_appliances);
            case "Điện thoại": return getString(R.string.cat_phones);
            case "Sản phẩm khác": return getString(R.string.cat_others);
            default: return viName;
        }
    }

    private void loadRecommended() {
        new Thread(() -> {
            List<Product> products = AppDatabase.getInstance(getContext()).shopDao().getAllProducts();
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    ProductAdapter adapter = new ProductAdapter(products);
                    rvRecommended.setLayoutManager(new GridLayoutManager(getContext(), 2));
                    rvRecommended.setAdapter(adapter);
                });
            }
        }).start();
    }
}
