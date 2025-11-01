package com.example.expensetracker.Feature.Activity.ChiTieu;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.Model.ChitieuModel;
import com.example.expensetracker.R;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class LoadChitieuAdapter extends RecyclerView.Adapter<LoadChitieuAdapter.ViewHolder> {

    private Context context;
    private ArrayList<ChitieuModel> ChiTieuList;
    private OnItemClickListener mListener;
    private OnDeleteClickListener mDeleteListener;

    public interface OnItemClickListener {
        void onItemClick(ChitieuModel chitieuModel);
    }

    public interface OnDeleteClickListener {
        void onDeleteClick(ChitieuModel chitieuModel);
    }

    public LoadChitieuAdapter(Context context, ArrayList<ChitieuModel> ChiTieuList, OnItemClickListener listener) {
        this.context = context;
        this.ChiTieuList = ChiTieuList;
        this.mListener = listener;
    }

    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        this.mDeleteListener = listener;
    }

    @NonNull
    @Override
    public LoadChitieuAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_loadchitieulist, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LoadChitieuAdapter.ViewHolder holder, int position) {
        ChitieuModel model = ChiTieuList.get(position);
        holder.TenChitieu.setText(model.getTenchitieu());

        double soTien = model.getSotien();
        Locale localeVN = new Locale("vi", "VN");
        NumberFormat numberFormat = NumberFormat.getNumberInstance(localeVN);

        String soTienFormatted = numberFormat.format(soTien);
        holder.Sotien.setText(soTienFormatted + " VND");
    }

    @Override
    public int getItemCount() {
        return ChiTieuList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView TenChitieu, Sotien;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            TenChitieu = itemView.findViewById(R.id.item_title);
            Sotien = itemView.findViewById(R.id.item_description);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION && mListener != null) {
                        mListener.onItemClick(ChiTieuList.get(position));
                    }
                }
            });

            itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION && mDeleteListener != null) {
                        mDeleteListener.onDeleteClick(ChiTieuList.get(position));
                        return true;
                    }
                    return false;
                }
            });
        }
    }
}