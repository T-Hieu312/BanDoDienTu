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

import com.example.bandodientu.R;
import com.example.bandodientu.SearchActivity;
import com.example.bandodientu.adapter.CategoryAdapter;
import com.example.bandodientu.adapter.ProductAdapter;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Category;
import com.example.bandodientu.model.Product;

import java.util.List;

public class CategoryFragment extends Fragment {

    private RecyclerView rvSidebar, rvSubcategories, rvRecommended;

    public CategoryFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_category, container, false);

        rvSidebar = view.findViewById(R.id.rvSidebar);
        rvSubcategories = view.findViewById(R.id.rvSubcategories);
        rvRecommended = view.findViewById(R.id.rvRecommended);

        EditText edtSearch = view.findViewById(R.id.edtSearchCategory);
        edtSearch.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), SearchActivity.class));
        });

        AppDatabase db = AppDatabase.getInstance(getContext());
        List<Category> categories = db.shopDao().getAllCategories();
        List<Product> products = db.shopDao().getAllProducts();

        // Sidebar
        rvSidebar.setLayoutManager(new LinearLayoutManager(getContext()));
        rvSidebar.setAdapter(new CategoryAdapter(categories));

        // Subcategories (Mocking with the same list for UI)
        rvSubcategories.setLayoutManager(new GridLayoutManager(getContext(), 3));
        rvSubcategories.setAdapter(new CategoryAdapter(categories));

        // Recommended
        rvRecommended.setLayoutManager(new GridLayoutManager(getContext(), 2));
        rvRecommended.setAdapter(new ProductAdapter(products));

        return view;
    }
}