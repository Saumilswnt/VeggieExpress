package com.example.veggieexpress.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "purchase_stats")
public class PurchaseStatsEntity {
    @PrimaryKey(autoGenerate = true)
    private int statId;
    private long date;
    private int customerCount;

    // Getters and setters
    public int getStatId() { return statId; }
    public void setStatId(int statId) { this.statId = statId; }
    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }
    public int getCustomerCount() { return customerCount; }
    public void setCustomerCount(int customerCount) { this.customerCount = customerCount; }
}
