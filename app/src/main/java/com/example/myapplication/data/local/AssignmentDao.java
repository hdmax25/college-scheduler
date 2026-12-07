package com.example.myapplication.data.local;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.myapplication.data.local.SchedulerContract.AssignmentEntry;
import com.example.myapplication.model.Assignment;
import com.example.myapplication.util.ItemSorter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Data Access Object (DAO) untuk operasi CRUD SQLite pada tabel {@code assignments}.
 */
public class AssignmentDao {

    private static final String[] ALL_COLUMNS = {
            AssignmentEntry._ID,
            AssignmentEntry.COLUMN_NAME,
            AssignmentEntry.COLUMN_DUE_DATE_TIME,
            AssignmentEntry.COLUMN_COURSE,
            AssignmentEntry.COLUMN_IS_COMPLETED
    };

    private final SchedulerDbHelper dbHelper;

    public AssignmentDao(SchedulerDbHelper dbHelper) {
        this.dbHelper = Objects.requireNonNull(dbHelper, "dbHelper must not be null");
    }

    /**
     * Mengambil seluruh data tugas dari SQLite, urut berdasarkan ID pembuatan.
     */
    public List<Assignment> getAllAssignments() {
        List<Assignment> assignments = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                AssignmentEntry.TABLE_NAME,
                ALL_COLUMNS,
                null,
                null,
                null,
                null,
                AssignmentEntry._ID + " ASC"
        )) {
            while (cursor.moveToNext()) {
                assignments.add(mapCursorToAssignment(cursor));
            }
        }
        return assignments;
    }

    /**
     * Mengambil data tugas dari SQLite dengan filter status dan pengurutan di level query.
     *
     * @param filter filter status ({@link ItemSorter.FilterOption}), jika {@code null} dianggap {@code ALL}
     * @param sort   opsi urut ({@link ItemSorter.SortOption}), jika {@code null} dianggap {@code DATE}
     */
    public List<Assignment> getAssignments(ItemSorter.FilterOption filter, ItemSorter.SortOption sort) {
        String selection = null;
        String[] selectionArgs = null;
        if (filter == ItemSorter.FilterOption.COMPLETED) {
            selection = AssignmentEntry.COLUMN_IS_COMPLETED + " = ?";
            selectionArgs = new String[]{"1"};
        } else if (filter == ItemSorter.FilterOption.INCOMPLETE) {
            selection = AssignmentEntry.COLUMN_IS_COMPLETED + " = ?";
            selectionArgs = new String[]{"0"};
        }

        String orderBy = resolveOrderBy(sort);

        List<Assignment> assignments = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                AssignmentEntry.TABLE_NAME,
                ALL_COLUMNS,
                selection,
                selectionArgs,
                null,
                null,
                orderBy
        )) {
            while (cursor.moveToNext()) {
                assignments.add(mapCursorToAssignment(cursor));
            }
        }
        return assignments;
    }

    private String resolveOrderBy(ItemSorter.SortOption sort) {
        if (sort == ItemSorter.SortOption.NAME) {
            return AssignmentEntry.COLUMN_NAME + " COLLATE NOCASE ASC";
        } else if (sort == ItemSorter.SortOption.COURSE) {
            return AssignmentEntry.COLUMN_COURSE + " COLLATE NOCASE ASC";
        }
        return AssignmentEntry.COLUMN_DUE_DATE_TIME + " COLLATE NOCASE ASC";
    }

    /**
     * Mengambil satu data tugas berdasarkan ID, atau {@code null} jika tidak ditemukan.
     */
    public Assignment getAssignmentById(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String selection = AssignmentEntry._ID + " = ?";
        String[] selectionArgs = {String.valueOf(id)};
        try (Cursor cursor = db.query(
                AssignmentEntry.TABLE_NAME,
                ALL_COLUMNS,
                selection,
                selectionArgs,
                null,
                null,
                null
        )) {
            if (cursor.moveToFirst()) {
                return mapCursorToAssignment(cursor);
            }
        }
        return null;
    }

    /**
     * Menyimpan tugas baru ke SQLite dan mengisi ID auto-increment ke objek {@code item}.
     */
    public void addAssignment(Assignment item) {
        if (item == null) {
            throw new IllegalArgumentException("Assignment must not be null");
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = toContentValues(item);
        long newId = db.insert(AssignmentEntry.TABLE_NAME, null, values);
        if (newId != -1) {
            item.setId(newId);
        }
    }

    /**
     * Memperbarui data tugas berdasarkan ID. Mengembalikan {@code true} jika ada baris yang diperbarui.
     */
    public boolean updateAssignment(Assignment updated) {
        if (updated == null) {
            return false;
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = toContentValues(updated);
        String whereClause = AssignmentEntry._ID + " = ?";
        String[] whereArgs = {String.valueOf(updated.getId())};
        int rowsAffected = db.update(AssignmentEntry.TABLE_NAME, values, whereClause, whereArgs);
        return rowsAffected > 0;
    }

    /**
     * Menghapus tugas berdasarkan ID. Mengembalikan {@code true} jika ada baris yang terhapus.
     */
    public boolean deleteAssignment(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String whereClause = AssignmentEntry._ID + " = ?";
        String[] whereArgs = {String.valueOf(id)};
        int rowsAffected = db.delete(AssignmentEntry.TABLE_NAME, whereClause, whereArgs);
        return rowsAffected > 0;
    }

    /**
     * Memperbarui status selesai tugas pada kolom {@code is_completed} (1 untuk selesai, 0 untuk belum).
     * Mengembalikan {@code true} jika ada baris yang diperbarui.
     */
    public boolean setAssignmentCompleted(long id, boolean isCompleted) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(AssignmentEntry.COLUMN_IS_COMPLETED, isCompleted ? 1 : 0);
        String whereClause = AssignmentEntry._ID + " = ?";
        String[] whereArgs = {String.valueOf(id)};
        int rowsAffected = db.update(AssignmentEntry.TABLE_NAME, values, whereClause, whereArgs);
        return rowsAffected > 0;
    }

    private ContentValues toContentValues(Assignment item) {
        ContentValues values = new ContentValues();
        values.put(AssignmentEntry.COLUMN_NAME, item.getName());
        values.put(AssignmentEntry.COLUMN_DUE_DATE_TIME, item.getDueDateTime());
        values.put(AssignmentEntry.COLUMN_COURSE, item.getCourse());
        values.put(AssignmentEntry.COLUMN_IS_COMPLETED, item.isCompleted() ? 1 : 0);
        return values;
    }

    private Assignment mapCursorToAssignment(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(AssignmentEntry._ID));
        String name = cursor.getString(cursor.getColumnIndexOrThrow(AssignmentEntry.COLUMN_NAME));
        String dueDateTime = cursor.getString(cursor.getColumnIndexOrThrow(AssignmentEntry.COLUMN_DUE_DATE_TIME));
        String course = cursor.getString(cursor.getColumnIndexOrThrow(AssignmentEntry.COLUMN_COURSE));
        boolean isCompleted = cursor.getInt(cursor.getColumnIndexOrThrow(AssignmentEntry.COLUMN_IS_COMPLETED)) != 0;
        return new Assignment(id, name, dueDateTime, course, isCompleted);
    }
}
