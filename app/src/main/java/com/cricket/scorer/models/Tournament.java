package com.cricket.scorer.models;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "tournaments")
public class Tournament {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    public String description;
    public String image;
    public String status; // Upcoming, Ongoing, Completed
    public long startDate;
    public long endDate;
    public int totalTeams;
    public String format; // League, Knockout, Group
    public long createdAt;

    public Tournament() {
    }

    @Ignore
    public Tournament(String name, String description) {
        this.name = name;
        this.description = description;
        this.status = "Upcoming";
        this.createdAt = System.currentTimeMillis();
    }
}
