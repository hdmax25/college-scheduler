package com.example.myapplication.data.local;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.myapplication.data.local.SchedulerContract.ClassEntry;
import com.example.myapplication.model.CourseClass;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Data Access Object (DAO) untuk operasi CRUD SQLite pada tabel {@code classes}.
 */
public class ClassDao {

    private static final String[] ALL_COLUMNS = {
            ClassEntry._ID,
            ClassEntry.COLUMN_NAME,
            ClassEntry.COLUMN_DAYS,
            ClassEntry.COLUMN_START_TIME,
            ClassEntry.COLUMN_END_TIME,
            ClassEntry.COLUMN_ROOM,
            ClassEntry.COLUMN_SECTION,
            ClassEntry.COLUMN_PROFESSOR
    };

    private final SchedulerDbHelper dbHelper;

    public ClassDao(SchedulerDbHelper dbHelper) {
        this.dbHelper = Objects.requireNonNull(dbHelper, "dbHelper must not be null");
    }

    /**
     * Mengambil seluruh data kelas dari SQLite, urut berdasarkan ID pembuatan.
     */
    public List<CourseClass> getAllClasses() {
        List<CourseClass> classes = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                ClassEntry.TABLE_NAME,
                ALL_COLUMNS,
                null,
                null,
                null,
                null,
                ClassEntry._ID + " ASC"
        )) {
            while (cursor.moveToNext()) {
                classes.add(mapCursorToClass(cursor));
            }
        }
        return classes;
    }

    /**
     * Mengambil satu data kelas berdasarkan ID, atau {@code null} jika tidak ditemukan.
     */
    public CourseClass getClassById(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String selection = ClassEntry._ID + " = ?";
        String[] selectionArgs = {String.valueOf(id)};
        try (Cursor cursor = db.query(
                ClassEntry.TABLE_NAME,
                ALL_COLUMNS,
                selection,
                selectionArgs,
                null,
                null,
                null
        )) {
            if (cursor.moveToFirst()) {
                return mapCursorToClass(cursor);
            }
        }
        return null;
    }

    /**
     * Menyimpan kelas baru ke SQLite dan mengisi ID auto-increment ke objek {@code item}.
     */
    public void addClass(CourseClass item) {
        if (item == null) {
            throw new IllegalArgumentException("CourseClass must not be null");
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = toContentValues(item);
        long newId = db.insert(ClassEntry.TABLE_NAME, null, values);
        if (newId != -1) {
            item.setId(newId);
        }
    }

    /**
     * Memperbarui data kelas berdasarkan ID. Mengembalikan {@code true} jika ada baris yang diperbarui.
     */
    public boolean updateClass(CourseClass updated) {
        if (updated == null) {
            return false;
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = toContentValues(updated);
        String whereClause = ClassEntry._ID + " = ?";
        String[] whereArgs = {String.valueOf(updated.getId())};
        int rowsAffected = db.update(ClassEntry.TABLE_NAME, values, whereClause, whereArgs);
        return rowsAffected > 0;
    }

    /**
     * Menghapus kelas berdasarkan ID. Mengembalikan {@code true} jika ada baris yang terhapus.
     */
    public boolean deleteClass(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String whereClause = ClassEntry._ID + " = ?";
        String[] whereArgs = {String.valueOf(id)};
        int rowsAffected = db.delete(ClassEntry.TABLE_NAME, whereClause, whereArgs);
        return rowsAffected > 0;
    }

    private ContentValues toContentValues(CourseClass item) {
        ContentValues values = new ContentValues();
        values.put(ClassEntry.COLUMN_NAME, item.getName());
        values.put(ClassEntry.COLUMN_DAYS, item.getDays());
        values.put(ClassEntry.COLUMN_START_TIME, item.getStartTime());
        values.put(ClassEntry.COLUMN_END_TIME, item.getEndTime());
        values.put(ClassEntry.COLUMN_ROOM, item.getRoom());
        values.put(ClassEntry.COLUMN_SECTION, item.getSection());
        values.put(ClassEntry.COLUMN_PROFESSOR, item.getProfessor());
        return values;
    }

    private CourseClass mapCursorToClass(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(ClassEntry._ID));
        String name = cursor.getString(cursor.getColumnIndexOrThrow(ClassEntry.COLUMN_NAME));
        String days = cursor.getString(cursor.getColumnIndexOrThrow(ClassEntry.COLUMN_DAYS));
        String startTime = cursor.getString(cursor.getColumnIndexOrThrow(ClassEntry.COLUMN_START_TIME));
        String endTime = cursor.getString(cursor.getColumnIndexOrThrow(ClassEntry.COLUMN_END_TIME));
        String room = cursor.getString(cursor.getColumnIndexOrThrow(ClassEntry.COLUMN_ROOM));
        String section = cursor.getString(cursor.getColumnIndexOrThrow(ClassEntry.COLUMN_SECTION));
        String professor = cursor.getString(cursor.getColumnIndexOrThrow(ClassEntry.COLUMN_PROFESSOR));
        return new CourseClass(id, name, days, startTime, endTime, room, section, professor);
    }
}
