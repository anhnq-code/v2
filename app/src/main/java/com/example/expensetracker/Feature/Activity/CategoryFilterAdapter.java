package com.example.expensetracker.Feature.Activity;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.Model.LoaichitieuModel;
import com.example.expensetracker.R;

import java.util.ArrayList;

public class CategoryFilterAdapter extends RecyclerView.Adapter<CategoryFilterAdapter.ViewHolder> {

    private Context context;
    private ArrayList<LoaichitieuModel> categoryList;
    private FilterModel filter;

    public CategoryFilterAdapter(Context context, ArrayList<LoaichitieuModel> categoryList, FilterModel filter) {
        this.context = context;
        this.categoryList = categoryList;
        this.filter = filter;
        
        if (filter.getCategoryIds() == null) {
            filter.setCategoryIds(new ArrayList<>());
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category_filter, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LoaichitieuModel category = categoryList.get(position);
        
        holder.textCategoryName.setText(category.getTenloaichitieu());
        holder.checkBox.setChecked(filter.getCategoryIds().contains(category.getId()));
        
        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (!filter.getCategoryIds().contains(category.getId())) {
                    filter.getCategoryIds().add(category.getId());
                }
            } else {
                filter.getCategoryIds().remove(Integer.valueOf(category.getId()));
            }
        });
    }

    @Override
    public int getItemCount() {
        return categoryList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkBox;
        TextView textCategoryName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.checkbox_category);
            textCategoryName = itemView.findViewById(R.id.text_category_name);
        }
    }
}

