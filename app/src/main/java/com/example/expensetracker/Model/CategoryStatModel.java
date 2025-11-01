package com.example.expensetracker.Model;

public class CategoryStatModel {
    private int categoryId;
    private String categoryName;
    private long totalAmount;
    private float percentage;
    private int expenseCount;
    private int color;

    public CategoryStatModel() {
    }

    public CategoryStatModel(int categoryId, String categoryName, long totalAmount, float percentage, int expenseCount) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.totalAmount = totalAmount;
        this.percentage = percentage;
        this.expenseCount = expenseCount;
    }

    // Getters
    public int getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public long getTotalAmount() {
        return totalAmount;
    }

    public float getPercentage() {
        return percentage;
    }

    public int getExpenseCount() {
        return expenseCount;
    }

    public int getColor() {
        return color;
    }

    // Setters
    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public void setTotalAmount(long totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void setPercentage(float percentage) {
        this.percentage = percentage;
    }

    public void setExpenseCount(int expenseCount) {
        this.expenseCount = expenseCount;
    }

    public void setColor(int color) {
        this.color = color;
    }
}

