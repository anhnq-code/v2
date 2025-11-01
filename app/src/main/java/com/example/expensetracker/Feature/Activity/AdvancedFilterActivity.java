package com.example.expensetracker.Feature.Activity;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.Model.ExpenseItemModel;
import com.example.expensetracker.Model.LoaichitieuModel;
import com.example.expensetracker.R;
import com.example.expensetracker.db.DatabaseHelper;
import com.example.expensetracker.Feature.Activity.KhoanChiTieu.DanhSachKhoanChiTieuAdapter;
import com.example.expensetracker.Feature.Activity.KhoanChiTieu.SuaKhoanChiTieuActivity;
import android.content.Intent;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import android.widget.ArrayAdapter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class AdvancedFilterActivity extends AppCompatActivity {

    private TextInputLayout layoutMinAmount, layoutMaxAmount, layoutCategoryDropdown;
    private TextInputEditText editMinAmount, editMaxAmount;
    private TextView textStartDate, textEndDate;
    private com.google.android.material.textfield.MaterialAutoCompleteTextView autoCompleteCategory;
    private Spinner spinnerSortBy, spinnerSortOrder;
    private MaterialButton buttonApply, buttonReset;
    private ImageView buttonBack;
    private TextView textEmpty;

    private DatabaseHelper dbHelper;
    private int currentUserId = -1;
    private FilterModel currentFilter;
    private ArrayList<LoaichitieuModel> categoryList;
    private ArrayList<ExpenseItemModel> filteredExpenseList;
    private DanhSachKhoanChiTieuAdapter adapter;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private SimpleDateFormat displayFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private Calendar startDateCalendar = Calendar.getInstance();
    private Calendar endDateCalendar = Calendar.getInstance();

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(com.example.expensetracker.utils.LanguageHelper.wrapContext(base));
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        com.example.expensetracker.utils.ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_advanced_filter);

        dbHelper = new DatabaseHelper(this);
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUserId = sharedPreferences.getInt("USER_ID", -1);

        if (currentUserId == -1) {
            Toast.makeText(this, "Lỗi: Không tìm thấy thông tin người dùng", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        currentFilter = new FilterModel();
        categoryList = new ArrayList<>();
        filteredExpenseList = new ArrayList<>();

        initViews();
        loadCategories();
        setupRecyclerView();
        setupListeners();
        applyFilters();
    }

    private void initViews() {
        layoutMinAmount = findViewById(R.id.layout_min_amount);
        layoutMaxAmount = findViewById(R.id.layout_max_amount);
        editMinAmount = findViewById(R.id.edit_min_amount);
        editMaxAmount = findViewById(R.id.edit_max_amount);
        textStartDate = findViewById(R.id.text_start_date);
        textEndDate = findViewById(R.id.text_end_date);
        layoutCategoryDropdown = findViewById(R.id.layout_category_dropdown);
        autoCompleteCategory = findViewById(R.id.auto_complete_category);
        spinnerSortBy = findViewById(R.id.spinner_sort_by);
        spinnerSortOrder = findViewById(R.id.spinner_sort_order);
        buttonApply = findViewById(R.id.button_apply);
        buttonReset = findViewById(R.id.button_reset);
        buttonBack = findViewById(R.id.button_back);
        textEmpty = findViewById(R.id.text_empty);
    }

    private void loadCategories() {
        categoryList.clear();
        ArrayList<LoaichitieuModel> allCategories = dbHelper.getLoaiChiTieuById(currentUserId);
        if (allCategories != null) {
            categoryList.addAll(allCategories);
        }
        
        // Setup dropdown with multi-select dialog
        setupCategoryDropdown();
    }

    private void setupCategoryDropdown() {
        autoCompleteCategory.setOnClickListener(v -> showCategorySelectionDialog());
        
        updateCategoryDropdownText();
    }

    private void showCategorySelectionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.select_category));

        boolean[] checkedItems = new boolean[categoryList.size()];
        String[] categoryNames = new String[categoryList.size()];
        
        for (int i = 0; i < categoryList.size(); i++) {
            categoryNames[i] = categoryList.get(i).getTenloaichitieu();
            checkedItems[i] = currentFilter.getCategoryIds().contains(categoryList.get(i).getId());
        }

        builder.setMultiChoiceItems(categoryNames, checkedItems, (dialog, which, isChecked) -> {
            checkedItems[which] = isChecked;
        });

        builder.setPositiveButton("Áp dụng", (dialog, which) -> {
            currentFilter.getCategoryIds().clear();
            for (int i = 0; i < checkedItems.length; i++) {
                if (checkedItems[i]) {
                    currentFilter.getCategoryIds().add(categoryList.get(i).getId());
                }
            }
            updateCategoryDropdownText();
        });

        builder.setNegativeButton(getString(R.string.cancel), null);
        builder.setNeutralButton(getString(R.string.select_all), (dialog, which) -> {
            currentFilter.getCategoryIds().clear();
            for (LoaichitieuModel category : categoryList) {
                currentFilter.getCategoryIds().add(category.getId());
            }
            updateCategoryDropdownText();
        });

        builder.show();
    }

    private void updateCategoryDropdownText() {
        if (currentFilter.getCategoryIds().isEmpty()) {
            autoCompleteCategory.setText("Tất cả danh mục");
        } else if (currentFilter.getCategoryIds().size() == 1) {
            int categoryId = currentFilter.getCategoryIds().get(0);
            for (LoaichitieuModel category : categoryList) {
                if (category.getId() == categoryId) {
                    autoCompleteCategory.setText(category.getTenloaichitieu());
                    break;
                }
            }
        } else {
            autoCompleteCategory.setText("Đã chọn " + currentFilter.getCategoryIds().size() + " danh mục");
        }
    }

    private void setupRecyclerView() {
        adapter = new DanhSachKhoanChiTieuAdapter(this, filteredExpenseList, new DanhSachKhoanChiTieuAdapter.OnExpenseItemClickListener() {
            @Override
            public void onExpenseItemClick(ExpenseItemModel expenseItem) {
                Intent intent = new Intent(AdvancedFilterActivity.this, SuaKhoanChiTieuActivity.class);
                intent.putExtra("expense_item_id", expenseItem.getId());
                startActivity(intent);
            }
        });
        RecyclerView recyclerView = findViewById(R.id.recycler_view_expenses);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupListeners() {
        buttonBack.setOnClickListener(v -> finish());

        textStartDate.setOnClickListener(v -> showDatePicker(true));
        textEndDate.setOnClickListener(v -> showDatePicker(false));

        buttonApply.setOnClickListener(v -> applyFilters());
        buttonReset.setOnClickListener(v -> resetFilters());

        // Setup spinners
        ArrayAdapter<String> sortByAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Ngày", "Số tiền", "Danh mục"});
        sortByAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSortBy.setAdapter(sortByAdapter);

        ArrayAdapter<String> sortOrderAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Tăng dần", "Giảm dần"});
        sortOrderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSortOrder.setAdapter(sortOrderAdapter);
        spinnerSortOrder.setSelection(1); // Default: Giảm dần
    }

    private void showDatePicker(boolean isStartDate) {
        Calendar calendar = isStartDate ? startDateCalendar : endDateCalendar;
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    if (isStartDate) {
                        textStartDate.setText(displayFormat.format(calendar.getTime()));
                    } else {
                        textEndDate.setText(displayFormat.format(calendar.getTime()));
                    }
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void applyFilters() {
        // Get amount filters
        String minAmountStr = editMinAmount.getText().toString().trim();
        if (!minAmountStr.isEmpty()) {
            try {
                currentFilter.setMinAmount(Long.parseLong(minAmountStr));
            } catch (NumberFormatException e) {
                layoutMinAmount.setError("Số tiền không hợp lệ");
                return;
            }
        } else {
            currentFilter.setMinAmount(null);
        }
        layoutMinAmount.setError(null);

        String maxAmountStr = editMaxAmount.getText().toString().trim();
        if (!maxAmountStr.isEmpty()) {
            try {
                currentFilter.setMaxAmount(Long.parseLong(maxAmountStr));
            } catch (NumberFormatException e) {
                layoutMaxAmount.setError("Số tiền không hợp lệ");
                return;
            }
        } else {
            currentFilter.setMaxAmount(null);
        }
        layoutMaxAmount.setError(null);

        // Get date filters
        String startDateStr = textStartDate.getText().toString().trim();
        if (!startDateStr.isEmpty() && !startDateStr.equals("Chọn ngày")) {
            currentFilter.setStartDate(dateFormat.format(startDateCalendar.getTime()));
        } else {
            currentFilter.setStartDate(null);
        }

        String endDateStr = textEndDate.getText().toString().trim();
        if (!endDateStr.isEmpty() && !endDateStr.equals("Chọn ngày")) {
            currentFilter.setEndDate(dateFormat.format(endDateCalendar.getTime()));
        } else {
            currentFilter.setEndDate(null);
        }

        // Get sort options
        String sortBy = spinnerSortBy.getSelectedItem().toString();
        switch (sortBy) {
            case "Ngày":
                currentFilter.setSortBy("date");
                break;
            case "Số tiền":
                currentFilter.setSortBy("amount");
                break;
            case "Danh mục":
                currentFilter.setSortBy("category");
                break;
            default:
                currentFilter.setSortBy("date");
        }

        String sortOrder = spinnerSortOrder.getSelectedItem().toString();
        currentFilter.setSortOrder(sortOrder.equals("Tăng dần") ? "asc" : "desc");

        // Load filtered data
        filteredExpenseList.clear();
        ArrayList<ExpenseItemModel> results = dbHelper.getExpenseItemsWithFilter(currentUserId, currentFilter);
        
        if (results != null) {
            filteredExpenseList.addAll(results);
        }

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }

        updateEmptyState();
    }

    private void resetFilters() {
        currentFilter.reset();
        editMinAmount.setText("");
        editMaxAmount.setText("");
        textStartDate.setText("Chọn ngày");
        textEndDate.setText("Chọn ngày");
        startDateCalendar.setTime(Calendar.getInstance().getTime());
        endDateCalendar.setTime(Calendar.getInstance().getTime());
        spinnerSortBy.setSelection(0);
        spinnerSortOrder.setSelection(1);
        
        // Reset category selection
        currentFilter.getCategoryIds().clear();
        updateCategoryDropdownText();
        
        applyFilters();
    }

    private void updateEmptyState() {
        if (filteredExpenseList.isEmpty()) {
            findViewById(R.id.recycler_view_expenses).setVisibility(View.GONE);
            textEmpty.setVisibility(View.VISIBLE);
            textEmpty.setText("Không tìm thấy chi tiêu nào");
        } else {
            findViewById(R.id.recycler_view_expenses).setVisibility(View.VISIBLE);
            textEmpty.setVisibility(View.GONE);
        }
    }
}

