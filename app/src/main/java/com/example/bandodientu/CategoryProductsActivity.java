package com.example.bandodientu;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandodientu.adapter.ProductAdapter;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Product;
import com.example.bandodientu.util.TextNormalizer;

import java.util.ArrayList;
import java.util.List;

public class CategoryProductsActivity extends BaseActivity {

    private RecyclerView rvProducts;
    private ProductAdapter adapter;
    private List<Product> fullList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_products);

        String title = getIntent().getStringExtra("category_name");
        int categoryId = getIntent().getIntExtra("category_id", -1);

        EditText edtSearch = findViewById(R.id.edtSearchCategory);
        edtSearch.setHint(title != null ? "Tìm trong " + title : "Tìm kiếm...");

        rvProducts = findViewById(R.id.rvProducts);

        new Thread(() -> {
            List<Product> products;
            if (categoryId == -1) {
                products = AppDatabase.getInstance(this).shopDao().getAllProducts();
            } else {
                products = AppDatabase.getInstance(this).shopDao().getProductsByCategory(categoryId);
            }
            fullList = products;
            runOnUiThread(() -> updateList(fullList));
        }).start();

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProducts(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void filterProducts(String query) {
        if (query.trim().isEmpty()) {
            updateList(fullList);
            return;
        }
        String normalizedQuery = TextNormalizer.normalize(query);
        List<Product> filtered = new ArrayList<>();
        for (Product p : fullList) {
            boolean matchVi = TextNormalizer.normalize(p.getName()).contains(normalizedQuery);
            boolean matchEn = p.getNameEn() != null && !p.getNameEn().isEmpty()
                    && TextNormalizer.normalize(p.getNameEn()).contains(normalizedQuery);
            if (matchVi || matchEn) filtered.add(p);
        }
        updateList(filtered);
    }

    private void updateList(List<Product> list) {
        adapter = new ProductAdapter(list);
        rvProducts.setLayoutManager(new GridLayoutManager(this, 2));
        rvProducts.setAdapter(adapter);
    }
}
