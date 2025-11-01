package com.example.expensetracker.authen;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.expensetracker.MainActivity;
import com.example.expensetracker.Model.AuthenModel;
import com.example.expensetracker.R;
import com.example.expensetracker.TrangChuActivity;
import com.example.expensetracker.db.DatabaseHelper;

// Đổi tên class thành LoginActivity
public class LoginActivity extends AppCompatActivity {

    private EditText editEmail, editPassword;
    private Button buttonLogin;
    private TextView goToRegisterButton, goToForgotPasswordButton;
    private DatabaseHelper dbHelper;

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(com.example.expensetracker.utils.LanguageHelper.wrapContext(base));
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        com.example.expensetracker.utils.ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);

        editEmail = findViewById(R.id.edit_email);
        editPassword = findViewById(R.id.edit_password);
        buttonLogin = findViewById(R.id.button_login);

        goToRegisterButton = findViewById(R.id.text_register);
        goToForgotPasswordButton = findViewById(R.id.text_forgot_password);

        buttonLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginUser();
            }
        });

        goToRegisterButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });

        goToForgotPasswordButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, QuenMKActivity.class);
                startActivity(intent);
            }
        });

    }

    private void loginUser() {
        String email = editEmail.getText().toString().trim();
        String password = editPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, getString(R.string.please_fill_all_fields), Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isLoggedIn = dbHelper.checkUser(email, password);

        if (isLoggedIn) {
            AuthenModel currentUser = dbHelper.getUserInfoByEmail(email);

            if (currentUser != null) {
                // Lấy ID và Tên từ đối tượng model
                int currentUserId = currentUser.getId();
                String currentUserName = currentUser.getHoTen();

                // 3. SỬA: Lưu cả ID và TÊN (name) vào SharedPreferences
                SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();

                // LƯU ID (Rất quan trọng cho các truy vấn sau này)
                editor.putInt("USER_ID", currentUserId);

                // LƯU TÊN (Để chào hỏi, hiển thị)
                editor.putString("USER_NAME", currentUserName);

                editor.apply(); // Lưu lại

                // 4. Chuyển màn hình
                Toast.makeText(this, getString(R.string.login_success), Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(LoginActivity.this, TrangChuActivity.class);
                startActivity(intent);
                finish();

            } else {
                // Trường hợp này hiếm khi xảy ra (checkUser đúng nhưng getUserInfo lỗi)
                Toast.makeText(this, getString(R.string.error_cannot_get_user), Toast.LENGTH_SHORT).show();
            }

        } else {
            // Đăng nhập thất bại
            Toast.makeText(this, getString(R.string.wrong_credentials), Toast.LENGTH_SHORT).show();
        }
    }
}