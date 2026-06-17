package com.example.bandodientu;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Order;
import com.example.bandodientu.model.OrderDetail;
import com.example.bandodientu.model.Product;
import com.example.bandodientu.model.Wishlist;
import com.example.bandodientu.util.LangHelper;
import com.example.bandodientu.util.LocaleHelper;
import com.example.bandodientu.util.ProductPriceUtil;
import com.example.bandodientu.util.ToastUtil;

import java.util.List;

public class ProductDetailActivity extends BaseActivity {

    private ImageView imgProduct;
    private TextView txtName, txtPrice, txtDesc, txtOldPrice, txtSubtotal, txtDiscountPercent;
    private TextView txtProductId;
    private View layoutDiscount;
    private Button btnAddToCart, btnBuyNow;
    private ImageButton btnBack, btnShare, btnWishlistTop, btnCartTop;
    private int productId;
    private Product currentProduct;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        initStatusBar();
        initViews();

        productId = getIntent().getIntExtra("product_id", -1);
        new Thread(() -> {
            currentProduct = AppDatabase.getInstance(this).shopDao().getProductById(productId);
            if (currentProduct != null) {
                runOnUiThread(() -> {
                    displayProductDetails();
                    updateWishlistIcon();
                    if (currentProduct.getStock() == 0) {
                        btnAddToCart.setEnabled(false);
                        btnBuyNow.setEnabled(false);
                        btnAddToCart.setAlpha(0.4f);
                        btnBuyNow.setAlpha(0.4f);
                        btnAddToCart.setText(getString(R.string.out_of_stock));
                        btnBuyNow.setText(getString(R.string.out_of_stock));
                    }
                });
            }
        }).start();

        setupClickListeners();
    }

    private void initStatusBar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.TRANSPARENT);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            }
        }
    }

    private void initViews() {
        imgProduct = findViewById(R.id.imgProductLarge);
        txtName = findViewById(R.id.txtProductName);
        txtPrice = findViewById(R.id.txtProductPrice);
        txtOldPrice = findViewById(R.id.txtOldPrice);
        txtDiscountPercent = findViewById(R.id.txtDiscountPercent);
        layoutDiscount = findViewById(R.id.layoutDiscount);
        txtDesc = findViewById(R.id.txtDescription);
        txtSubtotal = findViewById(R.id.txtSubtotal);
        txtProductId = findViewById(R.id.txtProductId);

        btnAddToCart = findViewById(R.id.btnAddToCart);
        btnBuyNow = findViewById(R.id.btnBuyNow);

        btnBack = findViewById(R.id.btnBack);
        btnShare = findViewById(R.id.btnShare);
        btnWishlistTop = findViewById(R.id.btnWishlistTop);
        btnCartTop = findViewById(R.id.btnCartTop);
    }

    private void displayProductDetails() {
        String lang = LocaleHelper.getLanguage(this);
        txtName.setText(LangHelper.getName(currentProduct, lang));
        txtDesc.setText(LangHelper.getDescription(currentProduct, lang));
        
        ProductPriceUtil.PriceInfo priceInfo = ProductPriceUtil.getPriceInfo(currentProduct.getProduct_id(), currentProduct.getPrice());

        txtPrice.setText(priceInfo.formattedCurrentPrice);
        txtSubtotal.setText(getString(R.string.subtotal_label) + " " + priceInfo.formattedCurrentPrice);
        txtProductId.setText(getString(R.string.product_id_label) + " " + (100000 + currentProduct.getProduct_id()));

        if (priceInfo.isDiscounted) {
            layoutDiscount.setVisibility(View.VISIBLE);
            txtDiscountPercent.setText("-" + priceInfo.discountPercent + "%");
            txtOldPrice.setText(priceInfo.formattedOldPrice);
            txtOldPrice.setPaintFlags(txtOldPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            layoutDiscount.setVisibility(View.GONE);
        }

        Glide.with(this).load(currentProduct.getImage()).into(imgProduct);
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnShare.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_SUBJECT, currentProduct.getName());
            intent.putExtra(Intent.EXTRA_TEXT, "Check out this product: " + currentProduct.getName());
            startActivity(Intent.createChooser(intent, "Share product"));
        });

        btnAddToCart.setOnClickListener(v -> addToCart());
        
        btnBuyNow.setOnClickListener(v -> {
            Intent intent = new Intent(this, CheckoutActivity.class);
            intent.putExtra("direct_product_id", productId);
            startActivity(intent);
        });

        btnWishlistTop.setOnClickListener(v -> toggleWishlist());
        btnCartTop.setOnClickListener(v -> finish());
    }

    private void toggleWishlist() {
        SharedPreferences pref = getSharedPreferences("USER_INFO", MODE_PRIVATE);
        int userId = pref.getInt("user_id", -1);

        if (userId == -1) {
            ToastUtil.showCustomToast(this, "Please sign in to save wishlist");
            return;
        }

        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            Wishlist item = db.shopDao().getWishlistItem(userId, productId);

            if (item == null) {
                Wishlist newItem = new Wishlist();
                newItem.userId = userId;
                newItem.productId = productId;
                db.shopDao().insertWishlist(newItem);
                runOnUiThread(() -> {
                    btnWishlistTop.setImageResource(android.R.drawable.btn_star_big_on);
                    ToastUtil.showCustomToast(this, "Added to wishlist");
                });
            } else {
                db.shopDao().deleteWishlist(userId, productId);
                runOnUiThread(() -> {
                    btnWishlistTop.setImageResource(android.R.drawable.btn_star_big_off);
                    ToastUtil.showCustomToast(this, "Removed from wishlist");
                });
            }
        }).start();
    }

    private void updateWishlistIcon() {
        SharedPreferences pref = getSharedPreferences("USER_INFO", MODE_PRIVATE);
        int userId = pref.getInt("user_id", -1);
        if (userId != -1) {
            new Thread(() -> {
                Wishlist item = AppDatabase.getInstance(this).shopDao().getWishlistItem(userId, productId);
                runOnUiThread(() -> {
                    if (item != null) {
                        btnWishlistTop.setImageResource(android.R.drawable.btn_star_big_on);
                    } else {
                        btnWishlistTop.setImageResource(android.R.drawable.btn_star_big_off);
                    }
                });
            }).start();
        }
    }

    private void addToCart() {
        SharedPreferences pref = getSharedPreferences("USER_INFO", MODE_PRIVATE);
        int userId = pref.getInt("user_id", -1);

        if (userId == -1) {
            ToastUtil.showCustomToast(this, "Please sign in");
            return;
        }

        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            Order cart = db.shopDao().getCurrentCart(userId);

            if (cart == null) {
                cart = new Order();
                cart.user_id = userId;
                cart.status = 0; 
                cart.total_amount = 0;
                db.shopDao().insertOrder(cart);
                cart = db.shopDao().getCurrentCart(userId);
            }

            List<OrderDetail> details = db.shopDao().getOrderDetails(cart.order_id);
            OrderDetail existingDetail = null;
            for (OrderDetail detail : details) {
                if (detail.product_id == productId) {
                    existingDetail = detail;
                    break;
                }
            }

            if (existingDetail != null) {
                existingDetail.quantity += 1;
                db.shopDao().updateOrderDetail(existingDetail);
            } else {
                OrderDetail detail = new OrderDetail();
                detail.order_id = cart.order_id;
                detail.product_id = productId;
                detail.quantity = 1;
                detail.price = currentProduct.getPrice();
                db.shopDao().insertOrderDetail(detail);
            }

            runOnUiThread(() -> ToastUtil.showCustomToast(this, "Added to cart successfully!"));
        }).start();
    }
}
