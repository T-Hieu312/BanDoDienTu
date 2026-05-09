package com.example.bandodientu.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "OrderDetails")
public class OrderDetail {
    @PrimaryKey(autoGenerate = true)
    public int detail_id;
    public int order_id;
    public int product_id;
    public int quantity;
    public double price; // Giá tại thời điểm mua
}
