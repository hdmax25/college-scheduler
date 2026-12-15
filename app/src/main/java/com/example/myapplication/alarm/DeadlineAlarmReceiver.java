package com.example.myapplication.alarm;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.example.myapplication.data.InMemoryRepository;
import com.example.myapplication.model.Assignment;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * BroadcastReceiver yang menerima pemicu alarm tenggat tugas dan aksi "Tandai Selesai" dari notifikasi.
 */
public class DeadlineAlarmReceiver extends BroadcastReceiver {

    public static final String ACTION_TRIGGER_ALARM = "com.example.myapplication.action.TRIGGER_DEADLINE_ALARM";
    public static final String ACTION_MARK_COMPLETE = "com.example.myapplication.action.MARK_ASSIGNMENT_COMPLETE";
    public static final String EXTRA_ASSIGNMENT_ID = "extra_assignment_id";

    private static final ExecutorService RECEIVER_EXECUTOR = Executors.newSingleThreadExecutor();

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) {
            return;
        }
        long assignmentId = intent.getLongExtra(EXTRA_ASSIGNMENT_ID, -1L);
        if (assignmentId <= 0) {
            return;
        }

        String action = intent.getAction();
        Context appContext = context.getApplicationContext();
        PendingResult pendingResult = goAsync();

        RECEIVER_EXECUTOR.execute(() -> {
            try {
                InMemoryRepository.init(appContext);
                InMemoryRepository repo = InMemoryRepository.getInstance();

                if (ACTION_MARK_COMPLETE.equals(action)) {
                    repo.setAssignmentCompleted(assignmentId, true);
                    DeadlineNotificationHelper.cancelNotification(appContext, assignmentId);
                    return;
                }

                Assignment assignment = repo.getAssignmentById(assignmentId);
                if (assignment != null && !assignment.isCompleted()) {
                    DeadlineNotificationHelper.showDeadlineNotification(appContext, assignment);
                }
            } finally {
                pendingResult.finish();
            }
        });
    }
}
