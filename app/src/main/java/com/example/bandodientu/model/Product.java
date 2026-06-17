package com.example.bandodientu.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "Products")
public class Product {
    @PrimaryKey(autoGenerate = true)
    private int product_id;
    private int category_id;
    
    private String name;        // Tiếng Việt
    private String nameEn;      // Tiếng Anh (Tùy chọn)
    private String description; // Tiếng Việt
    private String descriptionEn; // Tiếng Anh (Tùy chọn)
    
    private int price;
    private String image;
    private int stock;

    public Product(int category_id, String name, int price, String image, String description) {
        this.category_id = category_id;
        this.name = name;
        this.price = price;
        this.image = image;
        this.description = description;
        this.stock = 100;
    }

    // Getters and Setters
    public int getProduct_id() { return product_id; }
    public void setProduct_id(int product_id) { this.product_id = product_id; }

    public int getCategory_id() { return category_id; }
    public void setCategory_id(int category_id) { this.category_id = category_id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDescriptionEn() { return descriptionEn; }
    public void setDescriptionEn(String descriptionEn) { this.descriptionEn = descriptionEn; }

    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
}
