package com.example.expensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import com.example.expensetracker.Feature.Activity.ChucNangActivity;
import com.example.expensetracker.utils.ThemeHelper;
import com.example.expensetracker.utils.LanguageHelper;

public class MainActivity extends AppCompatActivity {

    private LinearLayout btnTinhNang;

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(com.example.expensetracker.utils.LanguageHelper.wrapContext(base));
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        Intent intent = new Intent(this, TrangChuActivity.class);
        startActivity(intent);
        finish();
    }
}