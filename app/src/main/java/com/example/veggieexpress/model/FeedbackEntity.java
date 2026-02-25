package com.example.veggieexpress.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "feedback")
public class FeedbackEntity {
    @PrimaryKey(autoGenerate = true)
    private int feedbackId;
    private String username;
    private float rating;
    private String message;
    private long date;

    // Getters and setters
    public int getFeedbackId() { return feedbackId; }
    public void setFeedbackId(int feedbackId) { this.feedbackId = feedbackId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }
}
