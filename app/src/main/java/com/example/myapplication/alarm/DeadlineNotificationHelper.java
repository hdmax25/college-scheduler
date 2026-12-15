package com.example.myapplication.alarm;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.myapplication.MainActivity;
import com.example.myapplication.R;
import com.example.myapplication.model.Assignment;
import com.example.myapplication.util.DateFormatUtils;

/**
 * Helper untuk membuat NotificationChannel khusus alarm tenggat tugas
 * dan menampilkan/membatalkan notifikasi alarm saat jam tenggat tiba.
 */
public final class DeadlineNotificationHelper {

    public static final String CHANNEL_ID = "assignment_deadline_alarm_channel";
    private static final int NOTIFICATION_ID_OFFSET = 10_000;
    private static final int ACTION_COMPLETE_REQUEST_CODE_OFFSET = 20_000;

    private DeadlineNotificationHelper() {
    }

    /**
     * Membuat atau memastikan NotificationChannel alarm tersedia pada Android 8.0+ (API 26+).
     */
    public static void ensureNotificationChannel(Context context) {
        if (context == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) {
            return;
        }
        if (manager.getNotificationChannel(CHANNEL_ID) != null) {
            return;
        }

        Uri alarmSound = getAlarmSoundUri();
        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notif_channel_deadline_name),
                NotificationManager.IMPORTANCE_HIGH
        );
        channel.setDescription(context.getString(R.string.notif_channel_deadline_desc));
        channel.enableVibration(true);
        channel.setVibrationPattern(new long[]{0, 500, 250, 500});
        channel.setSound(alarmSound, audioAttributes);
        channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);

        manager.createNotificationChannel(channel);
    }

    /**
     * Menampilkan notifikasi dengan suara alarm untuk tugas yang mencapai jam tenggatnya.
     */
    public static void showDeadlineNotification(Context context, Assignment assignment) {
        if (context == null || assignment == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        ensureNotificationChannel(context);

        int notificationId = toNotificationId(assignment.getId());
        String formattedDue = DateFormatUtils.formatDateTime(assignment.getDueDateTime());
        String title = context.getString(R.string.notif_deadline_title, assignment.getName());
        String body = assignment.getCourse() != null && !assignment.getCourse().trim().isEmpty()
                ? context.getString(R.string.notif_deadline_body_with_course, assignment.getCourse().trim(), formattedDue)
                : context.getString(R.string.notif_deadline_body_no_course, formattedDue);

        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.putExtra(MainActivity.EXTRA_OPEN_TAB, R.id.navigation_assignments);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentPendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Intent completeIntent = new Intent(context, DeadlineAlarmReceiver.class);
        completeIntent.setAction(DeadlineAlarmReceiver.ACTION_MARK_COMPLETE);
        completeIntent.putExtra(DeadlineAlarmReceiver.EXTRA_ASSIGNMENT_ID, assignment.getId());
        PendingIntent completePendingIntent = PendingIntent.getBroadcast(
                context,
                ACTION_COMPLETE_REQUEST_CODE_OFFSET + (int) assignment.getId(),
                completeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Notification notification = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_nav_assignments)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setSound(getAlarmSoundUri(), AudioManager.STREAM_ALARM)
                .setVibrate(new long[]{0, 500, 250, 500})
                .setAutoCancel(true)
                .setContentIntent(contentPendingIntent)
                .addAction(0, context.getString(R.string.notif_action_mark_complete), completePendingIntent)
                .build();

        // Ulangi bunyi alarm hingga pengguna membuka atau menutup notifikasi.
        notification.flags |= Notification.FLAG_INSISTENT;

        NotificationManagerCompat.from(context).notify(notificationId, notification);
    }

    /**
     * Menghapus notifikasi aktif untuk tugas tertentu jika sudah diselesaikan atau dihapus.
     */
    public static void cancelNotification(Context context, long assignmentId) {
        if (context == null || assignmentId <= 0) {
            return;
        }
        NotificationManagerCompat.from(context).cancel(toNotificationId(assignmentId));
    }

    private static int toNotificationId(long assignmentId) {
        return NOTIFICATION_ID_OFFSET + (int) (assignmentId & 0x7FFFFFFF);
    }

    private static Uri getAlarmSoundUri() {
        Uri alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
        if (alarmUri == null) {
            alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        }
        return alarmUri;
    }
}
