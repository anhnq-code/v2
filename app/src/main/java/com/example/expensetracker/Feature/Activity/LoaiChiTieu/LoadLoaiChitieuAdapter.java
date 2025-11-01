package com.example.expensetracker.Feature.Activity.LoaiChiTieu;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.Feature.Activity.ChiTieu.LoadChitieuAdapter;
import com.example.expensetracker.Model.ChitieuModel;
import com.example.expensetracker.Model.LoaichitieuModel;
import com.example.expensetracker.R;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class LoadLoaiChitieuAdapter extends RecyclerView.Adapter<LoadLoaiChitieuAdapter.ViewHolder> {
    private Context context;
    private final ArrayList<LoaichitieuModel> LoaiChiTieuList;
    private OnItemClickListener mListener;
    private OnDeleteClickListener mDeleteListener;

    public interface OnItemClickListener {
        void onItemClick(LoaichitieuModel loaichitieuModel);
    }

    public interface OnDeleteClickListener {
        void onDeleteClick(LoaichitieuModel loaichitieuModel);
    }

    public LoadLoaiChitieuAdapter(Context context, ArrayList<LoaichitieuModel> LoaiChiTieuList, OnItemClickListener listener) {
        this.context = context;
        this.LoaiChiTieuList = LoaiChiTieuList;
        this.mListener = listener;
    }

    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        this.mDeleteListener = listener;
    }

    @NonNull
    @Override
    public LoadLoaiChitieuAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_loaichitieusua, parent, false);
        return new LoadLoaiChitieuAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LoadLoaiChitieuAdapter.ViewHolder holder, int position) {
        LoaichitieuModel model = LoaiChiTieuList.get(position);
        holder.TenLoaiChiTieu.setText(model.getTenloaichitieu());
        holder.MoTa.setText(model.getMotaloaichitieu());
    }

    @Override
    public int getItemCount() {
        return LoaiChiTieuList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView TenLoaiChiTieu, MoTa;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            TenLoaiChiTieu = itemView.findViewById(R.id.text_item_type);
            MoTa = itemView.findViewById(R.id.text_item_description);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION && mListener != null) {
                        mListener.onItemClick(LoaiChiTieuList.get(position));
                    }
                }
            });

            itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION && mDeleteListener != null) {
                        mDeleteListener.onDeleteClick(LoaiChiTieuList.get(position));
                        return true;
                    }
                    return false;
                }
            });
        }
    }
}