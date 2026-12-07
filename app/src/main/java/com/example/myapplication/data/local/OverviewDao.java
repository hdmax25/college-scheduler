package com.example.myapplication.data.local;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.myapplication.data.local.SchedulerContract.AssignmentEntry;
import com.example.myapplication.data.local.SchedulerContract.ExamEntry;
import com.example.myapplication.data.local.SchedulerContract.TaskEntry;
import com.example.myapplication.model.OverviewItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Data Access Object (DAO) untuk agregasi data ringkasan ({@link OverviewItem})
 * dari tabel {@code assignments}, {@code exams}, dan {@code tasks} menggunakan {@code UNION ALL}.
 */
public class OverviewDao {

    private static final String COL_ITEM_TYPE = "item_type";
    private static final String COL_ID = "_id";
    private static final String COL_NAME = "name";
    private static final String COL_DATE_TIME = "date_time";
    private static final String COL_COURSE = "course";
    private static final String COL_IS_COMPLETED = "is_completed";
    private static final String COL_LOCATION = "location";

    private static final String SQL_SELECT_ALL_OVERVIEW =
            "SELECT '" + OverviewItem.Type.ASSIGNMENT.name() + "' AS " + COL_ITEM_TYPE + ", "
                    + AssignmentEntry._ID + " AS " + COL_ID + ", "
                    + AssignmentEntry.COLUMN_NAME + " AS " + COL_NAME + ", "
                    + AssignmentEntry.COLUMN_DUE_DATE_TIME + " AS " + COL_DATE_TIME + ", "
                    + AssignmentEntry.COLUMN_COURSE + " AS " + COL_COURSE + ", "
                    + AssignmentEntry.COLUMN_IS_COMPLETED + " AS " + COL_IS_COMPLETED + ", "
                    + "NULL AS " + COL_LOCATION + " "
                    + "FROM " + AssignmentEntry.TABLE_NAME + " "
                    + "UNION ALL "
                    + "SELECT '" + OverviewItem.Type.EXAM.name() + "' AS " + COL_ITEM_TYPE + ", "
                    + ExamEntry._ID + " AS " + COL_ID + ", "
                    + ExamEntry.COLUMN_NAME + " AS " + COL_NAME + ", "
                    + ExamEntry.COLUMN_DATE_TIME + " AS " + COL_DATE_TIME + ", "
                    + ExamEntry.COLUMN_COURSE + " AS " + COL_COURSE + ", "
                    + ExamEntry.COLUMN_IS_COMPLETED + " AS " + COL_IS_COMPLETED + ", "
                    + ExamEntry.COLUMN_LOCATION + " AS " + COL_LOCATION + " "
                    + "FROM " + ExamEntry.TABLE_NAME + " "
                    + "UNION ALL "
                    + "SELECT '" + OverviewItem.Type.TASK.name() + "' AS " + COL_ITEM_TYPE + ", "
                    + TaskEntry._ID + " AS " + COL_ID + ", "
                    + TaskEntry.COLUMN_NAME + " AS " + COL_NAME + ", "
                    + TaskEntry.COLUMN_DUE_DATE_TIME + " AS " + COL_DATE_TIME + ", "
                    + TaskEntry.COLUMN_COURSE + " AS " + COL_COURSE + ", "
                    + TaskEntry.COLUMN_IS_COMPLETED + " AS " + COL_IS_COMPLETED + ", "
                    + "NULL AS " + COL_LOCATION + " "
                    + "FROM " + TaskEntry.TABLE_NAME + " "
                    + "ORDER BY " + COL_DATE_TIME + " COLLATE NOCASE ASC, "
                    + COL_NAME + " COLLATE NOCASE ASC";

    private final SchedulerDbHelper dbHelper;

    public OverviewDao(SchedulerDbHelper dbHelper) {
        this.dbHelper = Objects.requireNonNull(dbHelper, "dbHelper must not be null");
    }

    /**
     * Mengambil seluruh item gabungan (Tugas, Ujian, dan Pekerjaan) dari SQLite,
     * diurutkan awal berdasarkan tanggal/tenggat terdekat, lalu nama alfabetis.
     */
    public List<OverviewItem> getAllOverviewItems() {
        List<OverviewItem> items = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(SQL_SELECT_ALL_OVERVIEW, null)) {
            while (cursor.moveToNext()) {
                items.add(mapCursorToOverviewItem(cursor));
            }
        }
        return items;
    }

    private OverviewItem mapCursorToOverviewItem(Cursor cursor) {
        String typeStr = cursor.getString(cursor.getColumnIndexOrThrow(COL_ITEM_TYPE));
        OverviewItem.Type type = OverviewItem.Type.valueOf(typeStr);
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID));
        String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME));
        String dateTime = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE_TIME));
        String course = cursor.getString(cursor.getColumnIndexOrThrow(COL_COURSE));
        boolean isCompleted = cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_COMPLETED)) != 0;
        int locationIndex = cursor.getColumnIndexOrThrow(COL_LOCATION);
        String location = cursor.isNull(locationIndex) ? null : cursor.getString(locationIndex);
        return new OverviewItem(type, id, name, dateTime, course, isCompleted, location);
    }
}
