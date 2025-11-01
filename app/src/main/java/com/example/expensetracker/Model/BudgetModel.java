package com.example.expensetracker.Model;

public class BudgetModel {
    private int id;
    private int userId;
    private Integer categoryId; // nullable - null means total budget
    private String categoryName;
    private long budgetAmount;
    private String periodType; // "month", "week", "year"
    private String startDate;
    private String endDate;
    private boolean isActive;
    private int alertPercentage; // Alert when spending reaches this percentage
    private String createdAt;
    
    // Calculated fields
    private long spentAmount;
    private long remainingAmount;
    private float percentageUsed;

    public BudgetModel() {
        this.isActive = true;
        this.alertPercentage = 80;
    }

    public BudgetModel(int userId, Integer categoryId, long budgetAmount, String periodType, 
                      String startDate, String endDate, boolean isActive, int alertPercentage) {
        this.userId = userId;
        this.categoryId = categoryId;
        this.budgetAmount = budgetAmount;
        this.periodType = periodType;
        this.startDate = startDate;
        this.endDate = endDate;
        this.isActive = isActive;
        this.alertPercentage = alertPercentage;
    }

    // Getters
    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public long getBudgetAmount() {
        return budgetAmount;
    }

    public String getPeriodType() {
        return periodType;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public boolean isActive() {
        return isActive;
    }

    public int getAlertPercentage() {
        return alertPercentage;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public long getSpentAmount() {
        return spentAmount;
    }

    public long getRemainingAmount() {
        return remainingAmount;
    }

    public float getPercentageUsed() {
        return percentageUsed;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public void setBudgetAmount(long budgetAmount) {
        this.budgetAmount = budgetAmount;
        calculateFields();
    }

    public void setPeriodType(String periodType) {
        this.periodType = periodType;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public void setAlertPercentage(int alertPercentage) {
        this.alertPercentage = alertPercentage;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public void setSpentAmount(long spentAmount) {
        this.spentAmount = spentAmount;
        calculateFields();
    }

    private void calculateFields() {
        this.remainingAmount = this.budgetAmount - this.spentAmount;
        if (this.budgetAmount > 0) {
            this.percentageUsed = (float) this.spentAmount / this.budgetAmount * 100f;
        } else {
            this.percentageUsed = 0f;
        }
    }

    public boolean isExceeded() {
        return spentAmount >= budgetAmount;
    }

    public boolean shouldAlert() {
        return percentageUsed >= alertPercentage && !isExceeded();
    }
}

