package com.example.expensetracker.Feature.Activity;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.Model.NotificationModel;
import com.example.expensetracker.R;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {

    private Context context;
    private ArrayList<NotificationModel> notificationList;
    private OnNotificationClickListener listener;

    public interface OnNotificationClickListener {
        void onNotificationClick(NotificationModel notification);
    }

    public NotificationAdapter(Context context, ArrayList<NotificationModel> notificationList, OnNotificationClickListener listener) {
        this.context = context;
        this.notificationList = notificationList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_notification, parent, false);
        return new NotificationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        NotificationModel notification = notificationList.get(position);

        holder.tvTitle.setText(notification.getTitle());
        holder.tvMessage.setText(notification.getMessage());
        holder.tvAmount.setText(formatCurrency(notification.getAmount()));
        holder.tvBalance.setText("Số dư còn lại: " + formatCurrency(notification.getRemainingBalance()));
        holder.tvCategory.setText("Danh mục: " + notification.getCategoryName());
        holder.tvDate.setText(notification.getFormattedDate() + " - " + notification.getFormattedTime());
        
        if (notification.getDescription() != null && !notification.getDescription().isEmpty()) {
            holder.tvDescription.setText("Mô tả: " + notification.getDescription());
            holder.tvDescription.setVisibility(View.VISIBLE);
        } else {
            holder.tvDescription.setVisibility(View.GONE);
        }

        // Highlight unread notifications
        if (notification.isRead()) {
            holder.itemView.setAlpha(0.6f);
        } else {
            holder.itemView.setAlpha(1.0f);
            holder.viewIndicator.setVisibility(View.VISIBLE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onNotificationClick(notification);
            }
        });
    }

    @Override
    public int getItemCount() {
        return notificationList.size();
    }

    public static class NotificationViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvMessage, tvAmount, tvBalance, tvCategory, tvDate, tvDescription;
        View viewIndicator;

        public NotificationViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_notification_title);
            tvMessage = itemView.findViewById(R.id.tv_notification_message);
            tvAmount = itemView.findViewById(R.id.tv_notification_amount);
            tvBalance = itemView.findViewById(R.id.tv_notification_balance);
            tvCategory = itemView.findViewById(R.id.tv_notification_category);
            tvDate = itemView.findViewById(R.id.tv_notification_date);
            tvDescription = itemView.findViewById(R.id.tv_notification_description);
            viewIndicator = itemView.findViewById(R.id.view_unread_indicator);
        }
    }

    private String formatCurrency(long amount) {
        Locale localeVN = new Locale("vi", "VN");
        NumberFormat numberFormat = NumberFormat.getNumberInstance(localeVN);
        return numberFormat.format(amount) + " VND";
    }
}

