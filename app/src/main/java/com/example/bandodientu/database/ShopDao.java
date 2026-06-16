package com.example.bandodientu.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.bandodientu.model.Category;
import com.example.bandodientu.model.Order;
import com.example.bandodientu.model.OrderDetail;
import com.example.bandodientu.model.Product;
import com.example.bandodientu.model.User;
import com.example.bandodientu.model.Wishlist;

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

    @Update
    void updateProduct(Product product);

    @Delete
    void deleteProduct(Product product);

    @Insert
    void insertProducts(List<Product> products);

    // === CHỨC NĂNG DANH MỤC ===
    @Query("SELECT * FROM Categories")
    List<Category> getAllCategories();

    @Insert
    void insertCategories(List<Category> categories);

    @Insert
    void insertCategory(Category category);

    @Update
    void updateCategory(Category category);

    @Delete
    void deleteCategory(Category category);

    @Query("SELECT * FROM Products")
    List<Product> getAllProducts();

    // === CHỨC NĂNG KHÁCH HÀNG & TÀI KHOẢN ===
    @Query("SELECT * FROM Users")
    List<User> getAllUsers();

    @Query("SELECT * FROM Users WHERE user_id = :id LIMIT 1")
    User getUserById(int id);

    @Query("SELECT * FROM Users WHERE email = :email AND password = :password LIMIT 1")
    User login(String email, String password);

    @Insert
    void insertUser(User user);

    @Update
    void updateUser(User user);

    @Delete
    void deleteUser(User user);

    // === CHỨC NĂNG GIỎ HÀNG ===
    @Query("SELECT * FROM Orders WHERE user_id = :userId AND status = 0 LIMIT 1")
    Order getCurrentCart(int userId);

    @Insert
    void insertOrder(Order order);

    @Insert
    void insertOrderDetail(OrderDetail detail);

    @Query("SELECT * FROM OrderDetails WHERE order_id = :orderId")
    List<OrderDetail> getOrderDetails(int orderId);

    @Update
    void updateOrderDetail(OrderDetail detail);

    @Delete
    void deleteOrderDetail(OrderDetail detail);

    @Update
    void updateOrder(Order order);

    @Query("SELECT * FROM Orders WHERE user_id = :userId AND status >= 1 ORDER BY order_id DESC")
    List<Order> getAllUserOrders(int userId);

    @Query("SELECT * FROM Orders WHERE status >= 1")
    List<Order> getAllPaidOrders();

    @Query("SELECT * FROM Orders WHERE status = :status ORDER BY order_id DESC")
    List<Order> getOrdersByStatusForAdmin(int status);

    @Query("SELECT * FROM Orders WHERE user_id = :userId AND status = :status ORDER BY order_id DESC")
    List<Order> getUserOrdersByStatus(int userId, int status);

    @Query("SELECT COUNT(*) FROM Orders WHERE user_id = :userId AND status = :status")
    int getOrderCountByStatus(int userId, int status);

    @Query("SELECT * FROM Orders WHERE order_id = :id LIMIT 1")
    Order getOrderById(int id);

    @Query("SELECT * FROM Products WHERE product_id = :id")
    Product getProductById(int id);

    // === CHỨC NĂNG YÊU THÍCH ===
    @Insert
    void insertWishlist(Wishlist wishlist);

    @Query("DELETE FROM Wishlist WHERE userId = :userId AND productId = :productId")
    void deleteWishlist(int userId, int productId);

    @Query("SELECT * FROM Wishlist WHERE userId = :userId AND productId = :productId LIMIT 1")
    Wishlist getWishlistItem(int userId, int productId);

    @Query("SELECT p.* FROM Products p INNER JOIN Wishlist w ON p.product_id = w.productId WHERE w.userId = :userId")
    List<Product> getWishlistProducts(int userId);

    // === THỐNG KÊ (NEW) ===
    @Query("SELECT p.* FROM Products p INNER JOIN OrderDetails od ON p.product_id = od.product_id INNER JOIN Orders o ON od.order_id = o.order_id WHERE o.status = 3 GROUP BY p.product_id ORDER BY SUM(od.quantity) DESC LIMIT 5")
    List<Product> getTopSellingProducts();
}