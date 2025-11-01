package com.example.expensetracker.Feature.Activity.KhoanChiTieu;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.expensetracker.Model.ExpenseItemModel;
import com.example.expensetracker.Model.LoaichitieuModel;
import com.example.expensetracker.R;
import com.example.expensetracker.db.DatabaseHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class SuaKhoanChiTieuActivity extends AppCompatActivity {

    private TextInputEditText edtExpenseName, edtExpenseAmount, edtExpenseDescription, edtExpenseDate, edtExpenseCategory;
    private MaterialButton btnSave, btnCancel, btnDelete;
    private DatabaseHelper dbHelper;
    private Calendar selectedDate;
    private SimpleDateFormat dateFormat;
    private int currentUserId = -1;
    private int expenseItemId = -1;
    private ArrayList<LoaichitieuModel> categoryList;

    public static final String EXTRA_EXPENSE_ITEM_ID = "EXPENSE_ITEM_ID";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_expense_item);

        // Khởi tạo
        dbHelper = new DatabaseHelper(this);
        selectedDate = Calendar.getInstance();
        dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        categoryList = new ArrayList<>();

        // Lấy thông tin user
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUserId = sharedPreferences.getInt("USER_ID", -1);

        // Lấy ID của expense item cần sửa
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra(EXTRA_EXPENSE_ITEM_ID)) {
            expenseItemId = intent.getIntExtra(EXTRA_EXPENSE_ITEM_ID, -1);
        } else {
            Toast.makeText(this, "Lỗi: Không có dữ liệu để sửa", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Ánh xạ views
        initViews();

        // Load danh sách danh mục
        loadCategories();

        // Load dữ liệu hiện tại
        loadExpenseItemData();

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
        btnDelete = findViewById(R.id.btn_delete);
    }

    private void loadCategories() {
        if (currentUserId != -1) {
            categoryList.clear();
            categoryList.addAll(dbHelper.getLoaiChiTieuById(currentUserId));
        }
    }

    private void loadExpenseItemData() {
        ExpenseItemModel expenseItem = dbHelper.getExpenseItemById(expenseItemId, currentUserId);
        
        if (expenseItem != null) {
            edtExpenseName.setText(expenseItem.getName());
            edtExpenseAmount.setText(String.valueOf(expenseItem.getAmount()));
            edtExpenseDescription.setText(expenseItem.getDescription());
            edtExpenseCategory.setText(expenseItem.getCategoryName());
            
            // Parse and set date
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                SimpleDateFormat displayFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                Date date = inputFormat.parse(expenseItem.getDate());
                edtExpenseDate.setText(displayFormat.format(date));
                selectedDate.setTime(date);
            } catch (ParseException e) {
                edtExpenseDate.setText(expenseItem.getDate());
            }
        } else {
            Toast.makeText(this, "Không tìm thấy dữ liệu", Toast.LENGTH_SHORT).show();
            finish();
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

        // Delete button
        btnDelete.setOnClickListener(v -> showDeleteConfirmation());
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
            Toast.makeText(this, getString(R.string.no_category_message), Toast.LENGTH_SHORT).show();
            return;
        }

        String[] categoryNames = new String[categoryList.size()];
        for (int i = 0; i < categoryList.size(); i++) {
            categoryNames[i] = categoryList.get(i).getTenloaichitieu();
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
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
            edtExpenseAmount.setError("Vui lòng nhập số tiền");
            return;
        }

        if (TextUtils.isEmpty(category)) {
            edtExpenseCategory.setError("Vui lòng chọn danh mục");
            return;
        }

        // Parse amount
        long amount;
        try {
            amount = Long.parseLong(amountStr);
            if (amount <= 0) {
                edtExpenseAmount.setError("Số tiền phải lớn hơn 0");
                return;
            }
        } catch (NumberFormatException e) {
            edtExpenseAmount.setError("Số tiền không hợp lệ");
            return;
        }

        // Convert date to database format
        String dbDate;
        try {
            SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            dbDate = dbFormat.format(selectedDate.getTime());
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi định dạng ngày", Toast.LENGTH_SHORT).show();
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
            Toast.makeText(this, "Danh mục không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }

        // Update in database
        boolean success = dbHelper.updateExpenseItem(expenseItemId, currentUserId, categoryId, name, amount, description, dbDate);

        if (success) {
            Toast.makeText(this, getString(R.string.update_expense_success), Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, getString(R.string.update_expense_failed), Toast.LENGTH_SHORT).show();
        }
    }

    private void showDeleteConfirmation() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.confirm_delete));
        builder.setMessage(getString(R.string.confirm_delete_expense));
        builder.setIcon(android.R.drawable.ic_dialog_alert);

        builder.setPositiveButton(getString(R.string.delete_button), (dialog, which) -> {
            deleteExpenseItem();
        });

        builder.setNegativeButton(getString(R.string.cancel), (dialog, which) -> {
            dialog.dismiss();
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void deleteExpenseItem() {
        boolean success = dbHelper.deleteExpenseItem(expenseItemId, currentUserId);

        if (success) {
            Toast.makeText(this, getString(R.string.delete_expense_success), Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, getString(R.string.delete_expense_failed), Toast.LENGTH_SHORT).show();
        }
    }
}
