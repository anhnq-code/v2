package com.example.expensetracker.Feature.Activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.Model.NotificationModel;
import com.example.expensetracker.R;
import com.example.expensetracker.db.DatabaseHelper;
import com.google.android.material.button.MaterialButton;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class NotificationActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView textEmpty;
    private MaterialButton btnMarkAllRead;
    private DatabaseHelper dbHelper;
    private int currentUserId = -1;
    private ArrayList<NotificationModel> notificationList;
    private NotificationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        dbHelper = new DatabaseHelper(this);
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUserId = sharedPreferences.getInt("USER_ID", -1);

        if (currentUserId == -1) {
            finish();
            return;
        }

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupListeners();
        loadNotifications();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recycler_notifications);
        textEmpty = findViewById(R.id.text_empty);
        btnMarkAllRead = findViewById(R.id.btn_mark_all_read);
        notificationList = new ArrayList<>();
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setDisplayShowHomeEnabled(true);
                getSupportActionBar().setTitle(getString(R.string.notifications_title));
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void setupRecyclerView() {
        adapter = new NotificationAdapter(this, notificationList, notification -> {
            // Mark as read when clicked
            if (!notification.isRead()) {
                dbHelper.markNotificationAsRead(notification.getId(), currentUserId);
                notification.setRead(true);
                adapter.notifyDataSetChanged();
                updateEmptyState();
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupListeners() {
        btnMarkAllRead.setOnClickListener(v -> {
            dbHelper.markAllNotificationsAsRead(currentUserId);
            for (NotificationModel notification : notificationList) {
                notification.setRead(true);
            }
            adapter.notifyDataSetChanged();
            updateEmptyState();
        });
    }

    private void loadNotifications() {
        if (currentUserId == -1) {
            return;
        }

        notificationList.clear();
        notificationList.addAll(dbHelper.getAllNotifications(currentUserId));
        adapter.notifyDataSetChanged();
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (notificationList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            textEmpty.setVisibility(View.VISIBLE);
            btnMarkAllRead.setVisibility(View.GONE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            textEmpty.setVisibility(View.GONE);
            btnMarkAllRead.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotifications();
    }
}

