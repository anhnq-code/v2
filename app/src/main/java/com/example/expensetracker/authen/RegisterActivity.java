package com.example.expensetracker.authen;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.expensetracker.authen.LoginActivity;
import com.example.expensetracker.Model.AuthenModel;
import com.example.expensetracker.R;
import com.example.expensetracker.db.DatabaseHelper;

// Lớp này bây giờ chỉ tập trung vào chức năng đăng ký
public class RegisterActivity extends AppCompatActivity {

    private EditText email, password, confirmpassword, HoTen;
    private Button register;
    private CheckBox checkboxTerms;
    private DatabaseHelper dbHelper;

    private ImageView buttonBack;

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(com.example.expensetracker.utils.LanguageHelper.wrapContext(base));
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        com.example.expensetracker.utils.ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        // Đảm bảo layout của bạn tên là activity_register.xml
        setContentView(R.layout.activity_register);

        // Khởi tạo DatabaseHelper
        dbHelper = new DatabaseHelper(this);

        // Ánh xạ các thành phần UI
        HoTen = findViewById(R.id.edit_display_name);
        email = findViewById(R.id.edit_email);
        password = findViewById(R.id.edit_password);
        confirmpassword = findViewById(R.id.edit_confirm_password);
        register = findViewById(R.id.button_register);

        checkboxTerms = findViewById(R.id.checkbox_terms);

        buttonBack = findViewById(R.id.button_back);

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Đóng màn hình hiện tại và quay lại màn hình trước đó
                finish();
            }
        });

        // Khi người dùng bấm vào nút đăng kí
        register.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Lấy dữ liệu từ EditText
                String getHoTen = HoTen.getText().toString().trim();
                String getEmail = email.getText().toString().trim();
                String getPassword = password.getText().toString().trim();
                String getConfirmPassword = confirmpassword.getText().toString().trim();

                // 1. Bắt đầu kiểm tra dữ liệu đầu vào
                if (TextUtils.isEmpty(getHoTen) || TextUtils.isEmpty(getEmail) || TextUtils.isEmpty(getPassword) || TextUtils.isEmpty(getConfirmPassword)) {
                    Toast.makeText(RegisterActivity.this, getString(R.string.please_fill_all_fields), Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!getPassword.equals(getConfirmPassword)) {
                    Toast.makeText(RegisterActivity.this, getString(R.string.password_not_match), Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!checkboxTerms.isChecked()) {
                    Toast.makeText(RegisterActivity.this, getString(R.string.agree_terms), Toast.LENGTH_SHORT).show();
                    return;
                }

                if (dbHelper.checkEmailUser(getEmail)){
                    Toast.makeText(RegisterActivity.this, getString(R.string.email_exists), Toast.LENGTH_SHORT).show();
                }
                else {
                    AuthenModel newUser = new AuthenModel(getHoTen, getEmail, getPassword);
                    long result = dbHelper.RegisterUser(newUser);

                    if (result > 0) {
                        Toast.makeText(RegisterActivity.this, getString(R.string.register_success), Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(RegisterActivity.this, getString(R.string.register_failed), Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }
}