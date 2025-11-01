package com.example.expensetracker.Feature.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
// import android.widget.LinearLayout; // Không dùng LinearLayout nữa
import androidx.appcompat.app.AppCompatActivity;

// Import class của MaterialCardView
import com.example.expensetracker.Feature.Activity.ChiTieu.LoadChiTieuActivity;
import com.example.expensetracker.Feature.Activity.LoaiChiTieu.LoadLoaiChitieuActivity;
import com.example.expensetracker.Feature.Activity.KhoanChiTieu.ThemKhoanChiTieuActivity;
import com.example.expensetracker.Feature.Activity.KhoanChiTieu.DanhSachKhoanChiTieuActivity;
import com.example.expensetracker.TrangChuActivity;
import com.example.expensetracker.System.Loaichitieu.TaoLoaiChiTieuActivity;
import com.google.android.material.card.MaterialCardView;

import com.example.expensetracker.R;
import com.example.expensetracker.System.ChiTieuThang.TaochitieuActivity;

public class ChucNangActivity extends AppCompatActivity {
    private MaterialCardView btnThemHanMucCT, btnThemDanhMucCT, btnSuaDanhMucCT, btnSuachitieu,btnThemKhoanChiTieu, btnSuaKhoanChiTieu, btnCategoryStatistics, btnCalendarExpense, btnAdvancedFilter;


    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(com.example.expensetracker.utils.LanguageHelper.wrapContext(base));
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        com.example.expensetracker.utils.ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chon_chuc_nang);

        btnThemHanMucCT = findViewById(R.id.btnThemHanMuc);
        btnThemHanMucCT.setOnClickListener(v -> {
            Intent intent = new Intent(this, TaochitieuActivity.class);
            startActivity(intent);
        });
        btnSuaDanhMucCT = findViewById(R.id.btnSuaHanMuc);
        btnSuaDanhMucCT.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoadChiTieuActivity.class);
            startActivity(intent);
        });

        btnThemDanhMucCT = findViewById(R.id.btnThemloaichitieu);
        btnThemDanhMucCT.setOnClickListener(v -> {
            Intent intent = new Intent(this, TaoLoaiChiTieuActivity.class);
            startActivity(intent);
        });
        btnSuachitieu = findViewById(R.id.btnSuachitieu);
        btnSuachitieu.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoadLoaiChitieuActivity.class);
            startActivity(intent);
        });

        // Thêm khoản chi tiêu
        btnThemKhoanChiTieu = findViewById(R.id.btnKhoanchitieu);
        btnThemKhoanChiTieu.setOnClickListener(v -> {
            Intent intent = new Intent(this, ThemKhoanChiTieuActivity.class);
            startActivity(intent);
        });

        // Sửa khoản chi tiêu
        btnSuaKhoanChiTieu = findViewById(R.id.btnSuakhoanchitieu);
        btnSuaKhoanChiTieu.setOnClickListener(v -> {
            Intent intent = new Intent(this, DanhSachKhoanChiTieuActivity.class);
            startActivity(intent);
        });

        // Thống kê theo danh mục
        btnCategoryStatistics = findViewById(R.id.btnCategoryStatistics);
        btnCategoryStatistics.setOnClickListener(v -> {
            Intent intent = new Intent(this, CategoryStatisticsActivity.class);
            startActivity(intent);
        });

        // Lịch chi tiêu
        btnCalendarExpense = findViewById(R.id.btnCalendarExpense);
        btnCalendarExpense.setOnClickListener(v -> {
            Intent intent = new Intent(this, CalendarExpenseActivity.class);
            startActivity(intent);
        });

        // Lọc và sắp xếp nâng cao
        btnAdvancedFilter = findViewById(R.id.btnAdvancedFilter);
        btnAdvancedFilter.setOnClickListener(v -> {
            Intent intent = new Intent(this, AdvancedFilterActivity.class);
            startActivity(intent);
        });

        setupBottomNavigation();
    }

    private void setupBottomNavigation() {
        LinearLayout navHome = findViewById(R.id.nav_home);
        LinearLayout navReport = findViewById(R.id.nav_report);
        LinearLayout navProfile = findViewById(R.id.nav_profile);
        LinearLayout navSettings = findViewById(R.id.nav_settings);

        if (navHome != null) {
            navHome.setOnClickListener(v -> {
                Intent intent = new Intent(this, TrangChuActivity.class);
                startActivity(intent);
                finish();
            });
        }

        if (navReport != null) {
            navReport.setOnClickListener(v -> {
                // Đã ở Chức năng (Report), không làm gì
            });
        }

        if (navProfile != null) {
            navProfile.setOnClickListener(v -> {
                Intent intent = new Intent(this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }

        if (navSettings != null) {
            navSettings.setOnClickListener(v -> {
                Intent intent = new Intent(this, SettingsActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }
}