package com.example.expensetracker.authen;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.expensetracker.R;
import com.example.expensetracker.db.DatabaseHelper;

public class QuenMKActivity extends AppCompatActivity {
    private EditText editPasswordNew, editConfirmPasswordNew, editEmail;
    private Button buttonQuenMK;
    private ImageView buttonBack;
    private DatabaseHelper dbHelper;

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(com.example.expensetracker.utils.LanguageHelper.wrapContext(base));
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        com.example.expensetracker.utils.ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.acivity_quenmk);

        // Khởi tạo DatabaseHelper
        dbHelper = new DatabaseHelper(this);

        editPasswordNew = findViewById(R.id.edit_password);
        editConfirmPasswordNew = findViewById(R.id.edit_confirm_password);
        editEmail = findViewById(R.id.edit_email);

        buttonQuenMK = findViewById(R.id.button_quenmk);
        buttonBack = findViewById(R.id.button_back);

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        buttonQuenMK.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FogotPassWord();
            }
        });
    }

    private void FogotPassWord() {
        String email = editEmail.getText().toString().trim();
        String newPassword = editPasswordNew.getText().toString().trim();
        String confirmPassword = editConfirmPasswordNew.getText().toString().trim();

        // Kiểm tra xem người dùng đã điền đầy đủ thông tin chưa
        if (TextUtils.isEmpty(email)) {
            Toast.makeText(this, getString(R.string.no_email_entered), Toast.LENGTH_SHORT).show();
            editEmail.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(newPassword)) {
            Toast.makeText(this, getString(R.string.please_enter_new_password), Toast.LENGTH_SHORT).show();
            editPasswordNew.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(confirmPassword)) {
            Toast.makeText(this, getString(R.string.please_enter_confirm_password), Toast.LENGTH_SHORT).show();
            editConfirmPasswordNew.requestFocus();
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            Toast.makeText(this, getString(R.string.password_not_match_new), Toast.LENGTH_SHORT).show();
            return;
        }

        // Kiểm tra email tồn tại
        if (dbHelper.checkEmailUser(email)) {
            // Cập nhật mật khẩu mới
            boolean isUpdated = dbHelper.updatePassword(email, newPassword);

            if (isUpdated) {
                Toast.makeText(this, getString(R.string.update_password_success), Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, getString(R.string.update_password_failed), Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, getString(R.string.email_not_exists), Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(QuenMKActivity.this, RegisterActivity.class);
            startActivity(intent);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Đóng kết nối database khi activity bị hủy
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
