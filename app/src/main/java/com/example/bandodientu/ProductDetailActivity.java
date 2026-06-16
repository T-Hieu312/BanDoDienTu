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

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Order;
import com.example.bandodientu.model.OrderDetail;
import com.example.bandodientu.model.Product;
import com.example.bandodientu.model.Wishlist;

import java.util.List;

import com.example.bandodientu.util.ProductPriceUtil;
import com.example.bandodientu.util.ToastUtil;

public class ProductDetailActivity extends AppCompatActivity {

    private ImageView imgProduct;
    private TextView txtName, txtPrice, txtDesc, txtOldPrice, txtSubtotal, txtDiscountPercent;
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
        currentProduct = AppDatabase.getInstance(this).shopDao().getProductById(productId);

        if (currentProduct != null) {
            displayProductDetails();
            updateWishlistIcon();
        }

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

        btnAddToCart = findViewById(R.id.btnAddToCart);
        btnBuyNow = findViewById(R.id.btnBuyNow);

        btnBack = findViewById(R.id.btnBack);
        btnShare = findViewById(R.id.btnShare);
        btnWishlistTop = findViewById(R.id.btnWishlistTop);
        btnCartTop = findViewById(R.id.btnCartTop);
        
        // Cập nhật biểu tượng giỏ hàng cho đúng
        if (btnCartTop != null) {
            btnCartTop.setImageResource(android.R.drawable.ic_menu_view); // Icon xem giỏ hàng
        }
    }

    private void displayProductDetails() {
        txtName.setText(currentProduct.getName());
        txtDesc.setText(currentProduct.getDescription());
        
        // Fixed: Pass currentProduct object instead of individual fields
        ProductPriceUtil.PriceInfo priceInfo = ProductPriceUtil.getPriceInfo(currentProduct);

        txtPrice.setText(priceInfo.formattedCurrentPrice);
        txtSubtotal.setText("Tạm tính: " + priceInfo.formattedCurrentPrice);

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
            intent.putExtra(Intent.EXTRA_TEXT, "Xem sản phẩm này: " + currentProduct.getName());
            startActivity(Intent.createChooser(intent, "Chia sẻ sản phẩm"));
        });

        btnAddToCart.setOnClickListener(v -> addToCart());
        
        btnBuyNow.setOnClickListener(v -> {
            Intent intent = new Intent(this, CheckoutActivity.class);
            intent.putExtra("direct_product_id", productId);
            startActivity(intent);
        });

        btnWishlistTop.setOnClickListener(v -> toggleWishlist());

        btnCartTop.setOnClickListener(v -> {
            // Quay về MainActivity và mở tab giỏ hàng
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            intent.putExtra("open_cart", true);
            startActivity(intent);
            finish();
        });
    }

    private void toggleWishlist() {
        SharedPreferences pref = getSharedPreferences("USER_INFO", MODE_PRIVATE);
        int userId = pref.getInt("user_id", -1);

        if (userId == -1) {
            ToastUtil.showCustomToast(this, "Vui lòng đăng nhập");
            return;
        }

        AppDatabase db = AppDatabase.getInstance(this);
        Wishlist item = db.shopDao().getWishlistItem(userId, productId);

        if (item == null) {
            Wishlist newItem = new Wishlist();
            newItem.userId = userId;
            newItem.productId = productId;
            db.shopDao().insertWishlist(newItem);
            btnWishlistTop.setImageResource(android.R.drawable.btn_star_big_on);
            ToastUtil.showCustomToast(this, "Đã thêm vào yêu thích");
        } else {
            db.shopDao().deleteWishlist(userId, productId);
            btnWishlistTop.setImageResource(android.R.drawable.btn_star_big_off);
            ToastUtil.showCustomToast(this, "Đã xóa khỏi yêu thích");
        }
    }

    private void updateWishlistIcon() {
        SharedPreferences pref = getSharedPreferences("USER_INFO", MODE_PRIVATE);
        int userId = pref.getInt("user_id", -1);
        if (userId != -1) {
            Wishlist item = AppDatabase.getInstance(this).shopDao().getWishlistItem(userId, productId);
            if (item != null) {
                btnWishlistTop.setImageResource(android.R.drawable.btn_star_big_on);
            } else {
                btnWishlistTop.setImageResource(android.R.drawable.btn_star_big_off);
            }
        }
    }

    private void addToCart() {
        SharedPreferences pref = getSharedPreferences("USER_INFO", MODE_PRIVATE);
        int userId = pref.getInt("user_id", -1);

        if (userId == -1) {
            ToastUtil.showCustomToast(this, "Vui lòng đăng nhập");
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

            runOnUiThread(() -> ToastUtil.showCustomToast(this, "Đã thêm vào giỏ hàng!"));
        }).start();
    }
}
