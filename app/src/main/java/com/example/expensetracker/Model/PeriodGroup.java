package com.example.expensetracker.Model;

import java.util.ArrayList;

public class PeriodGroup {
    private String periodKey; // "2024-01-15" (day), "2024-W03" (week), "2024-01" (month), "2024" (year)
    private String periodTitle; // "Thứ 2, 15/01/2024", "Tuần 3 - Tháng 1", "Tháng 1/2024", "Năm 2024"
    private String periodType; // "day", "week", "month", "year"
    private long totalAmount;
    private int itemCount;
    private ArrayList<ExpenseItemModel> expenseItems;
    private boolean isExpanded;

    public PeriodGroup(String periodKey, String periodTitle, String periodType) {
        this.periodKey = periodKey;
        this.periodTitle = periodTitle;
        this.periodType = periodType;
        this.expenseItems = new ArrayList<>();
        this.totalAmount = 0;
        this.itemCount = 0;
        this.isExpanded = false;
    }

    public String getPeriodKey() {
        return periodKey;
    }

    public void setPeriodKey(String periodKey) {
        this.periodKey = periodKey;
    }

    public String getPeriodTitle() {
        return periodTitle;
    }

    public void setPeriodTitle(String periodTitle) {
        this.periodTitle = periodTitle;
    }

    public String getPeriodType() {
        return periodType;
    }

    public void setPeriodType(String periodType) {
        this.periodType = periodType;
    }

    public long getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(long totalAmount) {
        this.totalAmount = totalAmount;
    }

    public int getItemCount() {
        return itemCount;
    }

    public void setItemCount(int itemCount) {
        this.itemCount = itemCount;
    }

    public ArrayList<ExpenseItemModel> getExpenseItems() {
        return expenseItems;
    }

    public void setExpenseItems(ArrayList<ExpenseItemModel> expenseItems) {
        this.expenseItems = expenseItems;
        calculateTotal();
    }

    public void addExpenseItem(ExpenseItemModel item) {
        expenseItems.add(item);
        calculateTotal();
    }

    private void calculateTotal() {
        totalAmount = 0;
        itemCount = expenseItems.size();
        for (ExpenseItemModel item : expenseItems) {
            totalAmount += item.getAmount();
        }
    }

    public boolean isExpanded() {
        return isExpanded;
    }

    public void setExpanded(boolean expanded) {
        isExpanded = expanded;
    }

    public void toggleExpanded() {
        isExpanded = !isExpanded;
    }
}

