package com.example.expensetracker.Feature.Activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.expensetracker.Feature.Activity.LoaiChiTieu.LoadLoaiChitieuActivity;
import com.example.expensetracker.R;
import com.example.expensetracker.TrangChuActivity;
import com.example.expensetracker.Feature.Activity.ChucNangActivity;
import com.example.expensetracker.authen.LoginActivity;
import com.example.expensetracker.authen.QuenMKActivity;
import com.example.expensetracker.db.DatabaseHelper;
//import com.opencsv.CSVWriter; // <-- Thêm import này

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class SettingsActivity extends AppCompatActivity {

    private LinearLayout btnDoiMatKhau, btnDanhMuc, btnSaoLuuDuLieu, btnCloudSync, btnXuatCSV, btnDeletData, btnDangXuat, btnDeleteAccount, btnGenerateSampleData;
    private ImageView btnBack;
    private DatabaseHelper dbHelper;
    private TextView UserName, Email;
    
    // Bottom Navigation
    private LinearLayout navHome, navReport, navProfile, navSettings;

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(com.example.expensetracker.utils.LanguageHelper.wrapContext(base));
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        com.example.expensetracker.utils.ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        dbHelper = new DatabaseHelper(this);
        
        initViews();

        // Bottom Navigation
        navHome = findViewById(R.id.nav_home);
        navReport = findViewById(R.id.nav_report);
        navProfile = findViewById(R.id.nav_profile);
        navSettings = findViewById(R.id.nav_settings);

        btnDoiMatKhau = findViewById(R.id.setting_change_password);
        btnDoiMatKhau.setOnClickListener(v -> {
            Intent intent = new Intent(this, QuenMKActivity.class);
            startActivity(intent);
        });

        // Lấy thông tin session
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        // Lấy Tên người dùng (key: USER_NAME)
        String userName = sharedPreferences.getString("USER_NAME", "");

        int currentUserId = sharedPreferences.getInt("USER_ID", -1);
        String userEmail = sharedPreferences.getString("EMAIL", "");

        UserName = findViewById(R.id.setting_ten_nguoi_dung);
        UserName.setText(userName);

        Email = findViewById(R.id.setting_email_nguoi_dung);
        Email.setText(userEmail);


        btnDanhMuc = findViewById(R.id.setting_manage_categories);
        btnDanhMuc.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoadLoaiChitieuActivity.class);
            startActivity(intent);
        });

        btnBack = findViewById(R.id.button_back);
        btnBack.setOnClickListener(v -> {
            finish();
        });

        // Sao lưu dữ liệu lên drive
        btnSaoLuuDuLieu = findViewById(R.id.setting_backup_data);
        btnSaoLuuDuLieu.setOnClickListener(v -> {
            BackupData();
        });

        // Cloud Sync
        btnCloudSync = findViewById(R.id.setting_cloud_sync);
        btnCloudSync.setOnClickListener(v -> {
            Intent intent = new Intent(this, CloudSyncActivity.class);
            startActivity(intent);
        });

        // Sao lưu CSV
        btnXuatCSV = findViewById(R.id.setting_export_csv);
        btnXuatCSV.setOnClickListener(v -> {
            Toast.makeText(this, getString(R.string.function_developing), Toast.LENGTH_SHORT).show();
        });

        // Tạo dữ liệu mẫu
        btnGenerateSampleData = findViewById(R.id.setting_generate_sample_data);
        btnGenerateSampleData.setOnClickListener(v -> {
            generateSampleData();
        });

        // Xóa dữ liệu
        btnDeletData = findViewById(R.id.setting_delete_all_data);
        btnDeletData.setOnClickListener(v -> {
            showDeleteDataConfirmationDialog();
        });

        // Đăng xuất
        btnDangXuat = findViewById(R.id.setting_logout);
        btnDangXuat.setOnClickListener(v -> {
            Toast.makeText(this, getString(R.string.logging_out), Toast.LENGTH_SHORT).show();
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.clear();
            editor.apply();
            
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // Xóa tài khoản
        btnDeleteAccount = findViewById(R.id.setting_delete_account);
        btnDeleteAccount.setOnClickListener(v -> {
            Toast.makeText(this, getString(R.string.deleting_account), Toast.LENGTH_SHORT).show();
            DeleteAccount();
        });

        setupBottomNavigation();
    }
    
    private void initViews() {
        // Views đã được ánh xạ trong onCreate, method này để tổ chức code
    }

    private void setupBottomNavigation() {
        if (navHome != null) {
            navHome.setOnClickListener(v -> {
                Intent intent = new Intent(this, TrangChuActivity.class);
                startActivity(intent);
                finish();
            });
        }

        if (navReport != null) {
            navReport.setOnClickListener(v -> {
                Intent intent = new Intent(this, ChucNangActivity.class);
                startActivity(intent);
                finish();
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
                // Đã ở Settings, không làm gì
            });
        }
    }

    public void generateSampleData() {
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        int currentUserId = sharedPreferences.getInt("USER_ID", -1);

        if (currentUserId == -1) {
            Toast.makeText(this, getString(R.string.error_user_not_found), Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, getString(R.string.generating_sample_data), Toast.LENGTH_SHORT).show();
        int count = dbHelper.generateSampleExpenseData(currentUserId);
        
        if (count > 0) {
            Toast.makeText(this, getString(R.string.sample_data_created, count), Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, getString(R.string.sample_data_failed), Toast.LENGTH_LONG).show();
        }
    }

    // Hàm hiển thị dialog xác nhận xóa dữ liệu
    private void showDeleteDataConfirmationDialog() {
        new AlertDialog.Builder(this)
            .setTitle("Xác nhận xóa")
            .setMessage("Bạn có chắc chắn muốn xóa tất cả dữ liệu chi tiêu, danh mục, hạn mức và thông báo?\n\nHành động này không thể hoàn tác!")
            .setPositiveButton("Xóa", (dialog, which) -> {
                DeleteData();
            })
            .setNegativeButton("Hủy", null)
            .show();
    }

    // Hàm xóa Data
    public void DeleteData(){
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        int currentUserId = sharedPreferences.getInt("USER_ID", -1);

        if (currentUserId == -1) {
            Toast.makeText(this, "Lỗi: Không tìm thấy user ID", Toast.LENGTH_SHORT).show();
            return;
        }

        dbHelper.deleteUserData(currentUserId);
        Toast.makeText(this, getString(R.string.personal_data_deleted), Toast.LENGTH_SHORT).show();
        
        // Reload trang chủ để refresh data
        Intent intent = new Intent(this, TrangChuActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
    public void DeleteAccount(){
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        int currentUserId = sharedPreferences.getInt("USER_ID", -1);

        dbHelper.deleteUserAccount(currentUserId);
        Toast.makeText(this, getString(R.string.all_data_deleted), Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
    }

    // Hàm sao lưu dữ liệu
    public void BackupData(){
        Toast.makeText(this, "Chức năng đang được phát triển", Toast.LENGTH_SHORT).show();
    }

    // Hàm xuất dữ liệu ra file CSV
    public void ExportCSV() {
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        int currentUserId = -1;

        // Lấy UserID từ SharedPreferences (đây là cách phổ biến)
        // Bạn cần thay "user_prefs" và "USER_ID" bằng tên thực tế bạn dùng khi lưu
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUserId = sharedPreferences.getInt("USER_ID", -1);

        if (currentUserId == -1) {
            Toast.makeText(this, getString(R.string.please_re_login), Toast.LENGTH_LONG).show();
            return;
        }

        Cursor cursor = dbHelper.getAllDataFromTable(currentUserId);

        if (cursor == null || cursor.getCount() == 0) {
            Toast.makeText(this, getString(R.string.no_expense_data_to_export), Toast.LENGTH_SHORT).show();
            if (cursor != null) cursor.close();
            return;
        }

//        // Tạo và ghi file CSV
//        File exportDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
//        if (!exportDir.exists()) {
//            exportDir.mkdirs();
//        }
//
//        File file = new File(exportDir, "DuLieuChiTieu_" + System.currentTimeMillis() + ".csv");
//        try {
//            file.createNewFile();
//            CSVWriter csvWrite = new CSVWriter(new FileWriter(file));
//
//            // Ghi dòng tiêu đề (tên các cột)
//            csvWrite.writeNext(cursor.getColumnNames());
//
//            // Ghi dữ liệu từng dòng
//            while (cursor.moveToNext()) {
//                String[] arrStr = new String[cursor.getColumnCount()];
//                for (int i = 0; i < cursor.getColumnCount(); i++) {
//                    arrStr[i] = cursor.getString(i);
//                }
//                csvWrite.writeNext(arrStr);
//            }
//
//            csvWrite.close();
//            Toast.makeText(this, "Xuất file CSV thành công!\nLưu tại: " + file.getPath(), Toast.LENGTH_LONG).show();
//
//        } catch (IOException e) {
//            Log.e("SettingsActivity_ExportCSV", "Lỗi khi ghi file CSV", e);
//            Toast.makeText(this, "Có lỗi xảy ra khi xuất file.", Toast.LENGTH_SHORT).show();
//        } finally {
//            // Luôn luôn đóng Cursor sau khi sử dụng xong
//            if (cursor != null) {
//                cursor.close();
//            }
//        }
    }
}
