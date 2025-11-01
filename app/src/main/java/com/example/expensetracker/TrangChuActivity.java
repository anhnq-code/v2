package com.example.expensetracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.Feature.Activity.ChucNangActivity;
import com.example.expensetracker.Feature.Activity.EditProfileActivity;
import com.example.expensetracker.Feature.Activity.KhoanChiTieu.DanhSachKhoanChiTieuActivity;
import com.example.expensetracker.Feature.Activity.KhoanChiTieu.DanhSachKhoanChiTieuAdapter;
import com.example.expensetracker.Feature.Activity.KhoanChiTieu.PeriodGroupAdapter;
import com.example.expensetracker.Model.PeriodGroup;
import com.example.expensetracker.Feature.Activity.KhoanChiTieu.SuaKhoanChiTieuActivity;
import com.example.expensetracker.Feature.Activity.KhoanChiTieu.ThemKhoanChiTieuActivity;
import com.example.expensetracker.Feature.Activity.NotificationActivity;
import com.example.expensetracker.Feature.Activity.ProfileActivity;
import com.example.expensetracker.Feature.Activity.SettingsActivity;
import com.example.expensetracker.Feature.Activity.StatisticsActivity;
import com.example.expensetracker.Model.ExpenseItemModel;
import com.example.expensetracker.R;
import com.example.expensetracker.db.DatabaseHelper;

import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class TrangChuActivity extends AppCompatActivity {

    private TextView textBalanceAmount, textIncome, textExpenses;
    private TextView segmentDay, segmentWeek, segmentMonth, segmentYear;
    private TextInputEditText searchEditText;
    private RecyclerView recyclerExpenses;
    private LinearLayout layoutEmpty;
    private LinearLayout navHome, navReport, navProfile, navSettings;
    private ImageView buttonNotifications;

    private DatabaseHelper dbHelper;
    private int currentUserId = -1;
    private ArrayList<ExpenseItemModel> expenseItemList;
    private ArrayList<ExpenseItemModel> allExpenseItemList; // All items without filter
    private ArrayList<PeriodGroup> periodGroupList;
    private PeriodGroupAdapter periodGroupAdapter;
    private DanhSachKhoanChiTieuAdapter adapter;
    private String selectedPeriod = "month"; // day, week, month, year
    private String searchQuery = ""; // Current search query
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(com.example.expensetracker.utils.LanguageHelper.wrapContext(base));
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        com.example.expensetracker.utils.ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUserId = sharedPreferences.getInt("USER_ID", -1);

        if (currentUserId == -1) {
            Toast.makeText(this, getString(R.string.error_user_not_found), Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Ánh xạ views
        initViews();

        setupRecyclerView();
        setupListeners();
        loadData();
        updateBottomNavigation("home");
        updateNotificationBadge();
    }

    private void initViews() {
        textBalanceAmount = findViewById(R.id.text_balance_amount);
        textIncome = findViewById(R.id.text_income);
        textExpenses = findViewById(R.id.text_expenses);
        segmentDay = findViewById(R.id.segment_day);
        segmentWeek = findViewById(R.id.segment_week);
        segmentMonth = findViewById(R.id.segment_month);
        segmentYear = findViewById(R.id.segment_year);
        searchEditText = findViewById(R.id.search_edit_text);
        recyclerExpenses = findViewById(R.id.recycler_expenses);
        layoutEmpty = findViewById(R.id.layout_empty);
        navHome = findViewById(R.id.nav_home);
        navReport = findViewById(R.id.nav_report);
        navProfile = findViewById(R.id.nav_profile);
        navSettings = findViewById(R.id.nav_settings);
        buttonNotifications = findViewById(R.id.button_notifications);

        expenseItemList = new ArrayList<>();
        allExpenseItemList = new ArrayList<>();
        periodGroupList = new ArrayList<>();
    }

    private void setupRecyclerView() {
        periodGroupAdapter = new PeriodGroupAdapter(this, periodGroupList, expenseItem -> {
            Intent intent = new Intent(this, SuaKhoanChiTieuActivity.class);
            intent.putExtra(SuaKhoanChiTieuActivity.EXTRA_EXPENSE_ITEM_ID, expenseItem.getId());
            startActivity(intent);
        });

        recyclerExpenses.setLayoutManager(new LinearLayoutManager(this));
        recyclerExpenses.setAdapter(periodGroupAdapter);
    }

    private void setupListeners() {
        segmentDay.setOnClickListener(v -> selectPeriod("day"));
        segmentWeek.setOnClickListener(v -> selectPeriod("week"));
        segmentMonth.setOnClickListener(v -> selectPeriod("month"));
        segmentYear.setOnClickListener(v -> selectPeriod("year"));

        navHome.setOnClickListener(v -> {
            loadData();
            updateBottomNavigation("home");
        });

        // Long press vào số dư để sinh dữ liệu mẫu (tùy chọn ẩn)
        if (textBalanceAmount != null) {
            textBalanceAmount.setOnLongClickListener(v -> {
                generateSampleData();
                return true;
            });
        }
        
        // Click vào số dư để hiển thị hướng dẫn
        if (textBalanceAmount != null) {
            textBalanceAmount.setOnClickListener(v -> {
                Toast.makeText(this, "💡 Hướng dẫn:\n" +
                        "• Long press vào số dư (giữ lâu) để tạo dữ liệu mẫu\n" +
                        "• Hoặc vào Cài đặt > Tạo dữ liệu mẫu (15 ngày)", Toast.LENGTH_LONG).show();
            });
        }

        navReport.setOnClickListener(v -> {
            Intent intent = new Intent(this, ChucNangActivity.class);
            startActivity(intent);
        });

        navProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, ProfileActivity.class);
            startActivity(intent);
        });

        navSettings.setOnClickListener(v -> {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
        });

        if (buttonNotifications != null) {
            buttonNotifications.setOnClickListener(v -> {
                Intent intent = new Intent(this, NotificationActivity.class);
                startActivity(intent);
            });
        }


        if (searchEditText != null) {
            searchEditText.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    searchQuery = s.toString().trim();
                    filterAndGroupData();
                }

                @Override
                public void afterTextChanged(Editable s) {
                }
            });
        }
    }

    private void selectPeriod(String period) {
        selectedPeriod = period;

        // Cập nhật UI cho segment control
        updateSegmentUI(period);

        // Load lại dữ liệu theo period đã chọn
        loadData();
    }

    private void updateSegmentUI(String selectedPeriod) {
        // Reset tất cả segments
        segmentDay.setBackgroundResource(R.drawable.segment_item_background);
        segmentDay.setTextColor(getResources().getColor(R.color.text_secondary));

        segmentWeek.setBackgroundResource(R.drawable.segment_item_background);
        segmentWeek.setTextColor(getResources().getColor(R.color.text_secondary));

        segmentMonth.setBackgroundResource(R.drawable.segment_item_background);
        segmentMonth.setTextColor(getResources().getColor(R.color.text_secondary));

        segmentYear.setBackgroundResource(R.drawable.segment_item_background);
        segmentYear.setTextColor(getResources().getColor(R.color.text_secondary));

        // Highlight segment được chọn
        TextView selectedSegment = null;
        switch (selectedPeriod) {
            case "day":
                selectedSegment = segmentDay;
                break;
            case "week":
                selectedSegment = segmentWeek;
                break;
            case "month":
                selectedSegment = segmentMonth;
                break;
            case "year":
                selectedSegment = segmentYear;
                break;
        }

        if (selectedSegment != null) {
            selectedSegment.setBackgroundResource(R.drawable.segment_item_selected);
            selectedSegment.setTextColor(getResources().getColor(R.color.white));
        }
    }

    private void loadData() {
        if (currentUserId == -1) {
            return;
        }

        allExpenseItemList.clear();
        ArrayList<ExpenseItemModel> allItems = dbHelper.getAllExpenseItems(currentUserId);

        if (allItems != null && !allItems.isEmpty()) {
            allExpenseItemList.addAll(allItems);
        }

        filterAndGroupData();
    }

    private void filterAndGroupData() {
        expenseItemList.clear();
        periodGroupList.clear();

        if (allExpenseItemList.isEmpty()) {
            updateEmptyState();
            calculateSummary();
            return;
        }

        // Filter by search query if exists
        if (searchQuery != null && !searchQuery.isEmpty()) {
            String query = searchQuery.toLowerCase();
            for (ExpenseItemModel item : allExpenseItemList) {
                String name = item.getName() != null ? item.getName().toLowerCase() : "";
                String description = item.getDescription() != null ? item.getDescription().toLowerCase() : "";
                String categoryName = item.getCategoryName() != null ? item.getCategoryName().toLowerCase() : "";
                
                if (name.contains(query) || description.contains(query) || categoryName.contains(query)) {
                    expenseItemList.add(item);
                }
            }
        } else {
            expenseItemList.addAll(allExpenseItemList);
        }

        groupDataByPeriod();

        if (periodGroupAdapter != null) {
            periodGroupAdapter.notifyDataSetChanged();
        }

        updateEmptyState();
        calculateSummary();
    }

    private void updateEmptyState() {
        if (periodGroupList.isEmpty()) {
            if (recyclerExpenses != null) {
                recyclerExpenses.setVisibility(View.GONE);
            }
            if (layoutEmpty != null) {
                layoutEmpty.setVisibility(View.VISIBLE);
            }
        } else {
            if (recyclerExpenses != null) {
                recyclerExpenses.setVisibility(View.VISIBLE);
            }
            if (layoutEmpty != null) {
                layoutEmpty.setVisibility(View.GONE);
            }
        }
    }

    private void groupDataByPeriod() {
        HashMap<String, PeriodGroup> groupMap = new HashMap<>();
        Calendar now = Calendar.getInstance();

        for (ExpenseItemModel item : expenseItemList) {
            try {
                Date expenseDate = dateFormat.parse(item.getDate());
                if (expenseDate == null) continue;

                Calendar expenseCal = Calendar.getInstance();
                expenseCal.setTime(expenseDate);

                // Filter based on selected period - only show current period
                boolean shouldInclude = false;
                switch (selectedPeriod) {
                    case "day":
                        shouldInclude = isSameDay(expenseCal, now);
                        break;
                    case "week":
                        shouldInclude = isSameWeek(expenseCal, now);
                        break;
                    case "month":
                        shouldInclude = (expenseCal.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                                        expenseCal.get(Calendar.MONTH) == now.get(Calendar.MONTH));
                        break;
                    case "year":
                        shouldInclude = (expenseCal.get(Calendar.YEAR) == now.get(Calendar.YEAR));
                        break;
                    default:
                        shouldInclude = true;
                        break;
                }

                if (!shouldInclude) continue;

                String periodKey;
                String periodTitle;

                switch (selectedPeriod) {
                    case "day":
                        periodKey = item.getDate();
                        periodTitle = formatDayTitle(expenseCal);
                        break;
                    case "week":
                        periodKey = getWeekKey(expenseCal);
                        periodTitle = formatWeekTitle(expenseCal);
                        break;
                    case "month":
                        // Group by weeks within current month - show weeks
                        periodKey = getWeekKey(expenseCal);
                        periodTitle = formatWeekTitle(expenseCal);
                        break;
                    case "year":
                        periodKey = String.format(Locale.getDefault(), "%04d-%02d", 
                            expenseCal.get(Calendar.YEAR), 
                            expenseCal.get(Calendar.MONTH) + 1);
                        periodTitle = formatMonthTitle(expenseCal);
                        break;
                    default:
                        periodKey = item.getDate();
                        periodTitle = formatDayTitle(expenseCal);
                        break;
                }

                PeriodGroup group = groupMap.get(periodKey);
                if (group == null) {
                    group = new PeriodGroup(periodKey, periodTitle, selectedPeriod);
                    groupMap.put(periodKey, group);
                }
                group.addExpenseItem(item);

            } catch (ParseException e) {
                // Skip invalid dates
            }
        }

        periodGroupList.addAll(groupMap.values());
        
        // Sort groups by date (most recent first)
        Collections.sort(periodGroupList, (g1, g2) -> {
            try {
                Date d1 = parsePeriodKey(g1.getPeriodKey());
                Date d2 = parsePeriodKey(g2.getPeriodKey());
                if (d1 != null && d2 != null) {
                    return d2.compareTo(d1); // Descending order
                }
            } catch (Exception e) {
                // If parsing fails, compare keys as strings
            }
            return g2.getPeriodKey().compareTo(g1.getPeriodKey());
        });
    }

    private boolean isSameDay(Calendar cal1, Calendar cal2) {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    private boolean isSameWeek(Calendar cal1, Calendar cal2) {
        String weekKey1 = getWeekKey(cal1);
        String weekKey2 = getWeekKey(cal2);
        return weekKey1.equals(weekKey2);
    }

    private Date parsePeriodKey(String key) {
        try {
            if (key.matches("\\d{4}-\\d{2}-\\d{2}")) {
                // Day format
                return dateFormat.parse(key);
            } else if (key.matches("\\d{4}-W\\d{2}")) {
                // Week format: YYYY-Www
                String[] parts = key.split("-W");
                int year = Integer.parseInt(parts[0]);
                int week = Integer.parseInt(parts[1]);
                Calendar cal = Calendar.getInstance();
                cal.set(Calendar.YEAR, year);
                cal.set(Calendar.WEEK_OF_YEAR, week);
                cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
                return cal.getTime();
            } else if (key.matches("\\d{4}-\\d{2}")) {
                // Month format
                return new SimpleDateFormat("yyyy-MM", Locale.getDefault()).parse(key);
            } else if (key.matches("\\d{4}")) {
                // Year format
                return new SimpleDateFormat("yyyy", Locale.getDefault()).parse(key);
            }
        } catch (Exception e) {
            // Ignore parsing errors
        }
        return null;
    }

    private String getWeekKey(Calendar cal) {
        // Calculate week starting from Monday
        Calendar weekStart = (Calendar) cal.clone();
        
        // Get day of week (1=Sunday, 2=Monday, ..., 7=Saturday)
        int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
        // Convert to Monday=1, Sunday=7
        int mondayOffset = (dayOfWeek == Calendar.SUNDAY) ? 6 : (dayOfWeek - Calendar.MONDAY);
        
        weekStart.add(Calendar.DAY_OF_MONTH, -mondayOffset);
        weekStart.set(Calendar.HOUR_OF_DAY, 0);
        weekStart.set(Calendar.MINUTE, 0);
        weekStart.set(Calendar.SECOND, 0);
        weekStart.set(Calendar.MILLISECOND, 0);

        int year = weekStart.get(Calendar.YEAR);
        int weekOfYear = weekStart.get(Calendar.WEEK_OF_YEAR);
        
        // Handle year boundary
        if (weekOfYear == 1 && weekStart.get(Calendar.MONTH) == Calendar.DECEMBER) {
            year++;
        }
        
        return String.format(Locale.getDefault(), "%04d-W%02d", year, weekOfYear);
    }

    private String formatDayTitle(Calendar cal) {
        String[] daysOfWeek = {"Chủ nhật", "Thứ 2", "Thứ 3", "Thứ 4", "Thứ 5", "Thứ 6", "Thứ 7"};
        int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1;
        if (dayOfWeek < 0) dayOfWeek = 6;
        SimpleDateFormat dateFormatter = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        return daysOfWeek[dayOfWeek] + ", " + dateFormatter.format(cal.getTime());
    }

    private String formatWeekTitle(Calendar cal) {
        Calendar weekStart = (Calendar) cal.clone();
        int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
        int mondayOffset = (dayOfWeek == Calendar.SUNDAY) ? 6 : (dayOfWeek - Calendar.MONDAY);
        weekStart.add(Calendar.DAY_OF_MONTH, -mondayOffset);
        
        Calendar weekEnd = (Calendar) weekStart.clone();
        weekEnd.add(Calendar.DAY_OF_MONTH, 6);
        
        SimpleDateFormat dateFormatter = new SimpleDateFormat("dd/MM", Locale.getDefault());
        String startDate = dateFormatter.format(weekStart.getTime());
        String endDate = dateFormatter.format(weekEnd.getTime());
        
        return String.format(Locale.getDefault(), "Tuần %d - %s đến %s", 
            weekStart.get(Calendar.WEEK_OF_YEAR), startDate, endDate);
    }

    private String formatMonthTitle(Calendar cal) {
        SimpleDateFormat monthFormatter = new SimpleDateFormat("MMMM yyyy", new Locale("vi", "VN"));
        return monthFormatter.format(cal.getTime());
    }

    private String formatYearTitle(Calendar cal) {
        return String.format(Locale.getDefault(), "Năm %d", cal.get(Calendar.YEAR));
    }

    private void calculateSummary() {
        // 1. Khoản tiền đã nhập vào = Tổng các hạn mức chi tiêu (từ chitieu_thang)
        long totalIncome = dbHelper.getTotalIncomeFromBudgets(currentUserId);

        // 2. Khoản tiền đã chi tiêu = Tổng các khoản chi tiêu (từ expense_item, filtered by period)
        long totalExpenses = 0;
        for (ExpenseItemModel item : expenseItemList) {
            // Only count items in the selected period
            if (isInSelectedPeriod(item)) {
                totalExpenses += item.getAmount();
            }
        }

        // 3. Khoản tiền còn lại = Khoản tiền đã nhập vào - Khoản tiền đã chi tiêu
        long balance = totalIncome - totalExpenses;

        // Format và hiển thị
        Locale localeVN = new Locale("vi", "VN");
        NumberFormat numberFormat = NumberFormat.getNumberInstance(localeVN);

        textIncome.setText(numberFormat.format(totalIncome) + " VND");
        textExpenses.setText(numberFormat.format(totalExpenses) + " VND");
        textBalanceAmount.setText(numberFormat.format(balance) + " VND");

        // Màu sắc cho balance
        if (balance >= 0) {
            textBalanceAmount.setTextColor(getResources().getColor(R.color.income_green));
        } else {
            textBalanceAmount.setTextColor(getResources().getColor(R.color.expense_red));
        }
    }

    private boolean isInSelectedPeriod(ExpenseItemModel item) {
        // For grouped view, we show all items but group them by period
        // So we always return true here, filtering is done in groupDataByPeriod
        return true;
    }

    /**
     * Cập nhật UI cho bottom navigation để highlight item được chọn
     */
    private void updateBottomNavigation(String selectedNav) {
        Log.d("TrangChuActivity", "updateBottomNavigation called with: " + selectedNav);
        
        if (navHome == null || navReport == null || navProfile == null || navSettings == null) {
            Log.e("TrangChuActivity", "Navigation views are null!");
            return; // Views chưa được khởi tạo
        }

        // Reset tất cả navigation items
        resetNavigationUI(navHome, R.drawable.nav_item_background, R.color.text_secondary);
        resetNavigationUI(navReport, R.drawable.nav_item_background, R.color.text_secondary);
        resetNavigationUI(navProfile, R.drawable.nav_item_background, R.color.text_secondary);
        resetNavigationUI(navSettings, R.drawable.nav_item_background, R.color.text_secondary);

        // Highlight item được chọn
        switch (selectedNav) {
            case "home":
                Log.d("TrangChuActivity", "Highlighting navHome");
                highlightNavigationUI(navHome, R.drawable.nav_item_selected, R.color.primary);
                break;
            case "report":
                highlightNavigationUI(navReport, R.drawable.nav_item_selected, R.color.primary);
                break;
            case "profile":
                highlightNavigationUI(navProfile, R.drawable.nav_item_selected, R.color.primary);
                break;
            case "settings":
                highlightNavigationUI(navSettings, R.drawable.nav_item_selected, R.color.primary);
                break;
        }
    }

    /**
     * Reset UI của một navigation item về trạng thái không được chọn
     */
    private void resetNavigationUI(LinearLayout navItem, int backgroundRes, int textColorRes) {
        if (navItem == null) return;
        
        navItem.setBackgroundResource(backgroundRes);
        
        // Tìm ImageView và TextView trong LinearLayout
        ImageView icon = null;
        TextView text = null;
        
        for (int i = 0; i < navItem.getChildCount(); i++) {
            View child = navItem.getChildAt(i);
            if (child instanceof ImageView) {
                icon = (ImageView) child;
            } else if (child instanceof TextView) {
                text = (TextView) child;
            }
        }
        
        if (icon != null) {
            icon.clearColorFilter();
            icon.setColorFilter(getResources().getColor(textColorRes, null));
        }
        if (text != null) {
            text.setTextColor(getResources().getColor(textColorRes, null));
        }
    }

    /**
     * Highlight UI của một navigation item khi được chọn
     */
    private void highlightNavigationUI(LinearLayout navItem, int backgroundRes, int textColorRes) {
        if (navItem == null) return;
        
        navItem.setBackgroundResource(backgroundRes);
        
        // Tìm ImageView và TextView trong LinearLayout
        ImageView icon = null;
        TextView text = null;
        
        for (int i = 0; i < navItem.getChildCount(); i++) {
            View child = navItem.getChildAt(i);
            if (child instanceof ImageView) {
                icon = (ImageView) child;
            } else if (child instanceof TextView) {
                text = (TextView) child;
            }
        }
        
        if (icon != null) {
            icon.clearColorFilter();
            icon.setColorFilter(getResources().getColor(textColorRes, null));
        }
        if (text != null) {
            text.setTextColor(getResources().getColor(textColorRes, null));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
        updateBottomNavigation("home");
        updateNotificationBadge();
    }

    private void updateNotificationBadge() {
        if (buttonNotifications != null && currentUserId != -1) {
            int unreadCount = dbHelper.getUnreadNotificationCount(currentUserId);
            // Có thể thêm badge vào icon nếu cần
            // Hiện tại chỉ cập nhật visibility
        }
    }

    private void generateSampleData() {
        if (currentUserId == -1) {
            Toast.makeText(this, getString(R.string.error_user_not_found), Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, getString(R.string.generating_sample_data), Toast.LENGTH_SHORT).show();
        int count = dbHelper.generateSampleExpenseData(currentUserId);
        
        if (count > 0) {
            Toast.makeText(this, getString(R.string.sample_data_created, count), Toast.LENGTH_LONG).show();
            loadData();
        } else {
            Toast.makeText(this, getString(R.string.sample_data_failed), Toast.LENGTH_LONG).show();
        }
    }
}

