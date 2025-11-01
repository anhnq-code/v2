package com.example.expensetracker.Feature.Activity.KhoanChiTieu;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.Model.ExpenseItemModel;
import com.example.expensetracker.Model.LoaichitieuModel;
import com.example.expensetracker.Model.NotificationModel;
import com.example.expensetracker.Model.BudgetModel;
import com.example.expensetracker.R;
import com.example.expensetracker.db.DatabaseHelper;
import com.example.expensetracker.utils.NotificationHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class ThemKhoanChiTieuActivity extends AppCompatActivity {

    private TextInputEditText edtExpenseName, edtExpenseAmount, edtExpenseDescription, edtExpenseDate, edtExpenseCategory;
    private MaterialButton btnSave, btnCancel;
    private RecyclerView recyclerView;
    private DatabaseHelper dbHelper;
    private Calendar selectedDate;
    private SimpleDateFormat dateFormat;
    private int currentUserId = -1;
    private ArrayList<LoaichitieuModel> categoryList;
    private ArrayList<ExpenseItemModel> expenseItemList;
    private DanhSachKhoanChiTieuAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense_item);

        // Khởi tạo
        dbHelper = new DatabaseHelper(this);
        selectedDate = Calendar.getInstance();
        dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        categoryList = new ArrayList<>();
        expenseItemList = new ArrayList<>();

        // Lấy thông tin user
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUserId = sharedPreferences.getInt("USER_ID", -1);

        // Ánh xạ views
        initViews();

        // Load danh sách danh mục
        loadCategories();

        // Setup RecyclerView
        setupRecyclerView();

        // Load danh sách khoản chi tiêu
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
        edtExpenseName = findViewById(R.id.edt_expense_name);
        edtExpenseAmount = findViewById(R.id.edt_expense_amount);
        edtExpenseDescription = findViewById(R.id.edt_expense_description);
        edtExpenseDate = findViewById(R.id.edt_expense_date);
        edtExpenseCategory = findViewById(R.id.edt_expense_category);
        btnSave = findViewById(R.id.btn_save);
        btnCancel = findViewById(R.id.btn_cancel);
        recyclerView = findViewById(R.id.recycler_view_expense_items);

        // Set ngày hiện tại
        edtExpenseDate.setText(dateFormat.format(selectedDate.getTime()));
    }

    private void loadCategories() {
        if (currentUserId != -1) {
            categoryList.clear();
            categoryList.addAll(dbHelper.getLoaiChiTieuById(currentUserId));
        }
    }

    private void setupRecyclerView() {
        adapter = new DanhSachKhoanChiTieuAdapter(this, expenseItemList, new DanhSachKhoanChiTieuAdapter.OnExpenseItemClickListener() {
            @Override
            public void onExpenseItemClick(ExpenseItemModel expenseItem) {
                // Không làm gì khi click trong màn hình thêm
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
        }
    }

    private void setupListeners() {
        // Date picker
        edtExpenseDate.setOnClickListener(v -> showDatePicker());

        // Category picker
        edtExpenseCategory.setOnClickListener(v -> showCategoryPicker());

        // Save button
        btnSave.setOnClickListener(v -> saveExpenseItem());

        // Cancel button
        btnCancel.setOnClickListener(v -> finish());
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDate.set(Calendar.YEAR, year);
                    selectedDate.set(Calendar.MONTH, month);
                    selectedDate.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    edtExpenseDate.setText(dateFormat.format(selectedDate.getTime()));
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void showCategoryPicker() {
        if (categoryList.isEmpty()) {
            Toast.makeText(this, "Chưa có danh mục nào. Vui lòng thêm danh mục trước.", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] categoryNames = new String[categoryList.size()];
        for (int i = 0; i < categoryList.size(); i++) {
            categoryNames[i] = categoryList.get(i).getTenloaichitieu();
        }

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.select_category));
        builder.setItems(categoryNames, (dialog, which) -> {
            edtExpenseCategory.setText(categoryNames[which]);
        });
        builder.show();
    }

    private void saveExpenseItem() {
        String name = edtExpenseName.getText().toString().trim();
        String amountStr = edtExpenseAmount.getText().toString().trim();
        String description = edtExpenseDescription.getText().toString().trim();
        String date = edtExpenseDate.getText().toString().trim();
        String category = edtExpenseCategory.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(name)) {
            edtExpenseName.setError("Vui lòng nhập tên khoản chi tiêu");
            return;
        }

        if (TextUtils.isEmpty(amountStr)) {
            edtExpenseAmount.setError(getString(R.string.please_enter_amount));
            return;
        }

        if (TextUtils.isEmpty(category)) {
            edtExpenseCategory.setError(getString(R.string.select_category));
            return;
        }

        // Parse amount
        long amount;
        try {
            amount = Long.parseLong(amountStr);
            if (amount <= 0) {
                edtExpenseAmount.setError(getString(R.string.invalid_amount));
                return;
            }
        } catch (NumberFormatException e) {
            edtExpenseAmount.setError(getString(R.string.invalid_amount));
            return;
        }

        // Convert date to database format
        String dbDate;
        try {
            SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            dbDate = dbFormat.format(selectedDate.getTime());
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.error_occurred), Toast.LENGTH_SHORT).show();
            return;
        }

        // Find category ID
        int categoryId = -1;
        for (LoaichitieuModel categoryModel : categoryList) {
            if (categoryModel.getTenloaichitieu().equals(category)) {
                categoryId = categoryModel.getId();
                break;
            }
        }

        if (categoryId == -1) {
            Toast.makeText(this, getString(R.string.invalid_category), Toast.LENGTH_SHORT).show();
            return;
        }

        // Check budget limit before saving
        ArrayList<BudgetModel> activeBudgets = dbHelper.getActiveBudgets(currentUserId, dbDate);
        boolean budgetExceeded = false;
        String budgetMessage = "";
        
        for (BudgetModel budget : activeBudgets) {
            // Check if this expense matches the budget category or is total budget
            boolean matchesBudget = (budget.getCategoryId() == null) || (budget.getCategoryId() == categoryId);
            
            if (matchesBudget) {
                // Calculate spent amount including this new expense
                long currentSpent = budget.getSpentAmount();
                long newSpent = currentSpent + amount;
                
                if (newSpent > budget.getBudgetAmount()) {
                    budgetExceeded = true;
                    String categoryName = budget.getCategoryId() == null ? "tổng ngân sách" : budget.getCategoryName();
                    budgetMessage = getString(R.string.insufficient_budget, categoryName, formatCurrency(budget.getBudgetAmount()), 
                                             formatCurrency(currentSpent), formatCurrency(amount));
                    break;
                }
            }
        }
        
        if (budgetExceeded) {
            Toast.makeText(this, budgetMessage, Toast.LENGTH_LONG).show();
            edtExpenseAmount.setError(getString(R.string.insufficient_budget_error));
            return;
        }

        // Save to database
        boolean success = dbHelper.addExpenseItem(currentUserId, categoryId, name, amount, description, dbDate);

        if (success) {
            // Calculate remaining balance
            long totalIncome = dbHelper.getTotalIncomeFromBudgets(currentUserId);
            long totalExpenses = 0;
            ArrayList<ExpenseItemModel> allItems = dbHelper.getAllExpenseItems(currentUserId);
            for (ExpenseItemModel item : allItems) {
                totalExpenses += item.getAmount();
            }
            long remainingBalance = totalIncome - totalExpenses;

            // Create and save notification
            String title = "Giao dịch chi tiêu mới";
            String message = "Đã trừ " + formatCurrency(amount);
            
            NotificationModel notification = new NotificationModel(
                currentUserId,
                title,
                message,
                amount,
                remainingBalance,
                category,
                description,
                dbDate
            );

            // Save notification to database
            dbHelper.addNotification(notification);

            // Show system notification
            NotificationHelper.showExpenseNotification(this, notification);

            Toast.makeText(this, "Thêm khoản chi tiêu thành công", Toast.LENGTH_SHORT).show();
            
            // Xóa trống các ô input
            edtExpenseName.setText("");
            edtExpenseAmount.setText("");
            edtExpenseDescription.setText("");
            edtExpenseCategory.setText("");
            edtExpenseDate.setText(dateFormat.format(selectedDate.getTime()));
            
            // Reload danh sách
            loadExpenseItems();
        } else {
            Toast.makeText(this, "Thêm khoản chi tiêu thất bại", Toast.LENGTH_SHORT).show();
        }
    }

    private String formatCurrency(long amount) {
        Locale localeVN = new Locale("vi", "VN");
        NumberFormat numberFormat = NumberFormat.getNumberInstance(localeVN);
        return numberFormat.format(amount) + " VND";
    }
}
