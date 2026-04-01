package com.example.securebank3;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;

public class NotificationActionReceiver extends BroadcastReceiver {
    public static final String ACTION_ACKNOWLEDGE = "com.example.securebank3.ACTION_ACKNOWLEDGE";
    public static final int NOTIFICATION_ID = 101;
    public static final int REMINDER_NOTIFICATION_ID = 102;
    public static final String EXTRA_HANDLER_TOKEN = "extra_handler_token";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (ACTION_ACKNOWLEDGE.equals(intent.getAction())) {
            NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            
            // Dismiss the notification
            notificationManager.cancel(NOTIFICATION_ID);
            notificationManager.cancel(REMINDER_NOTIFICATION_ID);

            // Here you would also cancel the reminder task if using a static Handler
            // For simplicity in this example, we assume the notification is cleared.
        }
    }
}