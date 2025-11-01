package com.example.expensetracker.Feature.Activity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.example.expensetracker.Feature.Activity.LoaiChiTieu.LoadLoaiChitieuActivity;
import com.example.expensetracker.R;
import com.example.expensetracker.TrangChuActivity;
import com.example.expensetracker.Feature.Activity.ChucNangActivity;
import com.example.expensetracker.authen.LoginActivity;
import com.example.expensetracker.authen.QuenMKActivity;
import com.example.expensetracker.utils.ThemeHelper;
import com.example.expensetracker.utils.LanguageHelper;
import com.google.android.material.button.MaterialButton;

public class ProfileActivity extends AppCompatActivity {

    // Components trong App Bar và Profile Header
    private ImageView buttonSettings;
    private TextView profileUserName;
    private TextView profileUserEmail;
    private MaterialButton buttonEditProfile;

    // Quick Actions
    private LinearLayout actionSettings;
    private LinearLayout actionBackup;
    private LinearLayout actionSync;
    private LinearLayout actionLogout;

    // Menu Items
    private LinearLayout menuProfileSecurity;
    private LinearLayout menuManageCategories;
    private LinearLayout menuBackupSync;
    private LinearLayout menuDarkMode;
    private LinearLayout menuLanguage;
    private LinearLayout menuAbout;
    private SwitchCompat switchDarkMode;
    private TextView textCurrentLanguage;

    // Bottom Navigation
    private LinearLayout navHome, navReport, navProfile, navSettings;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LanguageHelper.wrapContext(base));
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        initViews();
        loadUserProfileData();
        setupThemeAndLanguage();
        setupClickListeners();
        setupBottomNavigation();
    }

    private void initViews() {
        buttonSettings = findViewById(R.id.button_settings);
        profileUserName = findViewById(R.id.profile_ten_nguoi_dung);
        profileUserEmail = findViewById(R.id.profile_email_nguoi_dung);
        buttonEditProfile = findViewById(R.id.button_edit_profile);

        actionSettings = findViewById(R.id.action_settings);
        actionBackup = findViewById(R.id.action_backup);
        actionSync = findViewById(R.id.action_sync);
        actionLogout = findViewById(R.id.action_logout);

        menuProfileSecurity = findViewById(R.id.menu_profile_security);
        menuManageCategories = findViewById(R.id.menu_manage_categories);
        menuBackupSync = findViewById(R.id.menu_backup_sync);
        menuDarkMode = findViewById(R.id.menu_dark_mode);
        menuLanguage = findViewById(R.id.menu_language);
        menuAbout = findViewById(R.id.menu_about);
        switchDarkMode = findViewById(R.id.switch_dark_mode);
        textCurrentLanguage = findViewById(R.id.text_current_language);

        navHome = findViewById(R.id.nav_home);
        navReport = findViewById(R.id.nav_report);
        navProfile = findViewById(R.id.nav_profile);
        navSettings = findViewById(R.id.nav_settings);
    }
    
    private void setupThemeAndLanguage() {
        boolean isDarkMode = ThemeHelper.isDarkMode(this);
        switchDarkMode.setChecked(isDarkMode);
        
        String currentLanguage = LanguageHelper.getLanguage(this);
        textCurrentLanguage.setText(LanguageHelper.getLanguageName(currentLanguage));
    }

    private void loadUserProfileData() {
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String userName = sharedPreferences.getString("USER_NAME", "Người dùng");
        String userEmail = sharedPreferences.getString("EMAIL", "Email@example.com");

        profileUserName.setText(userName);
        profileUserEmail.setText(userEmail);
    }

    private void setupClickListeners() {
        buttonSettings.setOnClickListener(v -> {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
        });

        buttonEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditProfileActivity.class);
            startActivity(intent);
        });

        actionSettings.setOnClickListener(v -> {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
        });

        actionBackup.setOnClickListener(v -> {
            Toast.makeText(this, getString(R.string.backup_developing), Toast.LENGTH_SHORT).show();
        });

        actionSync.setOnClickListener(v -> {
            Toast.makeText(this, getString(R.string.sync_developing), Toast.LENGTH_SHORT).show();
        });

        actionLogout.setOnClickListener(v -> {
            Toast.makeText(this, getString(R.string.logging_out), Toast.LENGTH_SHORT).show();
            SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.clear();
            editor.apply();

            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        menuProfileSecurity.setOnClickListener(v -> {
            Intent intent = new Intent(this, QuenMKActivity.class);
            startActivity(intent);
        });

        menuManageCategories.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoadLoaiChitieuActivity.class);
            startActivity(intent);
        });

        menuBackupSync.setOnClickListener(v -> {
            Toast.makeText(this, getString(R.string.go_to_backup_sync), Toast.LENGTH_SHORT).show();
        });

        menuDarkMode.setOnClickListener(v -> {
            switchDarkMode.setChecked(!switchDarkMode.isChecked());
        });

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                ThemeHelper.setTheme(this, ThemeHelper.THEME_DARK);
            } else {
                ThemeHelper.setTheme(this, ThemeHelper.THEME_LIGHT);
            }
            recreate();
        });

        menuLanguage.setOnClickListener(v -> {
            showLanguageDialog();
        });

        menuAbout.setOnClickListener(v -> {
            Toast.makeText(this, getString(R.string.show_about_info), Toast.LENGTH_SHORT).show();
        });
    }
    
    private void showLanguageDialog() {
        String currentLanguage = LanguageHelper.getLanguage(this);
        String[] languages = {LanguageHelper.LANGUAGE_VI, LanguageHelper.LANGUAGE_EN};
        String[] languageNames = {
            LanguageHelper.getLanguageName(LanguageHelper.LANGUAGE_VI),
            LanguageHelper.getLanguageName(LanguageHelper.LANGUAGE_EN)
        };
        
        int selectedIndex = 0;
        for (int i = 0; i < languages.length; i++) {
            if (languages[i].equals(currentLanguage)) {
                selectedIndex = i;
                break;
            }
        }
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.select_language));
        builder.setSingleChoiceItems(languageNames, selectedIndex, (dialog, which) -> {
            String selectedLanguage = languages[which];
            LanguageHelper.setLanguage(ProfileActivity.this, selectedLanguage);
            textCurrentLanguage.setText(LanguageHelper.getLanguageName(selectedLanguage));
            dialog.dismiss();
            
            Intent intent = getIntent();
            finish();
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
        builder.setNegativeButton(getString(R.string.cancel), null);
        builder.show();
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
                // Đã ở Profile, không làm gì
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