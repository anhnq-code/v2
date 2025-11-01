package com.example.expensetracker.Feature.Activity.KhoanChiTieu;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.Model.ExpenseItemModel;
import com.example.expensetracker.R;
import com.example.expensetracker.db.DatabaseHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class DanhSachKhoanChiTieuActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FloatingActionButton fabAddExpense;
    private DatabaseHelper dbHelper;
    private int currentUserId = -1;
    private ArrayList<ExpenseItemModel> expenseItemList;
    private DanhSachKhoanChiTieuAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_item_list);

        // Khởi tạo
        dbHelper = new DatabaseHelper(this);
        expenseItemList = new ArrayList<>();

        // Lấy thông tin user
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUserId = sharedPreferences.getInt("USER_ID", -1);

        // Ánh xạ views
        initViews();

        // Setup RecyclerView
        setupRecyclerView();

        // Load dữ liệu
        loadExpenseItems();

        // Setup listeners
        setupListeners();
        
        // Setup toolbar
        setupToolbar();
    }
    
    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setDisplayShowHomeEnabled(true);
            }
        }
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recycler_view_expense_items);
        fabAddExpense = findViewById(R.id.fab_add_expense);
    }

    private void setupRecyclerView() {
        adapter = new DanhSachKhoanChiTieuAdapter(this, expenseItemList, new DanhSachKhoanChiTieuAdapter.OnExpenseItemClickListener() {
            @Override
            public void onExpenseItemClick(ExpenseItemModel expenseItem) {
                // Mở SuaKhoanChiTieuActivity với ID của expense item
                Intent intent = new Intent(DanhSachKhoanChiTieuActivity.this, SuaKhoanChiTieuActivity.class);
                intent.putExtra(SuaKhoanChiTieuActivity.EXTRA_EXPENSE_ITEM_ID, expenseItem.getId());
                startActivity(intent);
            }
        });
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void loadExpenseItems() {
        if (currentUserId != -1) {
            expenseItemList.clear();
            expenseItemList.addAll(dbHelper.getAllExpenseItems(currentUserId));
            adapter.notifyDataSetChanged();
        } else {
            Toast.makeText(this, "Lỗi: Không xác định được người dùng", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupListeners() {
        fabAddExpense.setOnClickListener(v -> {
            Intent intent = new Intent(this, ThemKhoanChiTieuActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload data when returning from other activities
        loadExpenseItems();
    }
}
