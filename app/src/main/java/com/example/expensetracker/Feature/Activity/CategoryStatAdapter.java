package com.example.expensetracker.Feature.Activity;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.Model.CategoryStatModel;
import com.example.expensetracker.R;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class CategoryStatAdapter extends RecyclerView.Adapter<CategoryStatAdapter.ViewHolder> {

    private Context context;
    private ArrayList<CategoryStatModel> categoryStatsList;

    public CategoryStatAdapter(Context context, ArrayList<CategoryStatModel> categoryStatsList) {
        this.context = context;
        this.categoryStatsList = categoryStatsList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category_stat, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategoryStatModel stat = categoryStatsList.get(position);
        NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.getDefault());

        holder.textCategoryName.setText(stat.getCategoryName());
        holder.textAmount.setText(numberFormat.format(stat.getTotalAmount()) + " ₫");
        holder.textPercentage.setText(String.format(Locale.getDefault(), "%.1f%%", stat.getPercentage()));
        holder.textExpenseCount.setText(stat.getExpenseCount() + " giao dịch");

        int progress = (int) stat.getPercentage();
        holder.progressBar.setProgress(progress);
        holder.progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(stat.getColor()));

        // Set category color indicator
        holder.viewColorIndicator.setBackgroundColor(stat.getColor());
    }

    @Override
    public int getItemCount() {
        return categoryStatsList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        View viewColorIndicator;
        TextView textCategoryName;
        TextView textAmount;
        TextView textPercentage;
        TextView textExpenseCount;
        ProgressBar progressBar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            viewColorIndicator = itemView.findViewById(R.id.view_color_indicator);
            textCategoryName = itemView.findViewById(R.id.text_category_name);
            textAmount = itemView.findViewById(R.id.text_amount);
            textPercentage = itemView.findViewById(R.id.text_percentage);
            textExpenseCount = itemView.findViewById(R.id.text_expense_count);
            progressBar = itemView.findViewById(R.id.progress_bar);
        }
    }
}

