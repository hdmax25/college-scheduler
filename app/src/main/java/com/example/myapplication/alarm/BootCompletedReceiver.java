package com.example.myapplication.alarm;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.example.myapplication.data.InMemoryRepository;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Menjadwalkan ulang seluruh alarm tenggat tugas setelah perangkat selesai restart atau aplikasi diperbarui.
 */
public class BootCompletedReceiver extends BroadcastReceiver {

    private static final ExecutorService BOOT_EXECUTOR = Executors.newSingleThreadExecutor();

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) {
            return;
        }
        String action = intent.getAction();
        if (!Intent.ACTION_BOOT_COMPLETED.equals(action) && !Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {
            return;
        }

        Context appContext = context.getApplicationContext();
        PendingResult pendingResult = goAsync();

        BOOT_EXECUTOR.execute(() -> {
            try {
                InMemoryRepository.init(appContext);
                DeadlineNotificationHelper.ensureNotificationChannel(appContext);
                DeadlineAlarmScheduler.rescheduleAllAssignmentAlarms(
                        appContext,
                        InMemoryRepository.getInstance().getAllAssignments()
                );
            } finally {
                pendingResult.finish();
            }
        });
    }
}
