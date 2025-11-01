package com.example.expensetracker.Feature.Activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.expensetracker.R;
import com.example.expensetracker.TrangChuActivity;
import com.example.expensetracker.db.FirebaseRepository;
import com.example.expensetracker.db.FirebaseRepository.FullSyncCallback;
import com.example.expensetracker.db.FirebaseRepository.SyncResult;
import com.google.android.material.card.MaterialCardView;

import java.util.Locale;

public class CloudSyncActivity extends AppCompatActivity {
    
    private ImageView buttonBack;
    private LinearLayout navHome, navReport, navProfile, navSettings;
    
    // Status cards
    private MaterialCardView cardSyncStatus;
    private TextView textSyncStatus, textLastSync, textSyncSummary;
    private ProgressBar progressBarSync;
    
    // Action buttons
    private Button btnSyncToCloud, btnSyncFromCloud, btnFullSync;
    
    private FirebaseRepository firebaseRepository;
    private int currentUserId;
    
    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(com.example.expensetracker.utils.LanguageHelper.wrapContext(base));
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        com.example.expensetracker.utils.ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cloud_sync);
        
        // Initialize Firebase Repository
        firebaseRepository = new FirebaseRepository(this);
        
        // Get current user ID
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUserId = sharedPreferences.getInt("USER_ID", -1);
        
        if (currentUserId == -1) {
            Toast.makeText(this, getString(R.string.error_user_not_found), Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        initViews();
        setupListeners();
        updateSyncStatus();
    }
    
    private void initViews() {
        buttonBack = findViewById(R.id.button_back);
        
        // Status views
        cardSyncStatus = findViewById(R.id.card_sync_status);
        textSyncStatus = findViewById(R.id.text_sync_status);
        textLastSync = findViewById(R.id.text_last_sync);
        textSyncSummary = findViewById(R.id.text_sync_summary);
        progressBarSync = findViewById(R.id.progress_bar_sync);
        
        // Action buttons
        btnSyncToCloud = findViewById(R.id.btn_sync_to_cloud);
        btnSyncFromCloud = findViewById(R.id.btn_sync_from_cloud);
        btnFullSync = findViewById(R.id.btn_full_sync);
        
        // Bottom Navigation
        navHome = findViewById(R.id.nav_home);
        navReport = findViewById(R.id.nav_report);
        navProfile = findViewById(R.id.nav_profile);
        navSettings = findViewById(R.id.nav_settings);
    }
    
    private void setupListeners() {
        buttonBack.setOnClickListener(v -> finish());
        
        btnSyncToCloud.setOnClickListener(v -> syncToCloud());
        btnSyncFromCloud.setOnClickListener(v -> syncFromCloud());
        btnFullSync.setOnClickListener(v -> fullBidirectionalSync());
        
        setupBottomNavigation();
    }
    
    private void syncToCloud() {
        showProgress(true);
        textSyncStatus.setText(getString(R.string.syncing_to_cloud));
        textSyncSummary.setText("");
        
        firebaseRepository.fullSyncToFirebase(currentUserId, new FullSyncCallback() {
            @Override
            public void onComplete(SyncResult result) {
                showProgress(false);
                
                if (result.isSuccessful()) {
                    textSyncStatus.setText(getString(R.string.sync_success));
                    textSyncStatus.setTextColor(getResources().getColor(R.color.positive_indicator, null));
                } else {
                    textSyncStatus.setText(getString(R.string.sync_failed));
                    textSyncStatus.setTextColor(getResources().getColor(R.color.expense_red, null));
                }
                
                textSyncSummary.setText(result.getSummary());
                
                String message = result.isSuccessful() ? 
                    getString(R.string.sync_to_cloud_success) : 
                    getString(R.string.sync_to_cloud_failed);
                Toast.makeText(CloudSyncActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }
    
    private void syncFromCloud() {
        showProgress(true);
        textSyncStatus.setText(getString(R.string.syncing_from_cloud));
        textSyncSummary.setText("");
        
        firebaseRepository.fullSyncFromFirebase(currentUserId, new FullSyncCallback() {
            @Override
            public void onComplete(SyncResult result) {
                showProgress(false);
                
                if (result.isSuccessful()) {
                    textSyncStatus.setText(getString(R.string.sync_success));
                    textSyncStatus.setTextColor(getResources().getColor(R.color.positive_indicator, null));
                    
                    // Refresh main screen if needed
                    Toast.makeText(CloudSyncActivity.this, 
                        getString(R.string.sync_from_cloud_success), Toast.LENGTH_LONG).show();
                } else {
                    textSyncStatus.setText(getString(R.string.sync_failed));
                    textSyncStatus.setTextColor(getResources().getColor(R.color.expense_red, null));
                    Toast.makeText(CloudSyncActivity.this, 
                        getString(R.string.sync_from_cloud_failed), Toast.LENGTH_LONG).show();
                }
                
                textSyncSummary.setText(result.getSummary());
            }
        });
    }
    
    private void fullBidirectionalSync() {
        showProgress(true);
        textSyncStatus.setText(getString(R.string.bidirectional_sync));
        textSyncSummary.setText("");
        
        // First sync FROM cloud to local
        firebaseRepository.fullSyncFromFirebase(currentUserId, new FullSyncCallback() {
            @Override
            public void onComplete(SyncResult fromResult) {
                // Then sync TO cloud
                firebaseRepository.fullSyncToFirebase(currentUserId, new FullSyncCallback() {
                    @Override
                    public void onComplete(SyncResult toResult) {
                        showProgress(false);
                        
                        if (fromResult.isSuccessful() && toResult.isSuccessful()) {
                            textSyncStatus.setText(getString(R.string.sync_success));
                            textSyncStatus.setTextColor(getResources().getColor(R.color.positive_indicator, null));
                            Toast.makeText(CloudSyncActivity.this, 
                                getString(R.string.bidirectional_sync_success), Toast.LENGTH_LONG).show();
                        } else {
                            textSyncStatus.setText(getString(R.string.sync_partial));
                            textSyncStatus.setTextColor(getResources().getColor(R.color.text_warning, null));
                            Toast.makeText(CloudSyncActivity.this, 
                                getString(R.string.bidirectional_sync_partial), Toast.LENGTH_LONG).show();
                        }
                        
                        String summary = String.format(Locale.getDefault(), 
                            "Download: %s | Upload: %s", fromResult.getSummary(), toResult.getSummary());
                        textSyncSummary.setText(summary);
                    }
                });
            }
        });
    }
    
    private void showProgress(boolean show) {
        progressBarSync.setVisibility(show ? View.VISIBLE : View.GONE);
        btnSyncToCloud.setEnabled(!show);
        btnSyncFromCloud.setEnabled(!show);
        btnFullSync.setEnabled(!show);
    }
    
    private void updateSyncStatus() {
        // Read last sync time from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        long lastSyncTime = prefs.getLong("LAST_SYNC_TIME", 0);
        
        if (lastSyncTime > 0) {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            String lastSyncText = sdf.format(new java.util.Date(lastSyncTime));
            textLastSync.setText(getString(R.string.last_sync) + ": " + lastSyncText);
        } else {
            textLastSync.setText(getString(R.string.never_synced));
        }
    }
    
    private void setupBottomNavigation() {
        if (navHome != null) {
            navHome.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(this, TrangChuActivity.class);
                startActivity(intent);
                finish();
            });
        }
        
        if (navReport != null) {
            navReport.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(this, ChucNangActivity.class);
                startActivity(intent);
                finish();
            });
        }
        
        if (navProfile != null) {
            navProfile.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
        
        if (navSettings != null) {
            navSettings.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(this, SettingsActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }
}



