package com.example.bandodientu.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.bandodientu.model.Order;
import com.example.bandodientu.model.OrderDetail;
import com.example.bandodientu.model.Product;
import com.example.bandodientu.model.User;

import java.util.List;

@Dao
public interface ShopDao {
    // === CHỨC NĂNG SẢN PHẨM & TÌM KIẾM ===
    @Query("SELECT * FROM Products WHERE name LIKE '%' || :keyword || '%'")
    List<Product> searchProducts(String keyword);

    @Query("SELECT * FROM Products WHERE category_id = :catId")
    List<Product> getProductsByCategory(int catId);

    @Insert
    void insertProduct(Product product);

    // === CHỨC NĂNG KHÁCH HÀNG & TÀI KHOẢN ===
    @Query("SELECT * FROM Users")
    List<User> getAllUsers(); // Quản lý khách hàng (Cho Admin)

    @Insert
    void insertUser(User user);

    // === CHỨC NĂNG GIỎ HÀNG ===
    // Lấy giỏ hàng hiện tại của user (status = 0)
    @Query("SELECT * FROM Orders WHERE user_id = :userId AND status = 0 LIMIT 1")
    Order getCurrentCart(int userId);

    @Insert
    void insertOrder(Order order);

    @Insert
    void insertOrderDetail(OrderDetail detail);
}