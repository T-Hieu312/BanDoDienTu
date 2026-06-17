package com.example.bandodientu.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.bandodientu.model.Category;
import com.example.bandodientu.model.Order;
import com.example.bandodientu.model.OrderDetail;
import com.example.bandodientu.model.Product;
import com.example.bandodientu.model.User;
import com.example.bandodientu.model.Notification;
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

    @androidx.room.Update
    void updateProduct(Product product);

    @androidx.room.Delete
    void deleteProduct(Product product);

    @Insert
    void insertProducts(List<Product> products);

    @Query("SELECT * FROM Categories")
    List<Category> getAllCategories();

    @Insert
    void insertCategories(List<Category> categories);

    @Query("SELECT * FROM Products")
    List<Product> getAllProducts();

    // === CHỨC NĂNG KHÁCH HÀNG & TÀI KHOẢN ===
    @Query("SELECT * FROM Users")
    List<User> getAllUsers(); // Quản lý khách hàng (Cho Admin)

    @Query("SELECT * FROM Users WHERE email = :email AND password = :password LIMIT 1")
    User login(String email, String password);

    @Query("SELECT * FROM Users WHERE email = :email LIMIT 1")
    User getUserByEmail(String email);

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

    @Query("SELECT * FROM OrderDetails WHERE order_id = :orderId")
    List<OrderDetail> getOrderDetails(int orderId);

    @androidx.room.Update
    void updateOrderDetail(OrderDetail detail);

    @androidx.room.Delete
    void deleteOrderDetail(OrderDetail detail);

    @androidx.room.Update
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

    // === NOTIFICATIONS ===
    @Query("SELECT * FROM Notifications WHERE user_id = :userId OR user_id = 0 ORDER BY notification_id DESC")
    List<Notification> getNotifications(int userId);

    @Query("SELECT COUNT(*) FROM Notifications WHERE (user_id = :userId OR user_id = 0) AND is_read = 0")
    int getUnreadCount(int userId);

    @Query("SELECT COUNT(*) FROM Notifications WHERE user_id = 0")
    int getGlobalNotifCount();

    @Insert
    void insertNotification(Notification notification);

    @Query("UPDATE Notifications SET is_read = 1 WHERE user_id = :userId OR user_id = 0")
    void markAllRead(int userId);

    @Query("UPDATE Notifications SET is_read = 1 WHERE notification_id = :id")
    void markNotifRead(int id);

    @Query("SELECT COUNT(*) FROM Orders WHERE status = :status")
    int getAdminOrderCountByStatus(int status);

    @Query("SELECT COUNT(*) FROM Orders WHERE status >= 1")
    int getAdminTotalPaidOrders();

    @Query("SELECT * FROM Orders WHERE status = :status ORDER BY order_id DESC")
    List<Order> getAdminOrdersByStatus(int status);
}