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

// exportSchema = false để mất cảnh báo vàng
@Database(entities = {User.class, Category.class, Product.class, Order.class, OrderDetail.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;
    public abstract ShopDao shopDao();

    // Hàm này giúp lấy database ở bất cứ đâu trong app mà không bị tạo mới lãng phí
    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "electronic_shop_db")
                    .fallbackToDestructiveMigration() // Tự động xóa/tạo lại nếu ông đổi cấu trúc bảng
                    .allowMainThreadQueries() // Cho phép chạy thử trên luồng chính để test nhanh
                    .build();
        }
        return instance;
    }
}