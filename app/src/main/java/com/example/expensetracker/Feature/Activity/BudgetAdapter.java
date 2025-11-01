package com.example.expensetracker.Feature.Activity;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.Model.BudgetModel;
import com.example.expensetracker.R;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class BudgetAdapter extends RecyclerView.Adapter<BudgetAdapter.ViewHolder> {

    private Context context;
    private ArrayList<BudgetModel> budgetList;
    private OnBudgetClickListener listener;

    public interface OnBudgetClickListener {
        void onBudgetClick(BudgetModel budget);
        void onBudgetDelete(BudgetModel budget);
    }

    public BudgetAdapter(Context context, ArrayList<BudgetModel> budgetList, OnBudgetClickListener listener) {
        this.context = context;
        this.budgetList = budgetList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_budget, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BudgetModel budget = budgetList.get(position);
        
        NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.getDefault());
        
        // Set category name or "Tổng ngân sách"
        if (budget.getCategoryId() == null) {
            holder.textCategoryName.setText("Tổng ngân sách");
        } else {
            holder.textCategoryName.setText(budget.getCategoryName() != null ? budget.getCategoryName() : "Chưa xác định");
        }
        
        // Set period type
        String periodText = "";
        switch (budget.getPeriodType()) {
            case "month":
                periodText = "Tháng";
                break;
            case "week":
                periodText = "Tuần";
                break;
            case "year":
                periodText = "Năm";
                break;
        }
        holder.textPeriodType.setText(periodText);
        
        // Set amounts
        holder.textBudgetAmount.setText(numberFormat.format(budget.getBudgetAmount()) + " ₫");
        holder.textSpentAmount.setText(numberFormat.format(budget.getSpentAmount()) + " ₫");
        holder.textRemainingAmount.setText(numberFormat.format(budget.getRemainingAmount()) + " ₫");
        
        // Set percentage
        holder.textPercentage.setText(String.format(Locale.getDefault(), "%.1f%%", budget.getPercentageUsed()));
        
        // Set progress bar
        int progress = (int) Math.min(budget.getPercentageUsed(), 100f);
        holder.progressBar.setProgress(progress);
        
        // Set warning icon visibility
        if (budget.isExceeded() || budget.shouldAlert()) {
            holder.imageWarning.setVisibility(View.VISIBLE);
            if (budget.isExceeded()) {
                holder.imageWarning.setImageResource(R.drawable.ic_warning);
            } else {
                holder.imageWarning.setImageResource(R.drawable.ic_info);
            }
        } else {
            holder.imageWarning.setVisibility(View.GONE);
        }
        
        // Set active status
        if (!budget.isActive()) {
            holder.textStatus.setText("Đã tắt");
            holder.textStatus.setVisibility(View.VISIBLE);
        } else {
            holder.textStatus.setVisibility(View.GONE);
        }
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onBudgetClick(budget);
            }
        });
        
        holder.itemView.setOnLongClickListener(v -> {
            showDeleteDialog(budget);
            return true;
        });
    }

    private void showDeleteDialog(BudgetModel budget) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(context.getString(R.string.confirm_delete));
        String categoryName = budget.getCategoryId() == null ? context.getString(R.string.total_budget) : budget.getCategoryName();
        builder.setMessage(context.getString(R.string.confirm_delete_budget, categoryName));
        builder.setIcon(android.R.drawable.ic_dialog_alert);
        
        builder.setPositiveButton(context.getString(R.string.delete_button), (dialog, which) -> {
            if (listener != null) {
                listener.onBudgetDelete(budget);
            }
        });
        
        builder.setNegativeButton(context.getString(R.string.cancel), (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    @Override
    public int getItemCount() {
        return budgetList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textCategoryName;
        TextView textPeriodType;
        TextView textBudgetAmount;
        TextView textSpentAmount;
        TextView textRemainingAmount;
        TextView textPercentage;
        TextView textStatus;
        ProgressBar progressBar;
        ImageView imageWarning;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textCategoryName = itemView.findViewById(R.id.text_category_name);
            textPeriodType = itemView.findViewById(R.id.text_period_type);
            textBudgetAmount = itemView.findViewById(R.id.text_budget_amount);
            textSpentAmount = itemView.findViewById(R.id.text_spent_amount);
            textRemainingAmount = itemView.findViewById(R.id.text_remaining_amount);
            textPercentage = itemView.findViewById(R.id.text_percentage);
            textStatus = itemView.findViewById(R.id.text_status);
            progressBar = itemView.findViewById(R.id.progress_bar);
            imageWarning = itemView.findViewById(R.id.image_warning);
        }
    }
}

