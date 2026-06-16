package com.example.bandodientu;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.bandodientu.fragment.CartFragment;
import com.example.bandodientu.fragment.CategoryFragment;
import com.example.bandodientu.fragment.HomeFragment;
import com.example.bandodientu.fragment.ProfileFragment;
import com.example.bandodientu.fragment.WishlistFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottomNav);

        // Hiển thị HomeFragment mặc định khi mới vào app
        if (savedInstanceState == null) {
            handleIntent(getIntent());
        }

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.home) {
                fragment = new HomeFragment();
            } else if (itemId == R.id.category) {
                fragment = new CategoryFragment();
            } else if (itemId == R.id.favorite) {
                fragment = new WishlistFragment();
            } else if (itemId == R.id.cart) {
                fragment = new CartFragment();
            } else if (itemId == R.id.profile) {
                fragment = new ProfileFragment();
            }

            return loadFragment(fragment);
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIntent(intent);
    }

    private void handleIntent(Intent intent) {
        if (intent != null && intent.getBooleanExtra("open_cart", false)) {
            bottomNav.setSelectedItemId(R.id.cart);
        } else {
            loadFragment(new HomeFragment());
            bottomNav.setSelectedItemId(R.id.home);
        }
    }

    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.frameLayout, fragment)
                    .commit();
            return true;
        }
        return false;
    }
}
