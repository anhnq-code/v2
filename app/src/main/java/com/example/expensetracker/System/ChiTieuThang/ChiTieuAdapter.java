package com.example.expensetracker.System.ChiTieuThang;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.Model.ChitieuModel;
import com.example.expensetracker.R;

import java.util.ArrayList;
import java.util.Locale;

import java.text.NumberFormat;

public class ChiTieuAdapter extends RecyclerView.Adapter<ChiTieuAdapter.ViewHolder> {

    private Context context;
    private ArrayList<ChitieuModel> ChiTieuList;

    public ChiTieuAdapter(Context context, ArrayList<ChitieuModel> ChiTieuList) {
        this.context = context;
        this.ChiTieuList = ChiTieuList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Sử dụng layout item_expense_simple.xml mà chúng ta đã thống nhất
        View view = LayoutInflater.from(context).inflate(R.layout.item_chitieuthang, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChitieuModel model = ChiTieuList.get(position);
        holder.TenChitieu.setText(model.getTenchitieu());
        holder.Mota.setText(model.getMota());

        // Lấy số tiền
        double soTien = model.getSotien();

        // Tạo Locale Việt Nam để định dạng dấu chấm ('.')
        Locale localeVN = new Locale("vi", "VN");
        NumberFormat numberFormat = NumberFormat.getNumberInstance(localeVN);

        // Định dạng số tiền và gán vào TextView
        String soTienFormatted = numberFormat.format(soTien);
        holder.Sotien.setText(soTienFormatted + " VND");

        holder.Han.setText(model.getNgaytao());
    }

    @Override
    public int getItemCount() {
        return ChiTieuList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView TenChitieu, Mota, Sotien, Han;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            TenChitieu = itemView.findViewById(R.id.text_item_tenchitieu);
            Mota = itemView.findViewById(R.id.text_item_mota);
            Sotien = itemView.findViewById(R.id.text_item_sotien);
            Han = itemView.findViewById(R.id.text_item_ngaytao);
        }
    }
}