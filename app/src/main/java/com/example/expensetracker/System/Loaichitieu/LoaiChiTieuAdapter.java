// File: LoaiChiTieuAdapter.java
package com.example.expensetracker.System.Loaichitieu;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.expensetracker.Model.LoaichitieuModel;
import com.example.expensetracker.R;

import java.util.ArrayList;

public class LoaiChiTieuAdapter extends RecyclerView.Adapter<LoaiChiTieuAdapter.ViewHolder> {

    private Context context;
    private ArrayList<LoaichitieuModel> loaiChiTieuList;

    public LoaiChiTieuAdapter(Context context, ArrayList<LoaichitieuModel> loaiChiTieuList) {
        this.context = context;
        this.loaiChiTieuList = loaiChiTieuList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_loaichitieu, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LoaichitieuModel model = loaiChiTieuList.get(position);
        holder.textItemType.setText(model.getTenloaichitieu());
        holder.textItemDescription.setText(model.getMotaloaichitieu());
    }

    @Override
    public int getItemCount() {
        return loaiChiTieuList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textItemType, textItemDescription;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textItemType = itemView.findViewById(R.id.text_item_type);
            textItemDescription = itemView.findViewById(R.id.text_item_description);
        }
    }
}