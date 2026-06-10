package com.example.bandodientu;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Product;
import com.example.bandodientu.util.ToastUtil;

public class EditProductActivity extends AppCompatActivity {

    private EditText edtName, edtPrice, edtImage, edtDesc, edtCategoryId;
    private Button btnSave, btnDelete;
    private int productId = -1;
    private Product currentProduct;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_product);

        initViews();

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
        edtImage = findViewById(R.id.edtImage);
        edtDesc = findViewById(R.id.edtDesc);
        edtCategoryId = findViewById(R.id.edtCategoryId);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);
    }

    private void loadProductData() {
        currentProduct = AppDatabase.getInstance(this).shopDao().getProductById(productId);
        if (currentProduct != null) {
            edtName.setText(currentProduct.getName());
            edtPrice.setText(String.valueOf(currentProduct.getPrice()));
            edtImage.setText(currentProduct.getImage());
            edtDesc.setText(currentProduct.getDescription());
            edtCategoryId.setText(String.valueOf(currentProduct.getCategory_id()));
        }
    }

    private void saveProduct() {
        String name = edtName.getText().toString().trim();
        String priceStr = edtPrice.getText().toString().trim();
        String img = edtImage.getText().toString().trim();
        String desc = edtDesc.getText().toString().trim();
        String catIdStr = edtCategoryId.getText().toString().trim();

        if (name.isEmpty() || priceStr.isEmpty() || catIdStr.isEmpty()) {
            ToastUtil.showCustomToast(this, "Vui lòng nhập đầy đủ thông tin");
            return;
        }

        int price = Integer.parseInt(priceStr);
        int catId = Integer.parseInt(catIdStr);

        AppDatabase db = AppDatabase.getInstance(this);
        if (productId == -1) {
            Product p = new Product(catId, name, price, img, desc);
            db.shopDao().insertProduct(p);
            ToastUtil.showCustomToast(this, "Thêm sản phẩm thành công");
        } else {
            currentProduct.setName(name);
            currentProduct.setPrice(price);
            currentProduct.setImage(img);
            currentProduct.setDescription(desc);
            currentProduct.setCategory_id(catId);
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
