package com.example.bandodientu.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "Wishlist")
public class Wishlist {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int userId;
    public int productId;
}