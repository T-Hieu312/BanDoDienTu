package com.example.bandodientu;

import android.content.Intent;
import android.os.Bundle;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandodientu.adapter.ProductAdapter;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Product;

import java.util.List;

public class AdminProductsActivity extends BaseActivity {

    private RecyclerView rvProducts;
    private ProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_products);

        rvProducts = findViewById(R.id.rvAdminProducts);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnAddProduct).setOnClickListener(v -> {
            startActivity(new Intent(this, EditProductActivity.class));
        });

        loadProducts();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }

    private void loadProducts() {
        new Thread(() -> {
            List<Product> products = AppDatabase.getInstance(this).shopDao().getAllProducts();
            runOnUiThread(() -> {
                adapter = new ProductAdapter(products);
                adapter.setAdminMode(true);
                rvProducts.setLayoutManager(new LinearLayoutManager(this));
                rvProducts.setAdapter(adapter);
            });
        }).start();
    }
}
