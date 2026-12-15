package com.example.myapplication.alarm;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.example.myapplication.model.Assignment;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Mengelola penjadwalan dan pembatalan alarm tenggat tugas menggunakan {@link AlarmManager}.
 */
public final class DeadlineAlarmScheduler {

    private static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm";

    private DeadlineAlarmScheduler() {
    }

    /**
     * Mengubah string tenggat ("yyyy-MM-dd HH:mm") menjadi epoch millis, atau -1 jika tidak valid.
     */
    public static long parseDueDateTimeMillis(String rawDueDateTime) {
        if (rawDueDateTime == null || rawDueDateTime.trim().isEmpty()) {
            return -1L;
        }
        SimpleDateFormat format = new SimpleDateFormat(DATE_TIME_PATTERN, Locale.getDefault());
        format.setLenient(false);
        try {
            Date date = format.parse(rawDueDateTime.trim());
            return date != null ? date.getTime() : -1L;
        } catch (ParseException e) {
            return -1L;
        }
    }

    /**
     * Menjadwalkan alarm untuk satu tugas jika belum selesai dan waktu tenggat masih di masa depan.
     * Jika sudah selesai atau waktunya lewat, alarm yang ada dibatalkan.
     */
    public static void scheduleAssignmentAlarm(Context context, Assignment assignment) {
        if (context == null || assignment == null || assignment.getId() <= 0) {
            return;
        }
        if (assignment.isCompleted()) {
            cancelAssignmentAlarm(context, assignment.getId());
            return;
        }

        long triggerAtMillis = parseDueDateTimeMillis(assignment.getDueDateTime());
        if (triggerAtMillis <= System.currentTimeMillis()) {
            cancelAssignmentAlarm(context, assignment.getId());
            return;
        }

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }

        PendingIntent pendingIntent = buildAlarmPendingIntent(context, assignment.getId(), PendingIntent.FLAG_UPDATE_CURRENT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        }
    }

    /**
     * Membatalkan alarm dan notifikasi untuk tugas tertentu.
     */
    public static void cancelAssignmentAlarm(Context context, long assignmentId) {
        if (context == null || assignmentId <= 0) {
            return;
        }
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            PendingIntent pendingIntent = buildAlarmPendingIntent(context, assignmentId, PendingIntent.FLAG_NO_CREATE);
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent);
                pendingIntent.cancel();
            }
        }
        DeadlineNotificationHelper.cancelNotification(context, assignmentId);
    }

    /**
     * Menjadwalkan ulang seluruh alarm tugas yang aktif (dipanggil saat boot atau inisialisasi).
     */
    public static void rescheduleAllAssignmentAlarms(Context context, List<Assignment> assignments) {
        if (context == null || assignments == null) {
            return;
        }
        for (Assignment assignment : assignments) {
            scheduleAssignmentAlarm(context, assignment);
        }
    }

    private static PendingIntent buildAlarmPendingIntent(Context context, long assignmentId, int baseFlag) {
        Intent intent = new Intent(context, DeadlineAlarmReceiver.class);
        intent.setAction(DeadlineAlarmReceiver.ACTION_TRIGGER_ALARM);
        intent.putExtra(DeadlineAlarmReceiver.EXTRA_ASSIGNMENT_ID, assignmentId);
        int requestCode = (int) (assignmentId & 0x7FFFFFFF);
        return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                baseFlag | PendingIntent.FLAG_IMMUTABLE
        );
    }
}
