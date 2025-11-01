package com.example.expensetracker.Model;

public class AuthenModel {

    // Các trường dữ liệu
    private int id;
    private String HoTen;
    private String email;
    private String password;

    // --- BẮT BUỘC CÓ CẢ 2 CONSTRUCTOR NÀY ---

    // Constructor 1: Dùng cho ĐĂNG KÝ (file RegisterActivity đang cần)
    public AuthenModel(String hoTen, String email, String password) {
        this.HoTen = hoTen;
        this.email = email;
        this.password = password;
    }

    // Constructor 2: Dùng để LẤY THÔNG TIN (file DatabaseHelper đang cần)
    public AuthenModel(int id, String hoTen) {
        this.id = id;
        this.HoTen = hoTen;
    }

    // Constructor 3: Dùng để LẤY THÔNG TIN ĐẦY ĐỦ (id, tên, email)
    public AuthenModel(int id, String hoTen, String email) {
        this.id = id;
        this.HoTen = hoTen;
        this.email = email;
    }

    // --- Các hàm Getters ---

    public int getId() {
        return id;
    }

    public String getPassword() {
        return password;
    }

    public String getEmail() {
        return email;
    }

    public String getHoTen() {
        return HoTen;
    }
}