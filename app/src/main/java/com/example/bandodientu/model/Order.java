package com.example.bandodientu.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "Orders")
public class Order {
    @PrimaryKey(autoGenerate = true)
    public int order_id;
    public int user_id;
    public int status; // 0: Giỏ hàng, 1: Chờ xác nhận, 2: Chờ lấy hàng, 3: Đang giao, 4: Đã giao, -1: Đã hủy
    public double total_amount;
    public String created_at;

    public String receiver_name;
    public String receiver_phone;
    public String receiver_address;
    public String note;
}
