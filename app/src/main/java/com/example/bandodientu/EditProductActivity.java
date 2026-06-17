package com.example.bandodientu;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Product;
import com.example.bandodientu.util.ToastUtil;

public class EditProductActivity extends BaseActivity {

    private EditText edtName, edtNameEn, edtPrice, edtImage, edtDesc, edtDescEn, edtStock;
    private Spinner spinnerCategory;
    private Button btnSave, btnDelete;
    private int productId = -1;
    private Product currentProduct;

    private final int[] CATEGORY_IDS = {1, 2, 3, 4, 5};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_product);

        initViews();
        setupCategorySpinner();

        productId = getIntent().getIntExtra("product_id", -1);
        if (productId != -1) {
            loadProductData();
            btnDelete.setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.txtHeaderTitle)).setText(getString(R.string.admin_edit_prod));
        } else {
            btnDelete.setVisibility(View.GONE);
            ((TextView) findViewById(R.id.txtHeaderTitle)).setText(getString(R.string.admin_add_prod));
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveProduct());
        btnDelete.setOnClickListener(v -> deleteProduct());
    }

    private void initViews() {
        edtName = findViewById(R.id.edtName);
        edtNameEn = findViewById(R.id.edtNameEn);
        edtPrice = findViewById(R.id.edtPrice);
        edtImage = findViewById(R.id.edtImage);
        edtDesc = findViewById(R.id.edtDesc);
        edtDescEn = findViewById(R.id.edtDescEn);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        edtStock = findViewById(R.id.edtStock);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);
    }

    private void setupCategorySpinner() {
        String[] catNames = {
            getString(R.string.cat_refrigeration),
            getString(R.string.cat_electronics),
            getString(R.string.cat_appliances),
            getString(R.string.cat_phones),
            getString(R.string.cat_others)
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, catNames);
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinnerCategory.setAdapter(adapter);
    }

    private void loadProductData() {
        new Thread(() -> {
            currentProduct = AppDatabase.getInstance(this).shopDao().getProductById(productId);
            if (currentProduct != null) {
                runOnUiThread(() -> {
                    edtName.setText(currentProduct.getName());
                    edtNameEn.setText(currentProduct.getNameEn());
                    edtPrice.setText(String.valueOf(currentProduct.getPrice()));
                    edtImage.setText(currentProduct.getImage());
                    edtDesc.setText(currentProduct.getDescription());
                    edtDescEn.setText(currentProduct.getDescriptionEn());
                    edtStock.setText(String.valueOf(currentProduct.getStock()));
                    int catId = currentProduct.getCategory_id();
                    for (int i = 0; i < CATEGORY_IDS.length; i++) {
                        if (CATEGORY_IDS[i] == catId) {
                            spinnerCategory.setSelection(i);
                            break;
                        }
                    }
                });
            }
        }).start();
    }

    private void saveProduct() {
        String name = edtName.getText().toString().trim();
        String nameEn = edtNameEn.getText().toString().trim();
        String priceStr = edtPrice.getText().toString().trim();
        String img = edtImage.getText().toString().trim();
        String desc = edtDesc.getText().toString().trim();
        String descEn = edtDescEn.getText().toString().trim();
        String stockStr = edtStock.getText().toString().trim();
        int selectedCatIndex = spinnerCategory.getSelectedItemPosition();
        int catId = CATEGORY_IDS[selectedCatIndex];

        if (name.isEmpty() || priceStr.isEmpty()) {
            ToastUtil.showCustomToast(this, getString(R.string.input_required));
            return;
        }

        int price;
        try {
            price = Integer.parseInt(priceStr);
        } catch (NumberFormatException e) {
            ToastUtil.showCustomToast(this, getString(R.string.wallet_invalid_amount));
            return;
        }

        if (price <= 0) {
            ToastUtil.showCustomToast(this, getString(R.string.wallet_amount_positive));
            return;
        }

        int stock = 100;
        if (!stockStr.isEmpty()) {
            try {
                stock = Integer.parseInt(stockStr);
                if (stock < 0) stock = 0;
            } catch (NumberFormatException ignored) {}
        }
        final int finalStock = stock;

        AppDatabase db = AppDatabase.getInstance(this);
        new Thread(() -> {
            if (productId == -1) {
                Product p = new Product(catId, name, price, img, desc);
                p.setNameEn(nameEn);
                p.setDescriptionEn(descEn);
                p.setStock(finalStock);
                db.shopDao().insertProduct(p);
                runOnUiThread(() -> {
                    ToastUtil.showCustomToast(this, getString(R.string.admin_prod_added));
                    finish();
                });
            } else {
                currentProduct.setName(name);
                currentProduct.setNameEn(nameEn);
                currentProduct.setPrice(price);
                currentProduct.setImage(img);
                currentProduct.setDescription(desc);
                currentProduct.setDescriptionEn(descEn);
                currentProduct.setCategory_id(catId);
                currentProduct.setStock(finalStock);
                db.shopDao().updateProduct(currentProduct);
                runOnUiThread(() -> {
                    ToastUtil.showCustomToast(this, getString(R.string.admin_prod_updated));
                    finish();
                });
            }
        }).start();
    }

    private void deleteProduct() {
        if (currentProduct != null) {
            new Thread(() -> {
                AppDatabase.getInstance(this).shopDao().deleteProduct(currentProduct);
                runOnUiThread(() -> {
                    ToastUtil.showCustomToast(this, getString(R.string.admin_prod_deleted));
                    finish();
                });
            }).start();
        }
    }
}
