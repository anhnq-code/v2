package com.example.expensetracker.Feature.Activity.KhoanChiTieu;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.Model.ExpenseItemModel;
import com.example.expensetracker.R;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class DanhSachKhoanChiTieuAdapter extends RecyclerView.Adapter<DanhSachKhoanChiTieuAdapter.DanhSachKhoanChiTieuViewHolder> {

    private Context context;
    private ArrayList<ExpenseItemModel> expenseItemList;
    private OnExpenseItemClickListener listener;

    public interface OnExpenseItemClickListener {
        void onExpenseItemClick(ExpenseItemModel expenseItem);
    }

    public DanhSachKhoanChiTieuAdapter(Context context, ArrayList<ExpenseItemModel> expenseItemList, OnExpenseItemClickListener listener) {
        this.context = context;
        this.expenseItemList = expenseItemList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DanhSachKhoanChiTieuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_expense_item, parent, false);
        return new DanhSachKhoanChiTieuViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DanhSachKhoanChiTieuViewHolder holder, int position) {
        ExpenseItemModel expenseItem = expenseItemList.get(position);
        
        holder.tvExpenseName.setText(expenseItem.getName());
        holder.tvExpenseCategory.setText(expenseItem.getCategoryName());
        holder.tvExpenseAmount.setText(formatCurrency(expenseItem.getAmount()));
        holder.tvExpenseDate.setText(formatDate(expenseItem.getDate()));
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onExpenseItemClick(expenseItem);
            }
        });
    }

    @Override
    public int getItemCount() {
        return expenseItemList.size();
    }

    public static class DanhSachKhoanChiTieuViewHolder extends RecyclerView.ViewHolder {
        TextView tvExpenseName, tvExpenseCategory, tvExpenseAmount, tvExpenseDate;

        public DanhSachKhoanChiTieuViewHolder(@NonNull View itemView) {
            super(itemView);
            tvExpenseName = itemView.findViewById(R.id.tv_expense_name);
            tvExpenseCategory = itemView.findViewById(R.id.tv_expense_category);
            tvExpenseAmount = itemView.findViewById(R.id.tv_expense_amount);
            tvExpenseDate = itemView.findViewById(R.id.tv_expense_date);
        }
    }

    private String formatCurrency(long amount) {
        return String.format(Locale.getDefault(), "%,d VND", amount);
    }

    private String formatDate(String dateStr) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date date = inputFormat.parse(dateStr);
            return outputFormat.format(date);
        } catch (ParseException e) {
            return dateStr;
        }
    }
}
