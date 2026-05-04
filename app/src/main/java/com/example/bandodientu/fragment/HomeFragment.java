package com.example.bandodientu.fragment;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.bandodientu.R;
import com.example.bandodientu.adapter.ProductAdapter;
import com.example.bandodientu.model.Product;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    RecyclerView rvFlash, rvTop;

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home, container, false);

        rvFlash = view.findViewById(R.id.rvFlashSale);
        rvTop = view.findViewById(R.id.rvTop);

        List<Product> list = new ArrayList<>();
//        list.add(new Product("Máy massage mắt", 2229000, R.drawable.sp1));
//        list.add(new Product("Đôn dài", 1890000, R.drawable.sp2));

        // Flash sale
        rvFlash.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        rvFlash.setAdapter(new ProductAdapter(list));

        // Top
        rvTop.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        rvTop.setAdapter(new ProductAdapter(list));

        return view;
    }
}