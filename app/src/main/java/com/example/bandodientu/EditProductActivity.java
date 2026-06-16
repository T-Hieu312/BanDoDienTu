package com.example.bandodientu;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Category;
import com.example.bandodientu.model.Product;
import com.example.bandodientu.util.ToastUtil;

import java.util.ArrayList;
import java.util.List;

public class EditProductActivity extends AppCompatActivity {

    private EditText edtName, edtPrice, edtImage, edtDesc, edtStock, edtDiscount;
    private Spinner spnCategory;
    private Button btnSave, btnDelete;
    private int productId = -1;
    private Product currentProduct;
    private List<Category> categoryList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_product);

        initViews();
        loadCategories();

        productId = getIntent().getIntExtra("product_id", -1);
        if (productId != -1) {
            loadProductData();
            btnDelete.setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.txtHeaderTitle)).setText("Sửa sản phẩm");
        } else {
            btnDelete.setVisibility(View.GONE);
            ((TextView) findViewById(R.id.txtHeaderTitle)).setText("Thêm sản phẩm");
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveProduct());
        btnDelete.setOnClickListener(v -> deleteProduct());
    }

    private void initViews() {
        edtName = findViewById(R.id.edtName);
        edtPrice = findViewById(R.id.edtPrice);
        edtStock = findViewById(R.id.edtStock);
        edtDiscount = findViewById(R.id.edtDiscount);
        edtImage = findViewById(R.id.edtImage);
        edtDesc = findViewById(R.id.edtDesc);
        spnCategory = findViewById(R.id.spnCategory);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);
    }

    private void loadCategories() {
        categoryList = AppDatabase.getInstance(this).shopDao().getAllCategories();
        List<String> categoryNames = new ArrayList<>();
        for (Category c : categoryList) {
            categoryNames.add(c.name);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categoryNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnCategory.setAdapter(adapter);
    }

    private void loadProductData() {
        currentProduct = AppDatabase.getInstance(this).shopDao().getProductById(productId);
        if (currentProduct != null) {
            edtName.setText(currentProduct.getName());
            edtPrice.setText(String.valueOf(currentProduct.getPrice()));
            edtStock.setText(String.valueOf(currentProduct.getStock()));
            edtDiscount.setText(String.valueOf(currentProduct.getDiscount()));
            edtImage.setText(currentProduct.getImage());
            edtDesc.setText(currentProduct.getDescription());
            
            // Set selection for spinner
            for (int i = 0; i < categoryList.size(); i++) {
                if (categoryList.get(i).category_id == currentProduct.getCategory_id()) {
                    spnCategory.setSelection(i);
                    break;
                }
            }
        }
    }

    private void saveProduct() {
        String name = edtName.getText().toString().trim();
        String priceStr = edtPrice.getText().toString().trim();
        String stockStr = edtStock.getText().toString().trim();
        String discountStr = edtDiscount.getText().toString().trim();
        String img = edtImage.getText().toString().trim();
        String desc = edtDesc.getText().toString().trim();

        if (name.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty()) {
            ToastUtil.showCustomToast(this, "Vui lòng nhập đầy đủ thông tin");
            return;
        }

        int price = Integer.parseInt(priceStr);
        int stock = Integer.parseInt(stockStr);
        int discount = discountStr.isEmpty() ? 0 : Integer.parseInt(discountStr);
        int categoryId = categoryList.get(spnCategory.getSelectedItemPosition()).category_id;

        AppDatabase db = AppDatabase.getInstance(this);
        if (productId == -1) {
            Product p = new Product(categoryId, name, price, img, desc, stock, discount);
            db.shopDao().insertProduct(p);
            ToastUtil.showCustomToast(this, "Thêm sản phẩm thành công");
        } else {
            currentProduct.setName(name);
            currentProduct.setPrice(price);
            currentProduct.setStock(stock);
            currentProduct.setDiscount(discount);
            currentProduct.setImage(img);
            currentProduct.setDescription(desc);
            currentProduct.setCategory_id(categoryId);
            db.shopDao().updateProduct(currentProduct);
            ToastUtil.showCustomToast(this, "Cập nhật thành công");
        }
        finish();
    }

    private void deleteProduct() {
        if (currentProduct != null) {
            AppDatabase.getInstance(this).shopDao().deleteProduct(currentProduct);
            ToastUtil.showCustomToast(this, "Đã xóa sản phẩm");
            finish();
        }
    }
}
