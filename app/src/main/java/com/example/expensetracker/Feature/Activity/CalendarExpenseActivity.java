package com.example.expensetracker.Feature.Activity;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.Model.ExpenseItemModel;
import com.example.expensetracker.R;
import com.example.expensetracker.db.DatabaseHelper;
import com.example.expensetracker.Feature.Activity.KhoanChiTieu.DanhSachKhoanChiTieuAdapter;
import com.example.expensetracker.Feature.Activity.KhoanChiTieu.SuaKhoanChiTieuActivity;
import android.content.Intent;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class CalendarExpenseActivity extends AppCompatActivity {

    private TextView textSelectedDate;
    private TextView textTotalAmount;
    private TextView textExpenseCount;
    private RecyclerView recyclerViewExpenses;
    private ImageView buttonBack;
    private ImageView buttonPrevMonth;
    private ImageView buttonNextMonth;
    private ImageView buttonSelectDate;
    private DatabaseHelper dbHelper;
    private int currentUserId = -1;
    private Calendar currentCalendar;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private SimpleDateFormat displayFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private SimpleDateFormat monthFormat = new SimpleDateFormat("MM/yyyy", Locale.getDefault());
    private ArrayList<ExpenseItemModel> expenseList;
    private DanhSachKhoanChiTieuAdapter adapter;

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(com.example.expensetracker.utils.LanguageHelper.wrapContext(base));
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        com.example.expensetracker.utils.ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar_expense);

        dbHelper = new DatabaseHelper(this);
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUserId = sharedPreferences.getInt("USER_ID", -1);

        if (currentUserId == -1) {
            Toast.makeText(this, "Lỗi: Không tìm thấy thông tin người dùng", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        currentCalendar = Calendar.getInstance();
        expenseList = new ArrayList<>();

        initViews();
        setupRecyclerView();
        loadExpensesForDate();
        setupListeners();
    }

    private void initViews() {
        textSelectedDate = findViewById(R.id.text_selected_date);
        textTotalAmount = findViewById(R.id.text_total_amount);
        textExpenseCount = findViewById(R.id.text_expense_count);
        recyclerViewExpenses = findViewById(R.id.recycler_view_expenses);
        buttonBack = findViewById(R.id.button_back);
        buttonPrevMonth = findViewById(R.id.button_prev_month);
        buttonNextMonth = findViewById(R.id.button_next_month);
        buttonSelectDate = findViewById(R.id.button_select_date);

        updateDateDisplay();
    }

    private void setupRecyclerView() {
        adapter = new DanhSachKhoanChiTieuAdapter(this, expenseList, new DanhSachKhoanChiTieuAdapter.OnExpenseItemClickListener() {
            @Override
            public void onExpenseItemClick(ExpenseItemModel expenseItem) {
                Intent intent = new Intent(CalendarExpenseActivity.this, SuaKhoanChiTieuActivity.class);
                intent.putExtra("expense_item_id", expenseItem.getId());
                startActivity(intent);
            }
        });
        recyclerViewExpenses.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewExpenses.setAdapter(adapter);
    }

    private void setupListeners() {
        buttonBack.setOnClickListener(v -> finish());

        buttonPrevMonth.setOnClickListener(v -> {
            currentCalendar.add(Calendar.MONTH, -1);
            updateDateDisplay();
            loadExpensesForDate();
        });

        buttonNextMonth.setOnClickListener(v -> {
            currentCalendar.add(Calendar.MONTH, 1);
            updateDateDisplay();
            loadExpensesForDate();
        });

        buttonSelectDate.setOnClickListener(v -> showDatePicker());
        textSelectedDate.setOnClickListener(v -> showDatePicker());
    }

    private void updateDateDisplay() {
        textSelectedDate.setText(monthFormat.format(currentCalendar.getTime()));
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    currentCalendar.set(year, month, dayOfMonth);
                    updateDateDisplay();
                    loadExpensesForDate();
                },
                currentCalendar.get(Calendar.YEAR),
                currentCalendar.get(Calendar.MONTH),
                currentCalendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void loadExpensesForDate() {
        expenseList.clear();
        
        // Get all expenses for the current month
        Calendar monthStart = (Calendar) currentCalendar.clone();
        monthStart.set(Calendar.DAY_OF_MONTH, 1);
        String startDate = dateFormat.format(monthStart.getTime());
        
        Calendar monthEnd = (Calendar) currentCalendar.clone();
        monthEnd.set(Calendar.DAY_OF_MONTH, monthEnd.getActualMaximum(Calendar.DAY_OF_MONTH));
        String endDate = dateFormat.format(monthEnd.getTime());
        
        ArrayList<ExpenseItemModel> allExpenses = dbHelper.getExpensesByDateRange(currentUserId, startDate, endDate);
        
        if (allExpenses != null) {
            expenseList.addAll(allExpenses);
        }

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }

        updateSummary();
    }

    private void updateSummary() {
        long total = 0;
        for (ExpenseItemModel item : expenseList) {
            total += item.getAmount();
        }

        NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.getDefault());
        textTotalAmount.setText(numberFormat.format(total) + " ₫");
        textExpenseCount.setText(expenseList.size() + " giao dịch");
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadExpensesForDate();
    }
}

