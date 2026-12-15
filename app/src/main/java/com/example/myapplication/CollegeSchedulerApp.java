package com.example.myapplication;

import android.app.Application;

import com.example.myapplication.alarm.DeadlineAlarmScheduler;
import com.example.myapplication.alarm.DeadlineNotificationHelper;
import com.example.myapplication.data.InMemoryRepository;
import com.example.myapplication.util.DbExecutor;

/**
 * Kelas Application kustom untuk menginisialisasi {@link InMemoryRepository}
 * dengan Application Context serta memastikan channel notifikasi dan alarm tenggat tugas aktif.
 */
public class CollegeSchedulerApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        InMemoryRepository.init(this);
        DeadlineNotificationHelper.ensureNotificationChannel(this);
        DbExecutor.runAsync(
                () -> InMemoryRepository.getInstance().getAllAssignments(),
                assignments -> DeadlineAlarmScheduler.rescheduleAllAssignmentAlarms(this, assignments)
        );
    }
}
