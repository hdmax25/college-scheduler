package com.example.myapplication.data.local;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.myapplication.data.local.SchedulerContract.AssignmentEntry;
import com.example.myapplication.data.local.SchedulerContract.ClassEntry;
import com.example.myapplication.data.local.SchedulerContract.ExamEntry;
import com.example.myapplication.data.local.SchedulerContract.TaskEntry;

/**
 * Helper SQLite untuk membuat dan mengelola siklus hidup database {@code college_scheduler.db}.
 */
public class SchedulerDbHelper extends SQLiteOpenHelper {

    private static final String SQL_CREATE_CLASSES_TABLE =
            "CREATE TABLE " + ClassEntry.TABLE_NAME + " ("
                    + ClassEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + ClassEntry.COLUMN_NAME + " TEXT NOT NULL, "
                    + ClassEntry.COLUMN_DAYS + " TEXT, "
                    + ClassEntry.COLUMN_START_TIME + " TEXT, "
                    + ClassEntry.COLUMN_END_TIME + " TEXT, "
                    + ClassEntry.COLUMN_ROOM + " TEXT, "
                    + ClassEntry.COLUMN_SECTION + " TEXT, "
                    + ClassEntry.COLUMN_PROFESSOR + " TEXT"
                    + ");";

    private static final String SQL_CREATE_ASSIGNMENTS_TABLE =
            "CREATE TABLE " + AssignmentEntry.TABLE_NAME + " ("
                    + AssignmentEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + AssignmentEntry.COLUMN_NAME + " TEXT NOT NULL, "
                    + AssignmentEntry.COLUMN_DUE_DATE_TIME + " TEXT NOT NULL, "
                    + AssignmentEntry.COLUMN_COURSE + " TEXT NOT NULL, "
                    + AssignmentEntry.COLUMN_IS_COMPLETED + " INTEGER NOT NULL DEFAULT 0"
                    + ");";

    private static final String SQL_CREATE_EXAMS_TABLE =
            "CREATE TABLE " + ExamEntry.TABLE_NAME + " ("
                    + ExamEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + ExamEntry.COLUMN_NAME + " TEXT NOT NULL, "
                    + ExamEntry.COLUMN_DATE_TIME + " TEXT NOT NULL, "
                    + ExamEntry.COLUMN_COURSE + " TEXT NOT NULL, "
                    + ExamEntry.COLUMN_LOCATION + " TEXT, "
                    + ExamEntry.COLUMN_IS_COMPLETED + " INTEGER NOT NULL DEFAULT 0"
                    + ");";

    private static final String SQL_CREATE_TASKS_TABLE =
            "CREATE TABLE " + TaskEntry.TABLE_NAME + " ("
                    + TaskEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + TaskEntry.COLUMN_NAME + " TEXT NOT NULL, "
                    + TaskEntry.COLUMN_DUE_DATE_TIME + " TEXT NOT NULL, "
                    + TaskEntry.COLUMN_COURSE + " TEXT NOT NULL, "
                    + TaskEntry.COLUMN_IS_COMPLETED + " INTEGER NOT NULL DEFAULT 0"
                    + ");";

    public SchedulerDbHelper(Context context) {
        super(context, SchedulerContract.DATABASE_NAME, null, SchedulerContract.DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_CLASSES_TABLE);
        db.execSQL(SQL_CREATE_ASSIGNMENTS_TABLE);
        db.execSQL(SQL_CREATE_EXAMS_TABLE);
        db.execSQL(SQL_CREATE_TASKS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Migrasi bertahap agar data pengguna tetap aman saat versi skema bertambah.
        // Contoh untuk versi berikutnya:
        // if (oldVersion < 2) {
        //     db.execSQL("ALTER TABLE ...");
        // }
    }
}
