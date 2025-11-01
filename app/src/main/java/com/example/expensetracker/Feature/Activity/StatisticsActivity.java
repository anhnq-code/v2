package com.example.expensetracker.Feature.Activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.Model.ExpenseItemModel;
import com.example.expensetracker.Model.CategoryStatModel;
import com.example.expensetracker.R;
import com.example.expensetracker.db.DatabaseHelper;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.CombinedChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.CombinedData;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StatisticsActivity extends AppCompatActivity {

    private LineChart lineChart;
    private ImageView buttonBack;
    private TextView textPeriod;
    private RecyclerView recyclerViewCategories;
    private DatabaseHelper dbHelper;
    private int currentUserId = -1;
    private String selectedPeriod = "month";
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private ArrayList<CategoryStatModel> categoryStatsList;
    private CategoryStatAdapter categoryStatAdapter;

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(com.example.expensetracker.utils.LanguageHelper.wrapContext(base));
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        com.example.expensetracker.utils.ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        dbHelper = new DatabaseHelper(this);
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUserId = sharedPreferences.getInt("USER_ID", -1);

        if (currentUserId == -1) {
            Toast.makeText(this, "Lỗi: Không tìm thấy thông tin người dùng", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupChart();
        setupRecyclerView();
        loadChartData();
        loadCategoryStatistics();
        setupPeriodSelector();
    }

    private void initViews() {
        lineChart = findViewById(R.id.line_chart);
        buttonBack = findViewById(R.id.button_back);
        textPeriod = findViewById(R.id.text_period);
        recyclerViewCategories = findViewById(R.id.recycler_view_categories);

        buttonBack.setOnClickListener(v -> finish());
        categoryStatsList = new ArrayList<>();
    }

    public int getCurrentUserId() {
        return currentUserId;
    }

    public String getSelectedPeriod() {
        return selectedPeriod;
    }

    public DatabaseHelper getDbHelper() {
        return dbHelper;
    }

    public SimpleDateFormat getDateFormat() {
        return dateFormat;
    }

    private void setupChart() {
        lineChart.getDescription().setEnabled(false);
        lineChart.setTouchEnabled(true);
        lineChart.setDragEnabled(true);
        lineChart.setScaleEnabled(true);
        lineChart.setPinchZoom(true);
        lineChart.setBackgroundColor(getResources().getColor(R.color.white, null));
        
        lineChart.setExtraOffsets(20f, 20f, 30f, 30f);
        lineChart.setViewPortOffsets(0f, 0f, 0f, 0f);

        XAxis xAxis = lineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelRotationAngle(-45f);
        xAxis.setAvoidFirstLastClipping(true);
        xAxis.setSpaceMin(0.5f);
        xAxis.setSpaceMax(0.5f);
        xAxis.setDrawLabels(true);
        xAxis.setDrawAxisLine(true);
        xAxis.setDrawGridLines(true);
        xAxis.setTextColor(getResources().getColor(R.color.text_primary, null));
        xAxis.setTextSize(10f);
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return formatXAxisLabel((int) value);
            }
        });

        YAxis leftAxis = lineChart.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setSpaceTop(10f);
        leftAxis.setSpaceBottom(0f);
        leftAxis.setGranularity(1f);
        leftAxis.setDrawLabels(true);
        leftAxis.setDrawAxisLine(true);
        leftAxis.setDrawGridLines(true);
        leftAxis.setTextColor(getResources().getColor(R.color.text_primary, null));
        leftAxis.setTextSize(10f);
        leftAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.getDefault());
                numberFormat.setMaximumFractionDigits(0);
                if (value >= 1000000) {
                    return numberFormat.format(value / 1000000) + "M ₫";
                } else if (value >= 1000) {
                    return numberFormat.format(value / 1000) + "K ₫";
                }
                return numberFormat.format(value) + " ₫";
            }
        });

        lineChart.getAxisRight().setEnabled(false);
        lineChart.getLegend().setEnabled(false);
        lineChart.setExtraBottomOffset(20f);
        lineChart.setExtraTopOffset(20f);
        lineChart.setExtraLeftOffset(15f);
        lineChart.setExtraRightOffset(15f);
    }

    private void setupPeriodSelector() {
        TextView segmentDay = findViewById(R.id.segment_day);
        TextView segmentWeek = findViewById(R.id.segment_week);
        TextView segmentMonth = findViewById(R.id.segment_month);
        TextView segmentYear = findViewById(R.id.segment_year);

        segmentDay.setOnClickListener(v -> selectPeriod("day"));
        segmentWeek.setOnClickListener(v -> selectPeriod("week"));
        segmentMonth.setOnClickListener(v -> selectPeriod("month"));
        segmentYear.setOnClickListener(v -> selectPeriod("year"));

        updatePeriodSelectorUI("month");
    }

    private void selectPeriod(String period) {
        selectedPeriod = period;
        updatePeriodSelectorUI(period);
        loadChartData();
        loadCategoryStatistics();
    }

    private void updatePeriodSelectorUI(String selectedPeriod) {
        TextView segmentDay = findViewById(R.id.segment_day);
        TextView segmentWeek = findViewById(R.id.segment_week);
        TextView segmentMonth = findViewById(R.id.segment_month);
        TextView segmentYear = findViewById(R.id.segment_year);

        resetSegment(segmentDay);
        resetSegment(segmentWeek);
        resetSegment(segmentMonth);
        resetSegment(segmentYear);

        switch (selectedPeriod) {
            case "day":
                highlightSegment(segmentDay);
                break;
            case "week":
                highlightSegment(segmentWeek);
                break;
            case "month":
                highlightSegment(segmentMonth);
                break;
            case "year":
                highlightSegment(segmentYear);
                break;
        }
    }

    private void resetSegment(TextView segment) {
        segment.setBackgroundResource(R.drawable.segment_item_background);
        segment.setTextColor(getResources().getColor(R.color.text_secondary, null));
    }

    private void highlightSegment(TextView segment) {
        segment.setBackgroundResource(R.drawable.segment_item_selected);
        segment.setTextColor(getResources().getColor(R.color.white, null));
    }

    private void loadChartData() {
        Calendar now = Calendar.getInstance();
        List<String> allPeriods = generateAllPeriods(selectedPeriod, now);
        
        String startDate = "";
        String endDate = dateFormat.format(now.getTime());
        
        switch (selectedPeriod) {
            case "day":
                Calendar dayStart = (Calendar) now.clone();
                dayStart.add(Calendar.DAY_OF_MONTH, -6);
                startDate = dateFormat.format(dayStart.getTime());
                break;
            case "week":
                Calendar weekStart = (Calendar) now.clone();
                int dayOfWeek = now.get(Calendar.DAY_OF_WEEK);
                int mondayOffset = (dayOfWeek == Calendar.SUNDAY) ? 6 : (dayOfWeek - Calendar.MONDAY);
                weekStart.add(Calendar.DAY_OF_MONTH, -mondayOffset - (7 * 7));
                startDate = dateFormat.format(weekStart.getTime());
                break;
            case "month":
                now.set(Calendar.DAY_OF_MONTH, 1);
                now.add(Calendar.MONTH, -11);
                startDate = dateFormat.format(now.getTime());
                break;
            case "year":
                now.set(Calendar.DAY_OF_YEAR, 1);
                now.add(Calendar.YEAR, -4);
                startDate = dateFormat.format(now.getTime());
                break;
        }
        
        ArrayList<ExpenseItemModel> items = dbHelper.getExpensesByDateRange(currentUserId, startDate, endDate);
        if (items == null || items.isEmpty()) {
            lineChart.clear();
            lineChart.invalidate();
            return;
        }

        Map<String, Long> expenseByPeriod = new HashMap<>();
        
        for (String periodKey : allPeriods) {
            expenseByPeriod.put(periodKey, 0L);
        }

        for (ExpenseItemModel item : items) {
            try {
                Date expenseDate = dateFormat.parse(item.getDate());
                if (expenseDate == null) continue;

                Calendar expenseCal = Calendar.getInstance();
                expenseCal.setTime(expenseDate);

                String periodKey = getPeriodKey(expenseCal, selectedPeriod);

                if (periodKey != null && expenseByPeriod.containsKey(periodKey)) {
                    long amount = expenseByPeriod.get(periodKey);
                    expenseByPeriod.put(periodKey, amount + item.getAmount());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        List<Entry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>(expenseByPeriod.keySet());
        Collections.sort(labels);

        for (int i = 0; i < labels.size(); i++) {
            float amount = expenseByPeriod.get(labels.get(i)).floatValue();
            entries.add(new Entry(i, amount));
        }

        if (entries.isEmpty()) {
            lineChart.clear();
            lineChart.invalidate();
            return;
        }

        LineDataSet dataSet = new LineDataSet(entries, "Chi tiêu");
        dataSet.setColor(getResources().getColor(R.color.expense_red, null));
        dataSet.setCircleColor(getResources().getColor(R.color.expense_red, null));
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(4f);
        dataSet.setDrawCircleHole(false);
        dataSet.setValueTextSize(10f);
        dataSet.setValueTextColor(getResources().getColor(R.color.text_secondary, null));
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(getResources().getColor(R.color.expense_red, null));
        dataSet.setFillAlpha(50);
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.getDefault());
                numberFormat.setMaximumFractionDigits(0);
                return numberFormat.format(value) + " ₫";
            }
        });

        ArrayList<ILineDataSet> dataSets = new ArrayList<>();
        dataSets.add(dataSet);

        LineData lineData = new LineData(dataSets);
        lineChart.setData(lineData);
        lineChart.getXAxis().setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int index = (int) value;
                if (index >= 0 && index < labels.size()) {
                    return formatPeriodLabel(labels.get(index), selectedPeriod);
                }
                return "";
            }
        });
        
        lineChart.fitScreen();
        lineChart.notifyDataSetChanged();
        lineChart.invalidate();
    }

    private String getPeriodKey(Calendar cal, String period) {
        switch (period) {
            case "day":
                return dateFormat.format(cal.getTime());
            case "week":
                return getWeekKey(cal);
            case "month":
                return String.format(Locale.getDefault(), "%04d-%02d",
                        cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1);
            case "year":
                return String.valueOf(cal.get(Calendar.YEAR));
            default:
                return null;
        }
    }

    private String getWeekKey(Calendar cal) {
        Calendar weekStart = (Calendar) cal.clone();
        int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
        int mondayOffset = (dayOfWeek == Calendar.SUNDAY) ? 6 : (dayOfWeek - Calendar.MONDAY);
        weekStart.add(Calendar.DAY_OF_MONTH, -mondayOffset);

        int year = weekStart.get(Calendar.YEAR);
        int weekOfYear = weekStart.get(Calendar.WEEK_OF_YEAR);

        if (weekOfYear == 1 && weekStart.get(Calendar.MONTH) == Calendar.DECEMBER) {
            year++;
        }

        return String.format(Locale.getDefault(), "%04d-W%02d", year, weekOfYear);
    }

    private List<String> generateAllPeriods(String period, Calendar now) {
        List<String> periods = new ArrayList<>();
        Calendar cal = Calendar.getInstance();

        switch (period) {
            case "day":
                for (int i = 6; i >= 0; i--) {
                    cal.setTime(now.getTime());
                    cal.add(Calendar.DAY_OF_MONTH, -i);
                    periods.add(dateFormat.format(cal.getTime()));
                }
                break;
            case "week":
                for (int i = 7; i >= 0; i--) {
                    cal.setTime(now.getTime());
                    cal.add(Calendar.WEEK_OF_YEAR, -i);
                    periods.add(getWeekKey(cal));
                }
                break;
            case "month":
                for (int i = 11; i >= 0; i--) {
                    cal.setTime(now.getTime());
                    cal.add(Calendar.MONTH, -i);
                    periods.add(String.format(Locale.getDefault(), "%04d-%02d",
                            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1));
                }
                break;
            case "year":
                int currentYear = now.get(Calendar.YEAR);
                for (int i = 4; i >= 0; i--) {
                    periods.add(String.valueOf(currentYear - i));
                }
                break;
        }
        return periods;
    }

    private String formatPeriodLabel(String periodKey, String period) {
        try {
            switch (period) {
                case "day":
                    Date date = dateFormat.parse(periodKey);
                    SimpleDateFormat displayFormat = new SimpleDateFormat("dd/MM", Locale.getDefault());
                    return displayFormat.format(date);
                case "week":
                    return "Tuần " + periodKey.substring(periodKey.indexOf("W") + 1);
                case "month":
                    String[] parts = periodKey.split("-");
                    return parts[1] + "/" + parts[0];
                case "year":
                    return periodKey;
                default:
                    return periodKey;
            }
        } catch (Exception e) {
            return periodKey;
        }
    }

    private String formatXAxisLabel(int index) {
        return "";
    }
    
    private void setupRecyclerView() {
        categoryStatAdapter = new CategoryStatAdapter(this, categoryStatsList);
        recyclerViewCategories.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewCategories.setAdapter(categoryStatAdapter);
    }
    
    private void loadCategoryStatistics() {
        Calendar now = Calendar.getInstance();
        String startDate = "";
        String endDate = dateFormat.format(now.getTime());

        switch (selectedPeriod) {
            case "day":
                startDate = dateFormat.format(now.getTime());
                break;
            case "week":
                Calendar weekStart = (Calendar) now.clone();
                int dayOfWeek = now.get(Calendar.DAY_OF_WEEK);
                int mondayOffset = (dayOfWeek == Calendar.SUNDAY) ? 6 : (dayOfWeek - Calendar.MONDAY);
                weekStart.add(Calendar.DAY_OF_MONTH, -mondayOffset);
                startDate = dateFormat.format(weekStart.getTime());
                break;
            case "month":
                now.set(Calendar.DAY_OF_MONTH, 1);
                startDate = dateFormat.format(now.getTime());
                break;
            case "year":
                now.set(Calendar.DAY_OF_YEAR, 1);
                startDate = dateFormat.format(now.getTime());
                break;
        }

        categoryStatsList.clear();
        ArrayList<CategoryStatModel> stats = dbHelper.getCategoryStatistics(currentUserId, startDate, endDate);
        
        if (stats != null && !stats.isEmpty()) {
            categoryStatsList.addAll(stats);
            updateCategoryColors();
        }

        if (categoryStatAdapter != null) {
            categoryStatAdapter.notifyDataSetChanged();
        }
    }
    
    private void updateCategoryColors() {
        int[] colors = {
            getResources().getColor(R.color.food_color, null),
            getResources().getColor(R.color.transport_color, null),
            getResources().getColor(R.color.entertainment_color, null),
            getResources().getColor(R.color.shopping_color, null),
            getResources().getColor(R.color.health_color, null),
            getResources().getColor(R.color.education_color, null),
            getResources().getColor(R.color.bills_color, null),
            getResources().getColor(R.color.other_color, null),
            getResources().getColor(R.color.primary, null),
            getResources().getColor(R.color.expense_red, null)
        };

        for (int i = 0; i < categoryStatsList.size(); i++) {
            categoryStatsList.get(i).setColor(colors[i % colors.length]);
        }
    }
}

