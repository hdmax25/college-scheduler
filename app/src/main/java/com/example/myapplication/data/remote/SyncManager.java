package com.example.myapplication.data.remote;

import android.content.Context;

import com.example.myapplication.R;
import com.example.myapplication.data.InMemoryRepository;
import com.example.myapplication.model.Assignment;
import com.example.myapplication.model.CourseClass;
import com.example.myapplication.model.Exam;
import com.example.myapplication.model.WorkTask;
import com.example.myapplication.util.DbExecutor;
import com.example.myapplication.util.NetworkUtils;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import retrofit2.Response;

/**
 * Mengelola sinkronisasi data antara SQLite lokal ({@link InMemoryRepository})
 * dan Web Service REST API ({@link ApiService}) di background thread.
 * Mengembalikan hasil sukses atau gagal ke UI melalui {@link SyncCallback} di main thread.
 */
public class SyncManager {

    public interface SyncCallback {
        void onSuccess(String message);

        void onError(String errorMessage);
    }

    private static volatile SyncManager instance;
    private static final ExecutorService NETWORK_EXECUTOR = Executors.newSingleThreadExecutor();
    private final AtomicBoolean isSyncing = new AtomicBoolean(false);

    private SyncManager() {
    }

    public static SyncManager getInstance() {
        if (instance == null) {
            synchronized (SyncManager.class) {
                if (instance == null) {
                    instance = new SyncManager();
                }
            }
        }
        return instance;
    }

    public boolean isSyncing() {
        return isSyncing.get();
    }

    /**
     * Menjalankan sinkronisasi satu kali secara asinkron.
     * Aman dipanggil saat offline: langsung mengembalikan pesan error tanpa mengganggu SQLite lokal.
     */
    public void syncNow(Context context, SyncCallback callback) {
        if (context == null) {
            return;
        }
        Context appContext = context.getApplicationContext();

        if (!NetworkUtils.isNetworkAvailable(appContext)) {
            if (callback != null) {
                DbExecutor.postToMain(() ->
                        callback.onError(appContext.getString(R.string.sync_error_offline))
                );
            }
            return;
        }

        if (!isSyncing.compareAndSet(false, true)) {
            return;
        }

        NETWORK_EXECUTOR.execute(() -> {
            try {
                InMemoryRepository repo = InMemoryRepository.getInstance();
                ApiService apiService = ApiClient.getService();

                SyncResponse payload = new SyncResponse(
                        true,
                        null,
                        repo.getAllClasses(),
                        repo.getAllAssignments(),
                        repo.getAllExams(),
                        repo.getAllTasks()
                );

                Response<SyncResponse> syncResponse = apiService.syncAll(payload).execute();
                if (syncResponse.isSuccessful() && syncResponse.body() != null) {
                    cacheSyncResponse(repo, syncResponse.body());
                    postSuccess(callback, appContext.getString(R.string.sync_success));
                    return;
                }

                // Jika endpoint /sync tidak tersedia (404), lakukan fetch-and-cache per resource
                if (syncResponse.code() == 404) {
                    int fetchStatus = fetchAndCacheIndividualResources(repo, apiService);
                    if (fetchStatus == 200) {
                        postSuccess(callback, appContext.getString(R.string.sync_success));
                    } else {
                        postError(callback, appContext.getString(R.string.sync_error_failed, fetchStatus));
                    }
                    return;
                }

                postError(callback, appContext.getString(R.string.sync_error_failed, syncResponse.code()));
            } catch (IOException e) {
                postError(callback, appContext.getString(R.string.sync_error_server_unreachable));
            } catch (Exception e) {
                postError(callback, appContext.getString(R.string.sync_error_server_unreachable));
            } finally {
                isSyncing.set(false);
            }
        });
    }

    private int fetchAndCacheIndividualResources(InMemoryRepository repo, ApiService apiService) throws IOException {
        Response<List<CourseClass>> classesResp = apiService.getClasses().execute();
        if (!classesResp.isSuccessful()) {
            return classesResp.code();
        }
        Response<List<Assignment>> assignmentsResp = apiService.getAssignments().execute();
        if (!assignmentsResp.isSuccessful()) {
            return assignmentsResp.code();
        }
        Response<List<Exam>> examsResp = apiService.getExams().execute();
        if (!examsResp.isSuccessful()) {
            return examsResp.code();
        }
        Response<List<WorkTask>> tasksResp = apiService.getTasks().execute();
        if (!tasksResp.isSuccessful()) {
            return tasksResp.code();
        }

        SyncResponse combined = new SyncResponse(
                true,
                null,
                classesResp.body(),
                assignmentsResp.body(),
                examsResp.body(),
                tasksResp.body()
        );
        cacheSyncResponse(repo, combined);
        return 200;
    }

    private void cacheSyncResponse(InMemoryRepository repo, SyncResponse remote) {
        if (remote.getClasses() != null) {
            Set<Long> existingIds = new HashSet<>();
            for (CourseClass c : repo.getAllClasses()) {
                existingIds.add(c.getId());
            }
            for (CourseClass remoteClass : remote.getClasses()) {
                if (remoteClass != null && !existingIds.contains(remoteClass.getId())) {
                    repo.addClass(remoteClass);
                }
            }
        }
        if (remote.getAssignments() != null) {
            Set<Long> existingIds = new HashSet<>();
            for (Assignment a : repo.getAllAssignments()) {
                existingIds.add(a.getId());
            }
            for (Assignment remoteAssignment : remote.getAssignments()) {
                if (remoteAssignment != null && !existingIds.contains(remoteAssignment.getId())) {
                    repo.addAssignment(remoteAssignment);
                }
            }
        }
        if (remote.getExams() != null) {
            Set<Long> existingIds = new HashSet<>();
            for (Exam e : repo.getAllExams()) {
                existingIds.add(e.getId());
            }
            for (Exam remoteExam : remote.getExams()) {
                if (remoteExam != null && !existingIds.contains(remoteExam.getId())) {
                    repo.addExam(remoteExam);
                }
            }
        }
        if (remote.getTasks() != null) {
            Set<Long> existingIds = new HashSet<>();
            for (WorkTask t : repo.getAllTasks()) {
                existingIds.add(t.getId());
            }
            for (WorkTask remoteTask : remote.getTasks()) {
                if (remoteTask != null && !existingIds.contains(remoteTask.getId())) {
                    repo.addTask(remoteTask);
                }
            }
        }
    }

    private void postSuccess(SyncCallback callback, String message) {
        if (callback != null) {
            DbExecutor.postToMain(() -> callback.onSuccess(message));
        }
    }

    private void postError(SyncCallback callback, String errorMessage) {
        if (callback != null) {
            DbExecutor.postToMain(() -> callback.onError(errorMessage));
        }
    }
}
