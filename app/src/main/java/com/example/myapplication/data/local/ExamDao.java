package com.example.myapplication.data.local;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.myapplication.data.local.SchedulerContract.ExamEntry;
import com.example.myapplication.model.Exam;
import com.example.myapplication.util.ItemSorter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Data Access Object (DAO) untuk operasi CRUD SQLite pada tabel {@code exams}.
 */
public class ExamDao {

    private static final String[] ALL_COLUMNS = {
            ExamEntry._ID,
            ExamEntry.COLUMN_NAME,
            ExamEntry.COLUMN_DATE_TIME,
            ExamEntry.COLUMN_COURSE,
            ExamEntry.COLUMN_LOCATION,
            ExamEntry.COLUMN_IS_COMPLETED
    };

    private final SchedulerDbHelper dbHelper;

    public ExamDao(SchedulerDbHelper dbHelper) {
        this.dbHelper = Objects.requireNonNull(dbHelper, "dbHelper must not be null");
    }

    /**
     * Mengambil seluruh data ujian dari SQLite, urut berdasarkan ID pembuatan.
     */
    public List<Exam> getAllExams() {
        List<Exam> exams = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                ExamEntry.TABLE_NAME,
                ALL_COLUMNS,
                null,
                null,
                null,
                null,
                ExamEntry._ID + " ASC"
        )) {
            while (cursor.moveToNext()) {
                exams.add(mapCursorToExam(cursor));
            }
        }
        return exams;
    }

    /**
     * Mengambil data ujian dari SQLite dengan filter status dan pengurutan di level query.
     *
     * @param filter filter status ({@link ItemSorter.FilterOption}), jika {@code null} dianggap {@code ALL}
     * @param sort   opsi urut ({@link ItemSorter.SortOption}), jika {@code null} dianggap {@code DATE}
     */
    public List<Exam> getExams(ItemSorter.FilterOption filter, ItemSorter.SortOption sort) {
        String selection = null;
        String[] selectionArgs = null;
        if (filter == ItemSorter.FilterOption.COMPLETED) {
            selection = ExamEntry.COLUMN_IS_COMPLETED + " = ?";
            selectionArgs = new String[]{"1"};
        } else if (filter == ItemSorter.FilterOption.INCOMPLETE) {
            selection = ExamEntry.COLUMN_IS_COMPLETED + " = ?";
            selectionArgs = new String[]{"0"};
        }

        String orderBy = resolveOrderBy(sort);

        List<Exam> exams = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                ExamEntry.TABLE_NAME,
                ALL_COLUMNS,
                selection,
                selectionArgs,
                null,
                null,
                orderBy
        )) {
            while (cursor.moveToNext()) {
                exams.add(mapCursorToExam(cursor));
            }
        }
        return exams;
    }

    private String resolveOrderBy(ItemSorter.SortOption sort) {
        if (sort == ItemSorter.SortOption.NAME) {
            return ExamEntry.COLUMN_NAME + " COLLATE NOCASE ASC";
        } else if (sort == ItemSorter.SortOption.COURSE) {
            return ExamEntry.COLUMN_COURSE + " COLLATE NOCASE ASC";
        }
        return ExamEntry.COLUMN_DATE_TIME + " COLLATE NOCASE ASC";
    }

    /**
     * Mengambil satu data ujian berdasarkan ID, atau {@code null} jika tidak ditemukan.
     */
    public Exam getExamById(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String selection = ExamEntry._ID + " = ?";
        String[] selectionArgs = {String.valueOf(id)};
        try (Cursor cursor = db.query(
                ExamEntry.TABLE_NAME,
                ALL_COLUMNS,
                selection,
                selectionArgs,
                null,
                null,
                null
        )) {
            if (cursor.moveToFirst()) {
                return mapCursorToExam(cursor);
            }
        }
        return null;
    }

    /**
     * Menyimpan ujian baru ke SQLite dan mengisi ID auto-increment ke objek {@code item}.
     */
    public void addExam(Exam item) {
        if (item == null) {
            throw new IllegalArgumentException("Exam must not be null");
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = toContentValues(item);
        long newId = db.insert(ExamEntry.TABLE_NAME, null, values);
        if (newId != -1) {
            item.setId(newId);
        }
    }

    /**
     * Memperbarui data ujian berdasarkan ID. Mengembalikan {@code true} jika ada baris yang diperbarui.
     */
    public boolean updateExam(Exam updated) {
        if (updated == null) {
            return false;
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = toContentValues(updated);
        String whereClause = ExamEntry._ID + " = ?";
        String[] whereArgs = {String.valueOf(updated.getId())};
        int rowsAffected = db.update(ExamEntry.TABLE_NAME, values, whereClause, whereArgs);
        return rowsAffected > 0;
    }

    /**
     * Menghapus ujian berdasarkan ID. Mengembalikan {@code true} jika ada baris yang terhapus.
     */
    public boolean deleteExam(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String whereClause = ExamEntry._ID + " = ?";
        String[] whereArgs = {String.valueOf(id)};
        int rowsAffected = db.delete(ExamEntry.TABLE_NAME, whereClause, whereArgs);
        return rowsAffected > 0;
    }

    /**
     * Memperbarui status selesai ujian pada kolom {@code is_completed} (1 untuk selesai, 0 untuk belum).
     * Mengembalikan {@code true} jika ada baris yang diperbarui.
     */
    public boolean setExamCompleted(long id, boolean isCompleted) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(ExamEntry.COLUMN_IS_COMPLETED, isCompleted ? 1 : 0);
        String whereClause = ExamEntry._ID + " = ?";
        String[] whereArgs = {String.valueOf(id)};
        int rowsAffected = db.update(ExamEntry.TABLE_NAME, values, whereClause, whereArgs);
        return rowsAffected > 0;
    }

    private ContentValues toContentValues(Exam item) {
        ContentValues values = new ContentValues();
        values.put(ExamEntry.COLUMN_NAME, item.getName());
        values.put(ExamEntry.COLUMN_DATE_TIME, item.getDateTime());
        values.put(ExamEntry.COLUMN_COURSE, item.getCourse());
        if (item.getLocation() == null) {
            values.putNull(ExamEntry.COLUMN_LOCATION);
        } else {
            values.put(ExamEntry.COLUMN_LOCATION, item.getLocation());
        }
        values.put(ExamEntry.COLUMN_IS_COMPLETED, item.isCompleted() ? 1 : 0);
        return values;
    }

    private Exam mapCursorToExam(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(ExamEntry._ID));
        String name = cursor.getString(cursor.getColumnIndexOrThrow(ExamEntry.COLUMN_NAME));
        String dateTime = cursor.getString(cursor.getColumnIndexOrThrow(ExamEntry.COLUMN_DATE_TIME));
        String course = cursor.getString(cursor.getColumnIndexOrThrow(ExamEntry.COLUMN_COURSE));
        int locationIndex = cursor.getColumnIndexOrThrow(ExamEntry.COLUMN_LOCATION);
        String location = cursor.isNull(locationIndex) ? null : cursor.getString(locationIndex);
        boolean isCompleted = cursor.getInt(cursor.getColumnIndexOrThrow(ExamEntry.COLUMN_IS_COMPLETED)) != 0;
        return new Exam(id, name, dateTime, course, location, isCompleted);
    }
}
