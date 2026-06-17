package com.example.bandodientu;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandodientu.adapter.ProductAdapter;
import com.example.bandodientu.adapter.SearchHistoryAdapter;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Product;
import com.example.bandodientu.util.TextNormalizer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SearchActivity extends BaseActivity {

    private EditText edtSearch;
    private RecyclerView rvResults, rvHistory;
    private TextView txtNoResult;
    private LinearLayout layoutHistory;
    private ProductAdapter adapter;
    private SearchHistoryAdapter historyAdapter;
    private List<String> historyList;
    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        edtSearch = findViewById(R.id.edtSearch);
        rvResults = findViewById(R.id.rvResults);
        rvHistory = findViewById(R.id.rvHistory);
        txtNoResult = findViewById(R.id.txtNoResult);
        layoutHistory = findViewById(R.id.layoutHistory);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        loadSearchHistory();

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString().trim();
                if (searchRunnable != null) searchHandler.removeCallbacks(searchRunnable);
                if (query.isEmpty()) {
                    showHistory();
                    return;
                }
                searchRunnable = () -> performSearch(query);
                searchHandler.postDelayed(searchRunnable, 250);
            }
        });

        edtSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                saveSearchQuery(edtSearch.getText().toString());
                return true;
            }
            return false;
        });
    }

    private void loadSearchHistory() {
        SharedPreferences pref = getSharedPreferences("SEARCH_PREF", MODE_PRIVATE);
        Set<String> historySet = pref.getStringSet("history", new HashSet<>());
        historyList = new ArrayList<>(historySet);
        
        historyAdapter = new SearchHistoryAdapter(historyList, query -> {
            edtSearch.setText(query);
            edtSearch.setSelection(query.length());
            performSearch(query);
        });
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        rvHistory.setAdapter(historyAdapter);
        
        showHistory();
    }

    private void saveSearchQuery(String query) {
        if (query.trim().isEmpty()) return;
        
        SharedPreferences pref = getSharedPreferences("SEARCH_PREF", MODE_PRIVATE);
        Set<String> historySet = new HashSet<>(pref.getStringSet("history", new HashSet<>()));
        historySet.add(query.trim());
        
        pref.edit().putStringSet("history", historySet).apply();
        loadSearchHistory();
    }

    private void showHistory() {
        layoutHistory.setVisibility(historyList.isEmpty() ? View.GONE : View.VISIBLE);
        rvResults.setVisibility(View.GONE);
        txtNoResult.setVisibility(View.GONE);
    }

    private void performSearch(String query) {
        layoutHistory.setVisibility(View.GONE);
        if (query.trim().isEmpty()) {
            showHistory();
            return;
        }

        String normalizedQuery = TextNormalizer.normalize(query);

        new Thread(() -> {
            List<Product> allProducts = AppDatabase.getInstance(this).shopDao().getAllProducts();
            List<Product> results = new ArrayList<>();
            for (Product p : allProducts) {
                boolean matchVi = TextNormalizer.normalize(p.getName()).contains(normalizedQuery);
                boolean matchEn = p.getNameEn() != null && !p.getNameEn().isEmpty()
                        && TextNormalizer.normalize(p.getNameEn()).contains(normalizedQuery);
                if (matchVi || matchEn) results.add(p);
            }
            runOnUiThread(() -> {
                if (results.isEmpty()) {
                    rvResults.setVisibility(View.GONE);
                    txtNoResult.setVisibility(View.VISIBLE);
                } else {
                    txtNoResult.setVisibility(View.GONE);
                    rvResults.setVisibility(View.VISIBLE);
                    adapter = new ProductAdapter(results);
                    rvResults.setLayoutManager(new GridLayoutManager(this, 2));
                    rvResults.setAdapter(adapter);
                }
            });
        }).start();
    }
}