package com.example.veggieexpress.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "split_bills")
public class SplitBillEntity {
    @PrimaryKey(autoGenerate = true)
    private int splitId;
    private int orderId;
    private double totalAmount;
    private int memberCount;
    private double perPersonAmount;

    // Getters and setters
    public int getSplitId() { return splitId; }
    public void setSplitId(int splitId) { this.splitId = splitId; }
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public int getMemberCount() { return memberCount; }
    public void setMemberCount(int memberCount) { this.memberCount = memberCount; }
    public double getPerPersonAmount() { return perPersonAmount; }
    public void setPerPersonAmount(double perPersonAmount) { this.perPersonAmount = perPersonAmount; }
}
