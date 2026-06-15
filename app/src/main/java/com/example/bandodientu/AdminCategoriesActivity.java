package com.example.bandodientu;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandodientu.adapter.AdminCategoriesAdapter;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Category;
import com.example.bandodientu.util.ToastUtil;

import java.util.List;

public class AdminCategoriesActivity extends AppCompatActivity {

    private RecyclerView rvCategories;
    private AdminCategoriesAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_categories);

        rvCategories = findViewById(R.id.rvAdminCategories);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnAddCategory).setOnClickListener(v -> {
            startActivity(new Intent(this, EditCategoryActivity.class));
        });

        loadCategories();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCategories();
    }

    private void loadCategories() {
        AppDatabase db = AppDatabase.getInstance(this);
        List<Category> categories = db.shopDao().getAllCategories();

        adapter = new AdminCategoriesAdapter(categories, new AdminCategoriesAdapter.OnCategoryActionListener() {
            @Override
            public void onEdit(Category category) {
                Intent intent = new Intent(AdminCategoriesActivity.this, EditCategoryActivity.class);
                intent.putExtra("category_id", category.category_id);
                startActivity(intent);
            }

            @Override
            public void onDelete(Category category) {
                new androidx.appcompat.app.AlertDialog.Builder(AdminCategoriesActivity.this)
                    .setTitle("Xóa danh mục")
                    .setMessage("Bạn có chắc chắn muốn xóa danh mục " + category.name + "? Các sản phẩm thuộc danh mục này có thể bị ảnh hưởng.")
                    .setPositiveButton("Xóa", (dialog, which) -> {
                        // In a real app, you should check for products in this category first
                        ToastUtil.showCustomToast(AdminCategoriesActivity.this, "Chức năng xóa đang được bảo trì");
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
            }
        });

        rvCategories.setLayoutManager(new LinearLayoutManager(this));
        rvCategories.setAdapter(adapter);
    }
}
