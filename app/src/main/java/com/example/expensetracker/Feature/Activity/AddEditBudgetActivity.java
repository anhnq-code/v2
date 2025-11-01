package com.example.expensetracker.Feature.Activity;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.expensetracker.Model.BudgetModel;
import com.example.expensetracker.Model.LoaichitieuModel;
import com.example.expensetracker.R;
import com.example.expensetracker.db.DatabaseHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class AddEditBudgetActivity extends AppCompatActivity {

    public static final String EXTRA_BUDGET_ID = "budget_id";

    private TextInputLayout layoutBudgetAmount;
    private TextInputEditText editBudgetAmount;
    private Spinner spinnerCategory;
    private Spinner spinnerPeriodType;
    private TextView textStartDate;
    private TextView textEndDate;
    private Switch switchIsActive;
    private TextInputLayout layoutAlertPercentage;
    private TextInputEditText editAlertPercentage;
    private MaterialButton buttonSave;
    private ImageView buttonBack;

    private DatabaseHelper dbHelper;
    private int currentUserId = -1;
    private int budgetId = -1;
    private ArrayList<LoaichitieuModel> categoryList;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private Calendar startDateCalendar = Calendar.getInstance();
    private Calendar endDateCalendar = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_budget);

        dbHelper = new DatabaseHelper(this);
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUserId = sharedPreferences.getInt("USER_ID", -1);

        if (currentUserId == -1) {
            Toast.makeText(this, "Lỗi: Không tìm thấy thông tin người dùng", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        budgetId = getIntent().getIntExtra(EXTRA_BUDGET_ID, -1);

        initViews();
        loadCategories();
        setupListeners();
        
        if (budgetId != -1) {
            loadBudget();
        } else {
            // Set default values for new budget
            startDateCalendar.set(Calendar.DAY_OF_MONTH, 1);
            updateStartDateDisplay();
            endDateCalendar.set(Calendar.DAY_OF_MONTH, endDateCalendar.getActualMaximum(Calendar.DAY_OF_MONTH));
            updateEndDateDisplay();
            spinnerPeriodType.setSelection(0); // month
            editAlertPercentage.setText("80");
            switchIsActive.setChecked(true);
        }
    }

    private void initViews() {
        layoutBudgetAmount = findViewById(R.id.layout_budget_amount);
        editBudgetAmount = findViewById(R.id.edit_budget_amount);
        spinnerCategory = findViewById(R.id.spinner_category);
        spinnerPeriodType = findViewById(R.id.spinner_period_type);
        textStartDate = findViewById(R.id.text_start_date);
        textEndDate = findViewById(R.id.text_end_date);
        switchIsActive = findViewById(R.id.switch_is_active);
        layoutAlertPercentage = findViewById(R.id.layout_alert_percentage);
        editAlertPercentage = findViewById(R.id.edit_alert_percentage);
        buttonSave = findViewById(R.id.button_save);
        buttonBack = findViewById(R.id.button_back);

        categoryList = new ArrayList<>();
    }

    private void loadCategories() {
        categoryList.clear();
        ArrayList<LoaichitieuModel> allCategories = dbHelper.getLoaiChiTieuById(currentUserId);
        
        // Add "Tổng ngân sách" option
        LoaichitieuModel totalOption = new LoaichitieuModel();
        totalOption.setId(-1);
        totalOption.setTenloaichitieu("Tổng ngân sách");
        categoryList.add(totalOption);
        categoryList.addAll(allCategories);

        ArrayAdapter<LoaichitieuModel> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categoryList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void setupListeners() {
        buttonBack.setOnClickListener(v -> finish());

        textStartDate.setOnClickListener(v -> showDatePicker(true));
        textEndDate.setOnClickListener(v -> showDatePicker(false));

        spinnerPeriodType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateDateRange();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        buttonSave.setOnClickListener(v -> saveBudget());
    }

    private void updateDateRange() {
        String periodType = spinnerPeriodType.getSelectedItem().toString();
        Calendar now = Calendar.getInstance();
        
        startDateCalendar.setTime(now.getTime());
        endDateCalendar.setTime(now.getTime());

        switch (periodType) {
            case "Tháng":
                startDateCalendar.set(Calendar.DAY_OF_MONTH, 1);
                endDateCalendar.set(Calendar.DAY_OF_MONTH, endDateCalendar.getActualMaximum(Calendar.DAY_OF_MONTH));
                break;
            case "Tuần":
                int dayOfWeek = now.get(Calendar.DAY_OF_WEEK);
                int mondayOffset = (dayOfWeek == Calendar.SUNDAY) ? 6 : (dayOfWeek - Calendar.MONDAY);
                startDateCalendar.add(Calendar.DAY_OF_MONTH, -mondayOffset);
                endDateCalendar.setTime(startDateCalendar.getTime());
                endDateCalendar.add(Calendar.DAY_OF_MONTH, 6);
                break;
            case "Năm":
                startDateCalendar.set(Calendar.DAY_OF_YEAR, 1);
                endDateCalendar.set(Calendar.DAY_OF_YEAR, endDateCalendar.getActualMaximum(Calendar.DAY_OF_YEAR));
                break;
        }
        
        updateStartDateDisplay();
        updateEndDateDisplay();
    }

    private void showDatePicker(boolean isStartDate) {
        Calendar calendar = isStartDate ? startDateCalendar : endDateCalendar;
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    if (isStartDate) {
                        updateStartDateDisplay();
                    } else {
                        updateEndDateDisplay();
                    }
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void updateStartDateDisplay() {
        SimpleDateFormat displayFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        textStartDate.setText(displayFormat.format(startDateCalendar.getTime()));
    }

    private void updateEndDateDisplay() {
        SimpleDateFormat displayFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        textEndDate.setText(displayFormat.format(endDateCalendar.getTime()));
    }

    private void loadBudget() {
        BudgetModel budget = dbHelper.getBudgetById(budgetId, currentUserId);
        if (budget == null) {
            Toast.makeText(this, "Không tìm thấy ngân sách", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        editBudgetAmount.setText(String.valueOf(budget.getBudgetAmount()));
        
        // Set category spinner
        if (budget.getCategoryId() == null) {
            spinnerCategory.setSelection(0); // Tổng ngân sách
        } else {
            for (int i = 0; i < categoryList.size(); i++) {
                if (categoryList.get(i).getId() == budget.getCategoryId()) {
                    spinnerCategory.setSelection(i);
                    break;
                }
            }
        }

        // Set period type
        String periodType = budget.getPeriodType();
        int position = 0;
        if ("week".equals(periodType)) position = 1;
        else if ("year".equals(periodType)) position = 2;
        spinnerPeriodType.setSelection(position);

        // Set dates
        try {
            startDateCalendar.setTime(dateFormat.parse(budget.getStartDate()));
            updateStartDateDisplay();
            if (budget.getEndDate() != null && !budget.getEndDate().isEmpty()) {
                endDateCalendar.setTime(dateFormat.parse(budget.getEndDate()));
                updateEndDateDisplay();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        switchIsActive.setChecked(budget.isActive());
        editAlertPercentage.setText(String.valueOf(budget.getAlertPercentage()));
    }

    private void saveBudget() {
        // Validate
        if (editBudgetAmount.getText().toString().trim().isEmpty()) {
            layoutBudgetAmount.setError("Vui lòng nhập số tiền ngân sách");
            return;
        }
        layoutBudgetAmount.setError(null);

        long budgetAmount;
        try {
            budgetAmount = Long.parseLong(editBudgetAmount.getText().toString().trim());
            if (budgetAmount <= 0) {
                layoutBudgetAmount.setError("Số tiền phải lớn hơn 0");
                return;
            }
        } catch (NumberFormatException e) {
            layoutBudgetAmount.setError("Số tiền không hợp lệ");
            return;
        }

        int alertPercentage = 80;
        if (!editAlertPercentage.getText().toString().trim().isEmpty()) {
            try {
                alertPercentage = Integer.parseInt(editAlertPercentage.getText().toString().trim());
                if (alertPercentage < 0 || alertPercentage > 100) {
                    layoutAlertPercentage.setError("Phần trăm phải từ 0 đến 100");
                    return;
                }
            } catch (NumberFormatException e) {
                layoutAlertPercentage.setError("Phần trăm không hợp lệ");
                return;
            }
        }
        layoutAlertPercentage.setError(null);

        // Get selected category
        LoaichitieuModel selectedCategory = (LoaichitieuModel) spinnerCategory.getSelectedItem();
        Integer categoryId = null;
        if (selectedCategory != null && selectedCategory.getId() != -1) {
            categoryId = selectedCategory.getId();
        }

        // Get period type
        String periodTypeStr = spinnerPeriodType.getSelectedItem().toString();
        String periodType = "month";
        if ("Tuần".equals(periodTypeStr)) periodType = "week";
        else if ("Năm".equals(periodTypeStr)) periodType = "year";

        // Get dates
        String startDate = dateFormat.format(startDateCalendar.getTime());
        String endDate = dateFormat.format(endDateCalendar.getTime());

        BudgetModel budget = new BudgetModel();
        if (budgetId != -1) {
            budget.setId(budgetId);
        }
        budget.setUserId(currentUserId);
        budget.setCategoryId(categoryId);
        budget.setBudgetAmount(budgetAmount);
        budget.setPeriodType(periodType);
        budget.setStartDate(startDate);
        budget.setEndDate(endDate);
        budget.setActive(switchIsActive.isChecked());
        budget.setAlertPercentage(alertPercentage);

        boolean success;
        if (budgetId == -1) {
            success = dbHelper.insertBudget(budget) > 0;
            if (success) {
                Toast.makeText(this, "Tạo ngân sách thành công", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Tạo ngân sách thất bại", Toast.LENGTH_SHORT).show();
                return;
            }
        } else {
            success = dbHelper.updateBudget(budget);
            if (success) {
                Toast.makeText(this, "Cập nhật ngân sách thành công", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Cập nhật ngân sách thất bại", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        finish();
    }
}

