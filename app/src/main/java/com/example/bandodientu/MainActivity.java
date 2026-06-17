package com.example.bandodientu;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.bandodientu.fragment.AdminDashboardFragment;
import com.example.bandodientu.fragment.AdminProductsFragment;
import com.example.bandodientu.fragment.AdminSettingsFragment;
import com.example.bandodientu.fragment.CartFragment;
import com.example.bandodientu.fragment.CategoryFragment;
import com.example.bandodientu.fragment.HomeFragment;
import com.example.bandodientu.fragment.ProfileFragment;
import com.example.bandodientu.fragment.WishlistFragment;
import com.example.bandodientu.util.PushNotifHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.bandodientu.util.LocaleHelper;

public class MainActivity extends BaseActivity {

    private BottomNavigationView bottomNav;
    private int userRole = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences pref = getSharedPreferences("USER_INFO", MODE_PRIVATE);
        userRole = pref.getInt("role", 0);

        setContentView(R.layout.activity_main);

        PushNotifHelper.createChannel(this);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
            }
        }

        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setItemIconTintList(null); // Force icons to show original colors programmatically

        // Dynamic Menu adjustment for Admin
        if (userRole == 1) {
            bottomNav.getMenu().clear();
            bottomNav.inflateMenu(R.menu.menu_admin);
        }

        // Hiển thị HomeFragment hoặc Admin Dashboard mặc định
        if (savedInstanceState == null) {
            if (userRole == 1) {
                loadFragment(new AdminDashboardFragment());
            } else {
                loadFragment(new HomeFragment());
            }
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
            } else if (itemId == R.id.admin_dashboard) {
                fragment = new AdminDashboardFragment();
            } else if (itemId == R.id.admin_settings) {
                fragment = new AdminSettingsFragment();
            }

            return loadFragment(fragment);
        });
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
