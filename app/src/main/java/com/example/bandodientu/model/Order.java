package com.example.bandodientu.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "Orders")
public class Order {
    @PrimaryKey(autoGenerate = true)
    public int order_id;
    public int user_id;
    public int status; // 0: Giỏ hàng, 1: Đang giao, 2: Hoàn thành
    public double total_amount;
    public String created_at;
}
