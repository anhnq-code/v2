package com.example.expensetracker.Feature.Activity;

import java.util.ArrayList;

public class FilterModel {
    private Long minAmount;
    private Long maxAmount;
    private ArrayList<Integer> categoryIds;
    private String startDate;
    private String endDate;
    private String searchQuery;
    private String sortBy; // "date", "amount", "category"
    private String sortOrder; // "asc", "desc"

    public FilterModel() {
        this.categoryIds = new ArrayList<>();
        this.sortBy = "date";
        this.sortOrder = "desc";
    }

    // Getters
    public Long getMinAmount() {
        return minAmount;
    }

    public Long getMaxAmount() {
        return maxAmount;
    }

    public ArrayList<Integer> getCategoryIds() {
        return categoryIds;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public String getSearchQuery() {
        return searchQuery;
    }

    public String getSortBy() {
        return sortBy;
    }

    public String getSortOrder() {
        return sortOrder;
    }

    // Setters
    public void setMinAmount(Long minAmount) {
        this.minAmount = minAmount;
    }

    public void setMaxAmount(Long maxAmount) {
        this.maxAmount = maxAmount;
    }

    public void setCategoryIds(ArrayList<Integer> categoryIds) {
        this.categoryIds = categoryIds;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public void setSearchQuery(String searchQuery) {
        this.searchQuery = searchQuery;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public void setSortOrder(String sortOrder) {
        this.sortOrder = sortOrder;
    }

    public boolean hasFilters() {
        return (minAmount != null) ||
               (maxAmount != null) ||
               (categoryIds != null && !categoryIds.isEmpty()) ||
               (startDate != null && !startDate.isEmpty()) ||
               (endDate != null && !endDate.isEmpty()) ||
               (searchQuery != null && !searchQuery.isEmpty());
    }

    public void reset() {
        minAmount = null;
        maxAmount = null;
        categoryIds.clear();
        startDate = null;
        endDate = null;
        searchQuery = null;
        sortBy = "date";
        sortOrder = "desc";
    }
}

