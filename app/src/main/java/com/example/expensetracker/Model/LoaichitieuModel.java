package com.example.expensetracker.Model;

public class LoaichitieuModel {
    private int id;
    private int UserID;
    private String tenloaichitieu;
    private String motaloaichitieu;

    public LoaichitieuModel() {
    }

    public LoaichitieuModel(int userID, String tenloaichitieu, String motaloaichitieu) {
        this.UserID = userID;
        this.tenloaichitieu = tenloaichitieu;
        this.motaloaichitieu = motaloaichitieu;
    }
    public LoaichitieuModel(int id, int UserID, String tenloaichitieu, String motaloaichitieu) {
        this.id = id;
        this.UserID = UserID;
        this.tenloaichitieu = tenloaichitieu;
        this.motaloaichitieu = motaloaichitieu;
    }

    // --- Getters và Setters ---
    public int getId() {
        return id;
    }
    public int getUserID() {
        return UserID;
    }
    public String getTenloaichitieu() {
        return tenloaichitieu;
    }

    public String getMotaloaichitieu() {
        return motaloaichitieu;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setUserID(int userID) {
        UserID = userID;
    }

    public void setTenloaichitieu(String tenloaichitieu) {
        this.tenloaichitieu = tenloaichitieu;
    }

    public void setMotaloaichitieu(String motaloaichitieu) {
        this.motaloaichitieu = motaloaichitieu;
    }
}