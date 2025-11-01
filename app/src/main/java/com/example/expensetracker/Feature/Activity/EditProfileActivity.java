package com.example.expensetracker.Feature.Activity;

import android.content.ContentValues;
import android.content.SharedPreferences; // <-- BỔ SUNG
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.expensetracker.db.DatabaseHelper;
import com.example.expensetracker.R;
import com.google.android.material.textfield.TextInputEditText;

public class EditProfileActivity extends AppCompatActivity {

    // Khai báo các View
    private ImageView buttonBack, profileAvatar;
    private TextView buttonSave, buttonChangePhoto;
    private TextInputEditText editFullName, editEmail, editPhone, editLanguage, editTimezone;

    private DatabaseHelper dbHelper;

    // <-- SỬA LỖI: Lấy ID và thông tin từ SharedPreferences
    private int currentUserId; // Sửa từ 'long' sang 'int' để khớp với SettingsActivity
    private SharedPreferences sharedPreferences;

    // Khai báo hằng số cho SharedPreferences (để nhất quán)
    public static final String PREFS_NAME = "UserPrefs";
    public static final String KEY_USER_ID = "USER_ID";
    public static final String KEY_USER_NAME = "USER_NAME";
    public static final String KEY_USER_EMAIL = "EMAIL";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_edit);

        dbHelper = new DatabaseHelper(this);

        // <-- BỔ SUNG: Khởi tạo SharedPreferences và lấy ID người dùng
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        currentUserId = sharedPreferences.getInt(KEY_USER_ID, -1);

        // Nếu không tìm thấy ID -> thoát
        if (currentUserId == -1) {
            showToast("Lỗi: Không tìm thấy thông tin người dùng!");
            finish();
            return;
        }
        // -->

        initViews();
        loadUserProfile();
        setupClickListeners();
    }

    private void initViews() {
        // ... (Giữ nguyên hàm này)
        buttonBack = findViewById(R.id.button_back);
        buttonSave = findViewById(R.id.button_save);
        profileAvatar = findViewById(R.id.profile_avatar);
        buttonChangePhoto = findViewById(R.id.button_change_photo);
        editFullName = findViewById(R.id.edit_full_name);
        editEmail = findViewById(R.id.edit_email);
        editPhone = findViewById(R.id.edit_phone);
        editLanguage = findViewById(R.id.edit_language);
        editTimezone = findViewById(R.id.edit_timezone);
    }

    /**
     * Tải dữ liệu người dùng từ SQLite
     * <-- SỬA LỖI: Tải tất cả các trường
     */
    private void loadUserProfile() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;

        try {
            // Các cột muốn lấy
            String[] projection = {
                    DatabaseHelper.COLUMN_USER_NAME,
                    DatabaseHelper.COLUMN_USER_EMAIL,
                    DatabaseHelper.COLUMN_USER_SDT,
                    // <-- BỔ SUNG: Giả sử DB của bạn có 2 cột này
                    // DatabaseHelper.COLUMN_USER_LANGUAGE,
                    // DatabaseHelper.COLUMN_USER_TIMEZONE
            };

            String selection = DatabaseHelper.COLUMN_USER_ID + " = ?";
            // Sử dụng currentUserId đã lấy từ SharedPreferences
            String[] selectionArgs = { String.valueOf(currentUserId) };

            cursor = db.query(
                    DatabaseHelper.TABLE_USER,
                    projection,
                    selection,
                    selectionArgs,
                    null, null, null
            );

            if (cursor != null && cursor.moveToFirst()) {
                String fullName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_NAME));
                String email = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_EMAIL));
                String phone = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_SDT));

                // <-- BỔ SUNG: Tải 2 trường còn thiếu (cần thêm cột vào DB và DatabaseHelper)
                // String language = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_LANGUAGE));
                // String timezone = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_TIMEZONE));

                // Gán dữ liệu lên View
                editFullName.setText(fullName);
                editEmail.setText(email);
                editPhone.setText(phone);
                // editLanguage.setText(language);
                // editTimezone.setText(timezone);
            } else {
                showToast("Không tìm thấy dữ liệu người dùng");
            }

        } catch (Exception e) {
            e.printStackTrace();
            showToast("Lỗi khi tải dữ liệu");
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    private void setupClickListeners() {
        // ... (Giữ nguyên hàm này)
        buttonBack.setOnClickListener(v -> finish());
        buttonSave.setOnClickListener(v -> saveProfileChanges());
        buttonChangePhoto.setOnClickListener(v -> {
            showToast("Mở thư viện ảnh...");
        });
    }

    /**
     * Xử lý lưu thay đổi vào SQLite
     * <-- SỬA LỖI: Lưu tất cả các trường VÀ cập nhật SharedPreferences
     */
    private void saveProfileChanges() {
        String fullName = editFullName.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String phone = editPhone.getText().toString().trim();
        String language = editLanguage.getText().toString().trim(); // <-- Đã lấy
        String timezone = editTimezone.getText().toString().trim(); // <-- Đã lấy

        if (fullName.isEmpty() || email.isEmpty()) {
            showToast("Vui lòng nhập đầy đủ Tên và Email");
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(DatabaseHelper.COLUMN_USER_NAME, fullName);
        values.put(DatabaseHelper.COLUMN_USER_EMAIL, email);
        values.put(DatabaseHelper.COLUMN_USER_SDT, phone);
        // <-- BỔ SUNG: Lưu 2 trường còn thiếu (bạn cần thêm 2 cột này vào DatabaseHelper)
        // values.put(DatabaseHelper.COLUMN_USER_LANGUAGE, language);
        // values.put(DatabaseHelper.COLUMN_USER_TIMEZONE, timezone);


        String selection = DatabaseHelper.COLUMN_USER_ID + " = ?";
        // Sử dụng currentUserId đã lấy từ SharedPreferences
        String[] selectionArgs = { String.valueOf(currentUserId) };

        try {
            int rowsAffected = db.update(
                    DatabaseHelper.TABLE_USER,
                    values,
                    selection,
                    selectionArgs
            );

            if (rowsAffected > 0) {
                showToast("Đã lưu thay đổi!");

                // để ProfileActivity và SettingsActivity hiển thị thông tin mới
                updateSharedPreferences(fullName, email);

                finish(); // Đóng màn hình
            } else {
                showToast("Lỗi khi lưu thay đổi");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showToast("Lỗi: " + e.getMessage());
        }
    }

    /**
     * <-- BỔ SUNG:
     * Cập nhật Tên và Email vào SharedPreferences sau khi lưu vào DB.
     */
    private void updateSharedPreferences(String newName, String newEmail) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_USER_NAME, newName);
        editor.putString(KEY_USER_EMAIL, newEmail);
        editor.apply();
    }

    // Hàm trợ giúp
    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}