package com.example.bandodientu.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandodientu.EditProductActivity;
import com.example.bandodientu.R;
import com.example.bandodientu.adapter.ProductAdapter;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Product;

import java.util.List;

public class AdminProductsFragment extends Fragment {

    private RecyclerView rvProducts;
    private ProductAdapter adapter;

    public AdminProductsFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_products, container, false);

        rvProducts = view.findViewById(R.id.rvAdminProducts);
        view.findViewById(R.id.btnAddProduct).setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), EditProductActivity.class));
        });

        loadProducts();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadProducts();
    }

    private void loadProducts() {
        new Thread(() -> {
            List<Product> products = AppDatabase.getInstance(getContext()).shopDao().getAllProducts();
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    adapter = new ProductAdapter(products);
                    adapter.setAdminMode(true);
                    rvProducts.setLayoutManager(new LinearLayoutManager(getContext()));
                    rvProducts.setAdapter(adapter);
                });
            }
        }).start();
    }
}
