package com.example.expensetracker.Feature.Activity.KhoanChiTieu;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.Model.ExpenseItemModel;
import com.example.expensetracker.Model.PeriodGroup;
import com.example.expensetracker.R;

import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class PeriodGroupAdapter extends RecyclerView.Adapter<PeriodGroupAdapter.PeriodGroupViewHolder> {

    private Context context;
    private ArrayList<PeriodGroup> periodGroupList;
    private OnExpenseItemClickListener listener;

    public interface OnExpenseItemClickListener {
        void onExpenseItemClick(ExpenseItemModel expenseItem);
    }

    public PeriodGroupAdapter(Context context, ArrayList<PeriodGroup> periodGroupList, OnExpenseItemClickListener listener) {
        this.context = context;
        this.periodGroupList = periodGroupList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PeriodGroupViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_period_group_header, parent, false);
        return new PeriodGroupViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PeriodGroupViewHolder holder, int position) {
        PeriodGroup group = periodGroupList.get(position);
        
        holder.tvPeriodTitle.setText(group.getPeriodTitle());
        holder.tvItemCount.setText(String.format("%d giao dịch", group.getItemCount()));
        holder.tvTotalAmount.setText(formatCurrency(group.getTotalAmount()));
        
        // Set expand/collapse icon
        if (group.isExpanded()) {
            holder.ivExpand.setRotation(180f);
            holder.recyclerExpenses.setVisibility(View.VISIBLE);
        } else {
            holder.ivExpand.setRotation(0f);
            holder.recyclerExpenses.setVisibility(View.GONE);
        }

        // Setup child RecyclerView
        // If period type is week or month, show days within week
        if (("week".equals(group.getPeriodType()) || "month".equals(group.getPeriodType())) && group.isExpanded()) {
            // Group expenses by day within this week
            ArrayList<PeriodGroup> dayGroups = groupByDays(group.getExpenseItems(), group.getPeriodKey());
            PeriodGroupAdapter dayAdapter = new PeriodGroupAdapter(context, dayGroups, listener);
            holder.recyclerExpenses.setLayoutManager(new LinearLayoutManager(context));
            holder.recyclerExpenses.setAdapter(dayAdapter);
        } else {
            // Show expense items directly
            DanhSachKhoanChiTieuAdapter childAdapter = new DanhSachKhoanChiTieuAdapter(
                context, 
                group.getExpenseItems(), 
                expenseItem -> {
                    if (listener != null) {
                        listener.onExpenseItemClick(expenseItem);
                    }
                }
            );
            holder.recyclerExpenses.setLayoutManager(new LinearLayoutManager(context));
            holder.recyclerExpenses.setAdapter(childAdapter);
        }

        // Toggle expand/collapse on header click
        holder.itemView.setOnClickListener(v -> {
            group.toggleExpanded();
            notifyItemChanged(position);
        });
    }

    @Override
    public int getItemCount() {
        return periodGroupList.size();
    }

    public static class PeriodGroupViewHolder extends RecyclerView.ViewHolder {
        TextView tvPeriodTitle, tvItemCount, tvTotalAmount;
        ImageView ivExpand;
        RecyclerView recyclerExpenses;

        public PeriodGroupViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPeriodTitle = itemView.findViewById(R.id.tv_period_title);
            tvItemCount = itemView.findViewById(R.id.tv_item_count);
            tvTotalAmount = itemView.findViewById(R.id.tv_total_amount);
            ivExpand = itemView.findViewById(R.id.iv_expand);
            recyclerExpenses = itemView.findViewById(R.id.recycler_expenses);
        }
    }

    private String formatCurrency(long amount) {
        Locale localeVN = new Locale("vi", "VN");
        NumberFormat numberFormat = NumberFormat.getNumberInstance(localeVN);
        return numberFormat.format(amount) + " VND";
    }

    private ArrayList<PeriodGroup> groupByDays(ArrayList<ExpenseItemModel> items, String weekKey) {
        HashMap<String, PeriodGroup> dayMap = new HashMap<>();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String[] daysOfWeek = {"Chủ nhật", "Thứ 2", "Thứ 3", "Thứ 4", "Thứ 5", "Thứ 6", "Thứ 7"};

        for (ExpenseItemModel item : items) {
            try {
                Date expenseDate = dateFormat.parse(item.getDate());
                if (expenseDate == null) continue;

                Calendar cal = Calendar.getInstance();
                cal.setTime(expenseDate);

                String dayKey = item.getDate();
                int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1;
                if (dayOfWeek < 0) dayOfWeek = 6;
                String dayTitle = daysOfWeek[dayOfWeek] + ", " + 
                    new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(expenseDate);

                PeriodGroup dayGroup = dayMap.get(dayKey);
                if (dayGroup == null) {
                    dayGroup = new PeriodGroup(dayKey, dayTitle, "day");
                    dayMap.put(dayKey, dayGroup);
                }
                dayGroup.addExpenseItem(item);
            } catch (ParseException e) {
                // Skip invalid dates
            }
        }

        ArrayList<PeriodGroup> dayGroups = new ArrayList<>(dayMap.values());
        
        // Sort by date (most recent first)
        Collections.sort(dayGroups, (g1, g2) -> {
            try {
                Date d1 = dateFormat.parse(g1.getPeriodKey());
                Date d2 = dateFormat.parse(g2.getPeriodKey());
                if (d1 != null && d2 != null) {
                    return d2.compareTo(d1); // Descending order
                }
            } catch (Exception e) {
                // Ignore
            }
            return g2.getPeriodKey().compareTo(g1.getPeriodKey());
        });

        return dayGroups;
    }
}

