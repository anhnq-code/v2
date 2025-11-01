package com.example.expensetracker.Model;

public class ChitieuModel {
    private int id;
    private int UserID;
    private String name;
    private String tenchitieu;
    private long sotien;
    private String mota;
    private String ngaytao;
    private String ngayketthuc;

    public ChitieuModel() {
    }
    // Constructor đầy đủ
    public ChitieuModel(int id,int UserID,String name, String tenchitieu, long sotien, String mota, String ngaytao, String ngayketthuc) {
        this.id = id;
        this.UserID = UserID;
        this.name = name;
        this.tenchitieu = tenchitieu;
        this.sotien = sotien;
        this.mota = mota;
        this.ngaytao = ngaytao;
        this.ngayketthuc = ngayketthuc;
    }

    // --- Getters ---

    public int getId() {
        return id;
    }

    public int getUserID() {
        return UserID;
    }

    public String getName() {
        return name;
    }

    public String getTenchitieu() {
        return tenchitieu;
    }

    public long getSotien() {
        return sotien;
    }

    public String getMota() {
        return mota;
    }

    // --- SET ---
    public void setid(int id) {
        this.id = id;
    }
    public void setUserID(int userID) {
        this.UserID = userID;
    }
    public void setTenchitieu(String tenchitieu) {
        this.tenchitieu = tenchitieu;
    }

    public void setSotien(long sotien) {
        this.sotien = sotien;
    }

    public void setMota(String mota) {
        this.mota = mota;
    }

    public void setNgaytao(String ngaytao) {
        this.ngaytao = ngaytao;
    }

    public void setNgayketthuc(String ngayketthuc) {
        this.ngayketthuc = ngayketthuc;
    }

    public String getNgaytao() {
        return ngaytao;
    }

    public String getNgayketthuc() {
        return ngayketthuc;
    }

    public void setName(String name) {
        this.name = name;
    }
}