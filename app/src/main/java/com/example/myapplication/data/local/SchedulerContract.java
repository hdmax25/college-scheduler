package com.example.myapplication.data.local;

import android.provider.BaseColumns;

/**
 * Kontrak skema database SQLite untuk College Scheduler.
 * Memusatkan nama database, versi, nama tabel, dan nama kolom agar konsisten
 * dan terhindar dari kesalahan ketik pada query SQL.
 */
public final class SchedulerContract {

    public static final String DATABASE_NAME = "college_scheduler.db";
    public static final int DATABASE_VERSION = 1;

    private SchedulerContract() {
        // Mencegah instansiasi kelas kontrak.
    }

    /**
     * Kontrak tabel {@code classes} untuk entitas {@code CourseClass}.
     */
    public static final class ClassEntry implements BaseColumns {
        public static final String TABLE_NAME = "classes";
        public static final String COLUMN_NAME = "name";
        public static final String COLUMN_DAYS = "days";
        public static final String COLUMN_START_TIME = "start_time";
        public static final String COLUMN_END_TIME = "end_time";
        public static final String COLUMN_ROOM = "room";
        public static final String COLUMN_SECTION = "section";
        public static final String COLUMN_PROFESSOR = "professor";

        private ClassEntry() {
        }
    }

    /**
     * Kontrak tabel {@code assignments} untuk entitas {@code Assignment}.
     */
    public static final class AssignmentEntry implements BaseColumns {
        public static final String TABLE_NAME = "assignments";
        public static final String COLUMN_NAME = "name";
        public static final String COLUMN_DUE_DATE_TIME = "due_date_time";
        public static final String COLUMN_COURSE = "course";
        public static final String COLUMN_IS_COMPLETED = "is_completed";

        private AssignmentEntry() {
        }
    }

    /**
     * Kontrak tabel {@code exams} untuk entitas {@code Exam}.
     */
    public static final class ExamEntry implements BaseColumns {
        public static final String TABLE_NAME = "exams";
        public static final String COLUMN_NAME = "name";
        public static final String COLUMN_DATE_TIME = "date_time";
        public static final String COLUMN_COURSE = "course";
        public static final String COLUMN_LOCATION = "location";
        public static final String COLUMN_IS_COMPLETED = "is_completed";

        private ExamEntry() {
        }
    }

    /**
     * Kontrak tabel {@code tasks} untuk entitas {@code WorkTask}.
     */
    public static final class TaskEntry implements BaseColumns {
        public static final String TABLE_NAME = "tasks";
        public static final String COLUMN_NAME = "name";
        public static final String COLUMN_DUE_DATE_TIME = "due_date_time";
        public static final String COLUMN_COURSE = "course";
        public static final String COLUMN_IS_COMPLETED = "is_completed";

        private TaskEntry() {
        }
    }
}
