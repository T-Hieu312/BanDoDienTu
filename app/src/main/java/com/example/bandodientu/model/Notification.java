package com.example.bandodientu.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "Notifications")
public class Notification {
    @PrimaryKey(autoGenerate = true)
    public int notification_id;
    public int user_id;       // 0 = broadcast (all users), >0 = specific user
    public String type;       // ORDER_CONFIRMED | PROMO_FLASH_SALE | PROMO_NEW_ARRIVAL | SYSTEM_WELCOME
    public String extra_data; // e.g. order ID for ORDER_CONFIRMED
    public String timestamp;
    @ColumnInfo(defaultValue = "0")
    public int is_read;       // 0 = unread, 1 = read
}
