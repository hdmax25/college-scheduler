package com.example.myapplication.data.local;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.myapplication.data.local.SchedulerContract.TaskEntry;
import com.example.myapplication.model.WorkTask;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Data Access Object (DAO) untuk operasi CRUD SQLite pada tabel {@code tasks}.
 */
public class WorkTaskDao {

    private static final String[] ALL_COLUMNS = {
            TaskEntry._ID,
            TaskEntry.COLUMN_NAME,
            TaskEntry.COLUMN_DUE_DATE_TIME,
            TaskEntry.COLUMN_COURSE,
            TaskEntry.COLUMN_IS_COMPLETED
    };

    private final SchedulerDbHelper dbHelper;

    public WorkTaskDao(SchedulerDbHelper dbHelper) {
        this.dbHelper = Objects.requireNonNull(dbHelper, "dbHelper must not be null");
    }

    /**
     * Mengambil seluruh data pekerjaan dari SQLite, urut berdasarkan ID pembuatan.
     */
    public List<WorkTask> getAllTasks() {
        List<WorkTask> tasks = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                TaskEntry.TABLE_NAME,
                ALL_COLUMNS,
                null,
                null,
                null,
                null,
                TaskEntry._ID + " ASC"
        )) {
            while (cursor.moveToNext()) {
                tasks.add(mapCursorToWorkTask(cursor));
            }
        }
        return tasks;
    }

    /**
     * Mengambil satu data pekerjaan berdasarkan ID, atau {@code null} jika tidak ditemukan.
     */
    public WorkTask getTaskById(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String selection = TaskEntry._ID + " = ?";
        String[] selectionArgs = {String.valueOf(id)};
        try (Cursor cursor = db.query(
                TaskEntry.TABLE_NAME,
                ALL_COLUMNS,
                selection,
                selectionArgs,
                null,
                null,
                null
        )) {
            if (cursor.moveToFirst()) {
                return mapCursorToWorkTask(cursor);
            }
        }
        return null;
    }

    /**
     * Menyimpan pekerjaan baru ke SQLite dan mengisi ID auto-increment ke objek {@code item}.
     */
    public void addTask(WorkTask item) {
        if (item == null) {
            throw new IllegalArgumentException("WorkTask must not be null");
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = toContentValues(item);
        long newId = db.insert(TaskEntry.TABLE_NAME, null, values);
        if (newId != -1) {
            item.setId(newId);
        }
    }

    /**
     * Memperbarui data pekerjaan berdasarkan ID. Mengembalikan {@code true} jika ada baris yang diperbarui.
     */
    public boolean updateTask(WorkTask updated) {
        if (updated == null) {
            return false;
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = toContentValues(updated);
        String whereClause = TaskEntry._ID + " = ?";
        String[] whereArgs = {String.valueOf(updated.getId())};
        int rowsAffected = db.update(TaskEntry.TABLE_NAME, values, whereClause, whereArgs);
        return rowsAffected > 0;
    }

    /**
     * Menghapus pekerjaan berdasarkan ID. Mengembalikan {@code true} jika ada baris yang terhapus.
     */
    public boolean deleteTask(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String whereClause = TaskEntry._ID + " = ?";
        String[] whereArgs = {String.valueOf(id)};
        int rowsAffected = db.delete(TaskEntry.TABLE_NAME, whereClause, whereArgs);
        return rowsAffected > 0;
    }

    /**
     * Memperbarui status selesai pekerjaan pada kolom {@code is_completed} (1 untuk selesai, 0 untuk belum).
     * Mengembalikan {@code true} jika ada baris yang diperbarui.
     */
    public boolean setTaskCompleted(long id, boolean isCompleted) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(TaskEntry.COLUMN_IS_COMPLETED, isCompleted ? 1 : 0);
        String whereClause = TaskEntry._ID + " = ?";
        String[] whereArgs = {String.valueOf(id)};
        int rowsAffected = db.update(TaskEntry.TABLE_NAME, values, whereClause, whereArgs);
        return rowsAffected > 0;
    }

    private ContentValues toContentValues(WorkTask item) {
        ContentValues values = new ContentValues();
        values.put(TaskEntry.COLUMN_NAME, item.getName());
        values.put(TaskEntry.COLUMN_DUE_DATE_TIME, item.getDueDateTime());
        values.put(TaskEntry.COLUMN_COURSE, item.getCourse());
        values.put(TaskEntry.COLUMN_IS_COMPLETED, item.isCompleted() ? 1 : 0);
        return values;
    }

    private WorkTask mapCursorToWorkTask(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(TaskEntry._ID));
        String name = cursor.getString(cursor.getColumnIndexOrThrow(TaskEntry.COLUMN_NAME));
        String dueDateTime = cursor.getString(cursor.getColumnIndexOrThrow(TaskEntry.COLUMN_DUE_DATE_TIME));
        String course = cursor.getString(cursor.getColumnIndexOrThrow(TaskEntry.COLUMN_COURSE));
        boolean isCompleted = cursor.getInt(cursor.getColumnIndexOrThrow(TaskEntry.COLUMN_IS_COMPLETED)) != 0;
        return new WorkTask(id, name, dueDateTime, course, isCompleted);
    }
}
