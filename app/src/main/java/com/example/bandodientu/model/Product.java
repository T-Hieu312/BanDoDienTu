package com.example.bandodientu.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "Products") // Thêm dòng này để biến Class thành Bảng
public class Product {
    @PrimaryKey(autoGenerate = true) // Cần có khóa chính để quản lý sản phẩm
    private int product_id;

    private int category_id; // Thêm cái này để sau này ông làm chức năng Lọc theo danh mục
    private String name;
    private int price;
    private String image; // Lưu tên ảnh hoặc đường dẫn ảnh
    private String description; // Thêm mô tả cho đồ điện tử nó chi tiết

    // Constructor (Giữ lại cái cũ của ông và thêm các trường mới)
    public Product(int category_id, String name, int price, String image, String description) {
        this.category_id = category_id;
        this.name = name;
        this.price = price;
        this.image = image;
        this.description = description;
    }

    // Các hàm Getter/Setter (Quan trọng để Room có thể đọc/ghi dữ liệu)
    public int getProduct_id() { return product_id; }
    public void setProduct_id(int product_id) { this.product_id = product_id; }

    public int getCategory_id() { return category_id; }
    public void setCategory_id(int category_id) { this.category_id = category_id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}