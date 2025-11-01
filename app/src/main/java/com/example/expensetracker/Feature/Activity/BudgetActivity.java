package com.example.expensetracker.Feature.Activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.Model.BudgetModel;
import com.example.expensetracker.R;
import com.example.expensetracker.db.DatabaseHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class BudgetActivity extends AppCompatActivity {

    private RecyclerView recyclerViewBudgets;
    private FloatingActionButton fabAddBudget;
    private ImageView buttonBack;
    private TextView textEmpty;
    private DatabaseHelper dbHelper;
    private int currentUserId = -1;
    private ArrayList<BudgetModel> budgetList;
    private BudgetAdapter budgetAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget);

        dbHelper = new DatabaseHelper(this);
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUserId = sharedPreferences.getInt("USER_ID", -1);

        if (currentUserId == -1) {
            Toast.makeText(this, "Lỗi: Không tìm thấy thông tin người dùng", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupRecyclerView();
        loadBudgets();
        setupListeners();
    }

    private void initViews() {
        recyclerViewBudgets = findViewById(R.id.recycler_view_budgets);
        fabAddBudget = findViewById(R.id.fab_add_budget);
        buttonBack = findViewById(R.id.button_back);
        textEmpty = findViewById(R.id.text_empty);
        
        budgetList = new ArrayList<>();
    }

    private void setupRecyclerView() {
        budgetAdapter = new BudgetAdapter(this, budgetList, new BudgetAdapter.OnBudgetClickListener() {
            @Override
            public void onBudgetClick(BudgetModel budget) {
                Intent intent = new Intent(BudgetActivity.this, AddEditBudgetActivity.class);
                intent.putExtra(AddEditBudgetActivity.EXTRA_BUDGET_ID, budget.getId());
                startActivity(intent);
            }

            @Override
            public void onBudgetDelete(BudgetModel budget) {
                deleteBudget(budget);
            }
        });
        recyclerViewBudgets.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewBudgets.setAdapter(budgetAdapter);
    }

    private void setupListeners() {
        buttonBack.setOnClickListener(v -> finish());
        
        fabAddBudget.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditBudgetActivity.class);
            startActivity(intent);
        });
    }

    private void loadBudgets() {
        budgetList.clear();
        ArrayList<BudgetModel> allBudgets = dbHelper.getAllBudgets(currentUserId);
        
        if (allBudgets != null && !allBudgets.isEmpty()) {
            budgetList.addAll(allBudgets);
        }

        if (budgetAdapter != null) {
            budgetAdapter.notifyDataSetChanged();
        }

        updateEmptyState();
    }

    private void updateEmptyState() {
        if (budgetList.isEmpty()) {
            recyclerViewBudgets.setVisibility(View.GONE);
            textEmpty.setVisibility(View.VISIBLE);
        } else {
            recyclerViewBudgets.setVisibility(View.VISIBLE);
            textEmpty.setVisibility(View.GONE);
        }
    }

    private void deleteBudget(BudgetModel budget) {
        boolean success = dbHelper.deleteBudget(budget.getId(), currentUserId);
        if (success) {
            Toast.makeText(this, "Xóa ngân sách thành công", Toast.LENGTH_SHORT).show();
            loadBudgets();
        } else {
            Toast.makeText(this, "Xóa ngân sách thất bại", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBudgets();
    }
}

