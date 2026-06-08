package com.cricket.scorer.models;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String email;
    public String phoneNumber;
    public String password;       // Stores HASHED password (never plaintext)
    public String passwordSalt;   // Random salt for password hashing
    public String name;
    public String profileImage;
    public String loginMethod; // email, phone, social
    public String socialProvider; // google, facebook, etc
    public long createdAt;
    public long lastLogin;
    public boolean isAdmin;
    public String token; // Authentication token

    public User() {
    }

    @Ignore
    public User(String email, String phoneNumber, String name) {
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.name = name;
        this.createdAt = System.currentTimeMillis();
    }
}
