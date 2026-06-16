package com.example.bandodientu.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.example.bandodientu.model.Category;
import com.example.bandodientu.model.Order;
import com.example.bandodientu.model.OrderDetail;
import com.example.bandodientu.model.Product;
import com.example.bandodientu.model.User;
import com.example.bandodientu.model.Wishlist;
import java.util.ArrayList;
import java.util.List;

@Database(entities = {User.class, Category.class, Product.class, Order.class, OrderDetail.class, Wishlist.class}, version = 12, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;
    public abstract ShopDao shopDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "electronic_shop_db")
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries()
                    .build();
            instance.seedData();
        }
        return instance;
    }

    private void seedData() {
        if (shopDao().getAllCategories().isEmpty()) {
            List<Category> categories = new ArrayList<>();
            String[] names = {"Điện lạnh", "Điện tử", "Gia dụng", "Điện thoại", "Phụ kiện"};
            String[] images = {
                "https://png.pngtree.com/png-vector/20250725/ourlarge/pngtree-silver-premium-refrigerator-freezer-cutout-image-png-image_16862300.webp",
                "https://png.pngtree.com/png-clipart/20250416/original/pngtree-ultra-hd-smart-tv-with-scenic-landscape-display-png-image_20692832.png",
                "https://png.pngtree.com/png-clipart/20250308/original/pngtree-modern-stainless-steel-electric-oven-with-open-door-png-image_20600391.png",
                "https://png.pngtree.com/png-clipart/20240321/original/pngtree-smart-phone-mockup-png-png-image_14640632.png",
                "https://cdn-icons-png.flaticon.com/512/570/570223.png"
            };

            for (int i = 0; i < names.length; i++) {
                Category c = new Category();
                c.name = names[i];
                c.image = images[i];
                shopDao().insertCategory(c);
            }

            User admin = new User();
            admin.full_name = "Admin Manager";
            admin.email = "admin@gmail.com";
            admin.password = "admin123";
            admin.role = 1;
            shopDao().insertUser(admin);

            // Seed Products with discount (percentage)
            List<Product> products = new ArrayList<>();
            products.add(new Product(1, "Tủ Lạnh Panasonic 540L", 30999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_28210/tu-lanh-panasonic-inverter-540-lit-nryw590yhhv-main--553.png", "Tủ lạnh cao cấp", 20, 10)); // 10% discount
            products.add(new Product(2, "Smart Tivi Sony 4K 55 Inch", 17990000, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_34471/sony-bravia-3-led-4k-55-inch-k55s30-main--407_450.png.webp", "Hình ảnh sắc nét", 10, 0)); // No discount
            products.add(new Product(4, "iPhone 16 128GB", 21999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_35137/iphone-16-128gb-main-35137.png", "Siêu phẩm Apple", 15, 5)); // 5% discount
            
            shopDao().insertProducts(products);
        }
    }
}