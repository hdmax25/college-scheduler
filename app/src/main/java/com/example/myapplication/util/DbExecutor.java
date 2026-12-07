package com.example.myapplication.util;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Helper eksekusi asinkron sederhana agar operasi SQLite berjalan di background thread
 * (single-thread executor untuk menjaga urutan operasi DB) dan hasilnya dikembalikan ke main thread.
 */
public final class DbExecutor {

    public interface ResultCallback<T> {
        void onResult(T result);
    }

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private DbExecutor() {
    }

    public static void execute(Runnable task) {
        IO_EXECUTOR.execute(task);
    }

    public static void postToMain(Runnable task) {
        MAIN_HANDLER.post(task);
    }

    public static <T> void runAsync(Callable<T> backgroundTask, ResultCallback<T> onSuccess) {
        IO_EXECUTOR.execute(() -> {
            final T result;
            try {
                result = backgroundTask.call();
            } catch (Exception e) {
                throw new RuntimeException("Database operation failed", e);
            }
            if (onSuccess != null) {
                MAIN_HANDLER.post(() -> onSuccess.onResult(result));
            }
        });
    }
}
