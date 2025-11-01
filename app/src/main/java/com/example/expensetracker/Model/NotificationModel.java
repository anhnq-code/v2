package com.example.expensetracker.Model;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NotificationModel {
    private int id;
    private int userId;
    private String title;
    private String message;
    private long amount;
    private long remainingBalance;
    private String categoryName;
    private String description;
    private String date;
    private long timestamp;
    private boolean isRead;

    public NotificationModel() {
        this.timestamp = System.currentTimeMillis();
        this.isRead = false;
    }

    public NotificationModel(int userId, String title, String message, long amount, 
                            long remainingBalance, String categoryName, String description, String date) {
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.amount = amount;
        this.remainingBalance = remainingBalance;
        this.categoryName = categoryName;
        this.description = description;
        this.date = date;
        this.timestamp = System.currentTimeMillis();
        this.isRead = false;
    }

    // Getters
    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public long getAmount() {
        return amount;
    }

    public long getRemainingBalance() {
        return remainingBalance;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getDescription() {
        return description;
    }

    public String getDate() {
        return date;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public boolean isRead() {
        return isRead;
    }

    public String getFormattedDate() {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date dateObj = inputFormat.parse(date);
            return outputFormat.format(dateObj);
        } catch (Exception e) {
            return date;
        }
    }

    public String getFormattedTime() {
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        return timeFormat.format(new Date(timestamp));
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setAmount(long amount) {
        this.amount = amount;
    }

    public void setRemainingBalance(long remainingBalance) {
        this.remainingBalance = remainingBalance;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public void setRead(boolean read) {
        isRead = read;
    }
}

