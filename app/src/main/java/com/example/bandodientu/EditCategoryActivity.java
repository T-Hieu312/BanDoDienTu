package com.example.bandodientu;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Category;
import com.example.bandodientu.util.ToastUtil;

public class EditCategoryActivity extends AppCompatActivity {

    private EditText edtName, edtImage;
    private Button btnSave;
    private int categoryId = -1;
    private Category currentCategory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_category);

        edtName = findViewById(R.id.edtCategoryName);
        edtImage = findViewById(R.id.edtCategoryImage);
        btnSave = findViewById(R.id.btnSaveCategory);

        categoryId = getIntent().getIntExtra("category_id", -1);
        if (categoryId != -1) {
            loadCategoryData();
            ((TextView) findViewById(R.id.txtHeaderTitle)).setText("Sửa danh mục");
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveCategory());
    }

    private void loadCategoryData() {
        new Thread(() -> {
            // Finding the category by ID
            for (Category c : AppDatabase.getInstance(this).shopDao().getAllCategories()) {
                if (c.category_id == categoryId) {
                    currentCategory = c;
                    break;
                }
            }
            if (currentCategory != null) {
                runOnUiThread(() -> {
                    edtName.setText(currentCategory.name);
                    edtImage.setText(currentCategory.image);
                });
            }
        }).start();
    }

    private void saveCategory() {
        String name = edtName.getText().toString().trim();
        String image = edtImage.getText().toString().trim();

        if (name.isEmpty() || image.isEmpty()) {
            ToastUtil.showCustomToast(this, "Vui lòng nhập đầy đủ thông tin");
            return;
        }

        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            if (categoryId == -1) {
                // Thêm mới
                Category newCat = new Category();
                newCat.name = name;
                newCat.image = image;
                db.shopDao().insertCategory(newCat);
                runOnUiThread(() -> ToastUtil.showCustomToast(this, "Thêm danh mục thành công"));
            } else {
                // Cập nhật
                currentCategory.name = name;
                currentCategory.image = image;
                db.shopDao().updateCategory(currentCategory);
                runOnUiThread(() -> ToastUtil.showCustomToast(this, "Cập nhật danh mục thành công"));
            }
            runOnUiThread(this::finish);
        }).start();
    }
}
