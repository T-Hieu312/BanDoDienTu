package com.example.bandodientu.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "Categories")
public class Category {
    @PrimaryKey(autoGenerate = true)
    public int category_id;
    public String name; // Điện lạnh, Điện tử, Gia dụng...
}

