package com.example.expensetracker.Feature.Activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.Model.CategoryStatModel;
import com.example.expensetracker.R;
import com.example.expensetracker.db.DatabaseHelper;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.listener.OnChartValueSelectedListener;
import androidx.appcompat.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class CategoryStatisticsActivity extends AppCompatActivity {

    private PieChart pieChart;
    private RecyclerView recyclerViewCategories;
    private ImageView buttonBack;
    private TextView segmentDay, segmentWeek, segmentMonth, segmentYear;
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
        setContentView(R.layout.activity_category_statistics);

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
        setupPeriodSelector();
        loadCategoryStatistics();
    }

    private void initViews() {
        pieChart = findViewById(R.id.pie_chart);
        recyclerViewCategories = findViewById(R.id.recycler_view_categories);
        buttonBack = findViewById(R.id.button_back);
        segmentDay = findViewById(R.id.segment_day);
        segmentWeek = findViewById(R.id.segment_week);
        segmentMonth = findViewById(R.id.segment_month);
        segmentYear = findViewById(R.id.segment_year);

        buttonBack.setOnClickListener(v -> finish());
        categoryStatsList = new ArrayList<>();
    }

    private void setupChart() {
        pieChart.getDescription().setEnabled(false);
        pieChart.setUsePercentValues(true);
        pieChart.getLegend().setEnabled(false);
        pieChart.setExtraOffsets(20f, 20f, 20f, 20f);
        
        pieChart.setDrawEntryLabels(false);
        pieChart.setEntryLabelTextSize(0f);
        
        pieChart.setHighlightPerTapEnabled(true);
        
        pieChart.setOnChartValueSelectedListener(new OnChartValueSelectedListener() {
            @Override
            public void onValueSelected(com.github.mikephil.charting.data.Entry e, Highlight h) {
                if (e instanceof PieEntry) {
                    PieEntry pieEntry = (PieEntry) e;
                    int index = (int) h.getX();
                    
                    if (index >= 0 && index < categoryStatsList.size()) {
                        CategoryStatModel stat = categoryStatsList.get(index);
                        showCategoryDetailDialog(stat);
                    }
                }
            }

            @Override
            public void onNothingSelected() {
            }
        });
    }

    private void setupRecyclerView() {
        categoryStatAdapter = new CategoryStatAdapter(this, categoryStatsList);
        recyclerViewCategories.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewCategories.setAdapter(categoryStatAdapter);
    }

    private void setupPeriodSelector() {
        segmentDay.setOnClickListener(v -> selectPeriod("day"));
        segmentWeek.setOnClickListener(v -> selectPeriod("week"));
        segmentMonth.setOnClickListener(v -> selectPeriod("month"));
        segmentYear.setOnClickListener(v -> selectPeriod("year"));
        
        updatePeriodSelectorUI("month");
    }

    private void selectPeriod(String period) {
        selectedPeriod = period;
        updatePeriodSelectorUI(period);
        loadCategoryStatistics();
    }

    private void updatePeriodSelectorUI(String selectedPeriod) {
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
            updateChartColors();
        }

        if (categoryStatAdapter != null) {
            categoryStatAdapter.notifyDataSetChanged();
        }

        updateChart();
    }

    private void updateChartColors() {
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

    private void updateChart() {
        if (categoryStatsList.isEmpty()) {
            pieChart.clear();
            pieChart.invalidate();
            return;
        }

        List<PieEntry> entries = new ArrayList<>();

        for (CategoryStatModel stat : categoryStatsList) {
            entries.add(new PieEntry(stat.getPercentage(), stat.getCategoryName()));
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(getColorsList());
        
        dataSet.setDrawValues(false);
        dataSet.setValueTextSize(0f);
        
        dataSet.setSliceSpace(2f);
        dataSet.setSelectionShift(10f);

        PieData pieData = new PieData(dataSet);
        pieChart.setData(pieData);
        pieChart.invalidate();
        pieChart.animateY(1000);
    }

    private List<Integer> getColorsList() {
        List<Integer> colors = new ArrayList<>();
        for (CategoryStatModel stat : categoryStatsList) {
            colors.add(stat.getColor());
        }
        return colors;
    }

    private void showCategoryDetailDialog(CategoryStatModel stat) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(stat.getCategoryName());

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_category_detail, null);
        
        View colorIndicator = dialogView.findViewById(R.id.view_color_indicator);
        TextView textTotalAmount = dialogView.findViewById(R.id.text_total_amount);
        TextView textPercentage = dialogView.findViewById(R.id.text_percentage);
        TextView textExpenseCount = dialogView.findViewById(R.id.text_expense_count);

        colorIndicator.setBackgroundColor(stat.getColor());
        NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.getDefault());
        textTotalAmount.setText(numberFormat.format(stat.getTotalAmount()) + " ₫");
        textPercentage.setText(String.format(Locale.getDefault(), "%.1f%%", stat.getPercentage()));
        textExpenseCount.setText(stat.getExpenseCount() + " giao dịch");

        builder.setView(dialogView);
        builder.setPositiveButton(getString(R.string.close), null);
        builder.show();
    }
}

