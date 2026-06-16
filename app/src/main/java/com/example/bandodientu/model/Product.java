package com.example.bandodientu.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "Products")
public class Product {
    @PrimaryKey(autoGenerate = true)
    private int product_id;

    private int category_id;
    private String name;
    private int price;
    private String image;
    private String description;
    private int stock; 
    private int discount; // % giảm giá: 0 - 100

    public Product(int category_id, String name, int price, String image, String description, int stock, int discount) {
        this.category_id = category_id;
        this.name = name;
        this.price = price;
        this.image = image;
        this.description = description;
        this.stock = stock;
        this.discount = discount;
    }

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

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public int getDiscount() { return discount; }
    public void setDiscount(int discount) { this.discount = discount; }
}