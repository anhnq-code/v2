package com.example.expensetracker.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.expensetracker.Model.NotificationModel;
import com.example.expensetracker.R;
import com.example.expensetracker.TrangChuActivity;

import java.text.NumberFormat;
import java.util.Locale;

public class NotificationHelper {
    private static final String CHANNEL_ID = "expense_tracker_notifications";
    private static final String CHANNEL_NAME = "Thông báo chi tiêu";
    private static final String CHANNEL_DESCRIPTION = "Thông báo về các giao dịch chi tiêu mới";
    private static int notificationId = 1000;

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription(CHANNEL_DESCRIPTION);
            channel.enableLights(true);
            channel.enableVibration(true);

            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    public static void showExpenseNotification(Context context, NotificationModel notification) {
        createNotificationChannel(context);

        Intent intent = new Intent(context, TrangChuActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );

        Locale localeVN = new Locale("vi", "VN");
        NumberFormat numberFormat = NumberFormat.getNumberInstance(localeVN);

        String amountFormatted = numberFormat.format(notification.getAmount()) + " VND";
        String balanceFormatted = numberFormat.format(notification.getRemainingBalance()) + " VND";

        String bigText = "Danh mục: " + notification.getCategoryName() + "\n" +
                        "Ngày: " + notification.getFormattedDate() + "\n" +
                        "Mô tả: " + (notification.getDescription() != null && !notification.getDescription().isEmpty() 
                            ? notification.getDescription() : "Không có mô tả") + "\n" +
                        "Số dư còn lại: " + balanceFormatted;

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notifications)
            .setContentTitle(notification.getTitle())
            .setContentText("Đã trừ: " + amountFormatted)
            .setStyle(new NotificationCompat.BigTextStyle()
                .bigText(bigText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        if (notificationManager.areNotificationsEnabled()) {
            notificationManager.notify(notificationId++, builder.build());
        }
    }
}

