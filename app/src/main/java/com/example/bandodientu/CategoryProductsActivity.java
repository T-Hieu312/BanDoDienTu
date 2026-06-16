package com.example.bandodientu;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandodientu.adapter.ProductAdapter;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Product;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class CategoryProductsActivity extends AppCompatActivity {

    private RecyclerView rvProducts;
    private ProductAdapter adapter;
    private List<Product> fullList = new ArrayList<>();
    private List<Product> displayedList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_products);

        String title = getIntent().getStringExtra("category_name");
        int categoryId = getIntent().getIntExtra("category_id", -1);

        EditText edtSearch = findViewById(R.id.edtSearchCategory);
        edtSearch.setHint(title != null ? "Tìm trong " + title : "Tìm kiếm...");

        rvProducts = findViewById(R.id.rvProducts);
        
        // Fetch data
        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            if (categoryId == -1) {
                fullList = db.shopDao().getAllProducts();
            } else {
                fullList = db.shopDao().getProductsByCategory(categoryId);
            }
            displayedList = new ArrayList<>(fullList);
            runOnUiThread(() -> updateList(displayedList));
        }).start();

        // Search logic
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProducts(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Sort logic
        findViewById(R.id.btnSortPriceAsc).setOnClickListener(v -> sortProducts(true));
        findViewById(R.id.btnSortPriceDesc).setOnClickListener(v -> sortProducts(false));

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void filterProducts(String query) {
        displayedList.clear();
        if (query.trim().isEmpty()) {
            displayedList.addAll(fullList);
        } else {
            for (Product p : fullList) {
                if (p.getName().toLowerCase().contains(query.toLowerCase())) {
                    displayedList.add(p);
                }
            }
        }
        updateList(displayedList);
    }

    private void sortProducts(boolean asc) {
        if (displayedList == null || displayedList.isEmpty()) return;
        
        Collections.sort(displayedList, (p1, p2) -> {
            if (asc) return Integer.compare(p1.getPrice(), p2.getPrice());
            else return Integer.compare(p2.getPrice(), p1.getPrice());
        });
        
        updateList(displayedList);
    }

    private void updateList(List<Product> list) {
        adapter = new ProductAdapter(list);
        rvProducts.setLayoutManager(new GridLayoutManager(this, 2));
        rvProducts.setAdapter(adapter);
    }
}
