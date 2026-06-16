package com.example.bandodientu.fragment;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandodientu.R;
import com.example.bandodientu.adapter.ProductAdapter;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Product;

import java.util.List;

public class WishlistFragment extends Fragment {

    private RecyclerView rvWishlist;
    private LinearLayout layoutEmpty;
    private int userId;

    public WishlistFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_wishlist, container, false);

        rvWishlist = view.findViewById(R.id.rvWishlist);
        layoutEmpty = view.findViewById(R.id.layoutEmptyWishlist);

        SharedPreferences pref = getActivity().getSharedPreferences("USER_INFO", Context.MODE_PRIVATE);
        userId = pref.getInt("user_id", -1);

        loadWishlist();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadWishlist();
    }

    private void loadWishlist() {
        if (userId == -1) {
            layoutEmpty.setVisibility(View.VISIBLE);
            rvWishlist.setVisibility(View.GONE);
            return;
        }

        new Thread(() -> {
            List<Product> list = AppDatabase.getInstance(getContext()).shopDao().getWishlistProducts(userId);
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (list.isEmpty()) {
                        layoutEmpty.setVisibility(View.VISIBLE);
                        rvWishlist.setVisibility(View.GONE);
                    } else {
                        layoutEmpty.setVisibility(View.GONE);
                        rvWishlist.setVisibility(View.VISIBLE);
                        ProductAdapter adapter = new ProductAdapter(list, true);
                        rvWishlist.setLayoutManager(new GridLayoutManager(getContext(), 2));
                        rvWishlist.setAdapter(adapter);
                    }
                });
            }
        }).start();
    }
}
