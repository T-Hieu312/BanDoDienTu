package com.example.bandodientu.fragment;

import android.os.Build;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import androidx.fragment.app.Fragment;

import com.example.bandodientu.R;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandodientu.R;
import com.example.bandodientu.adapter.ProductAdapter;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Product;

import java.util.ArrayList;
import java.util.List;

public class WishlistFragment extends Fragment {

    private RecyclerView rvWishlist;
    private View layoutEmpty;
    private List<Product> list = new ArrayList<>();
    private ProductAdapter adapter;

    public WishlistFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_wishlist, container, false);

        rvWishlist = view.findViewById(R.id.rvWishlist); // Make sure to add this ID to XML
        layoutEmpty = view.findViewById(R.id.layoutEmptyWishlist); // Add ID to wrapping LinearLayout of empty state

        loadWishlist();

        return view;
    }

    private void loadWishlist() {
        if (getActivity() == null) return;
        
        SharedPreferences pref = getActivity().getSharedPreferences("USER_INFO", Context.MODE_PRIVATE);
        int userId = pref.getInt("user_id", -1);

        if (userId != -1) {
            list = AppDatabase.getInstance(getContext()).shopDao().getWishlistProducts(userId);
            
            if (list == null) list = new ArrayList<>();

            // If RecyclerView doesn't exist in XML yet, we'll need to add it.
            // Assuming we'll update the XML next.
            if (rvWishlist != null) {
                adapter = new ProductAdapter(list, true);
                rvWishlist.setLayoutManager(new GridLayoutManager(getContext(), 2));
                rvWishlist.setAdapter(adapter);
                
                if (list.isEmpty()) {
                    rvWishlist.setVisibility(View.GONE);
                    if (layoutEmpty != null) layoutEmpty.setVisibility(View.VISIBLE);
                } else {
                    rvWishlist.setVisibility(View.VISIBLE);
                    if (layoutEmpty != null) layoutEmpty.setVisibility(View.GONE);
                }
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadWishlist();
        if (getActivity() != null && getActivity().getWindow() != null) {
            Window window = getActivity().getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.parseColor("#003399"));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                View decorView = window.getDecorView();
                int flags = decorView.getSystemUiVisibility();
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                decorView.setSystemUiVisibility(flags);
            }
        }
    }
}