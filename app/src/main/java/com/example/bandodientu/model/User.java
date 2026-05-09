package com.example.bandodientu.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "Users")
public class User {
    @PrimaryKey(autoGenerate = true)
    public int user_id;
    public String full_name;
    public String email;
    public String password;
    public String phone;
    public String address;
    public int role; // 0: Khách hàng, 1: Admin
}

