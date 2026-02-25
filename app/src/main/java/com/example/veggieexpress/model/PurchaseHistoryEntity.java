package com.example.veggieexpress.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "purchase_history")
public class PurchaseHistoryEntity {
    @PrimaryKey(autoGenerate = true)
    private int historyId;
    private String username;
    private int orderId;
    private long date;
    private double totalAmount;
    private String paymentMode;

    // Getters and setters
    public int getHistoryId() { return historyId; }
    public void setHistoryId(int historyId) { this.historyId = historyId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }
}
