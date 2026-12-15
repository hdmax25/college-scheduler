package com.example.myapplication.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.example.myapplication.alarm.DeadlineAlarmScheduler;

import com.example.myapplication.data.local.AssignmentDao;
import com.example.myapplication.data.local.ClassDao;
import com.example.myapplication.data.local.ExamDao;
import com.example.myapplication.data.local.OverviewDao;
import com.example.myapplication.data.local.SchedulerContract.AssignmentEntry;
import com.example.myapplication.data.local.SchedulerContract.ClassEntry;
import com.example.myapplication.data.local.SchedulerContract.ExamEntry;
import com.example.myapplication.data.local.SchedulerContract.TaskEntry;
import com.example.myapplication.data.local.SchedulerDbHelper;
import com.example.myapplication.data.local.WorkTaskDao;
import com.example.myapplication.model.Assignment;
import com.example.myapplication.model.CourseClass;
import com.example.myapplication.model.Exam;
import com.example.myapplication.model.OverviewItem;
import com.example.myapplication.model.WorkTask;

import java.util.List;

/**
 * Repository utama sebagai Single Source of Truth untuk Activity dan Fragment.
 * Menggunakan SQLite melalui DAO ({@link ClassDao}, {@link AssignmentDao},
 * {@link ExamDao}, {@link WorkTaskDao}, dan {@link OverviewDao}) dengan tetap
 * mempertahankan seluruh signature metode publik agar UI tidak perlu diubah.
 */
public class InMemoryRepository {

    private static InMemoryRepository instance;
    private static Context appContext;

    private final SchedulerDbHelper dbHelper;
    private final ClassDao classDao;
    private final AssignmentDao assignmentDao;
    private final ExamDao examDao;
    private final WorkTaskDao taskDao;
    private final OverviewDao overviewDao;

    private InMemoryRepository(Context context) {
        this.dbHelper = new SchedulerDbHelper(context.getApplicationContext());
        this.classDao = new ClassDao(dbHelper);
        this.assignmentDao = new AssignmentDao(dbHelper);
        this.examDao = new ExamDao(dbHelper);
        this.taskDao = new WorkTaskDao(dbHelper);
        this.overviewDao = new OverviewDao(dbHelper);
    }

    /**
     * Menginisialisasi repository menggunakan Application Context.
     * Dipanggil satu kali di {@link com.example.myapplication.CollegeSchedulerApp#onCreate()}.
     */
    public static synchronized void init(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("Context must not be null");
        }
        if (appContext == null) {
            appContext = context.getApplicationContext();
        }
        if (instance == null) {
            instance = new InMemoryRepository(appContext);
        }
    }

    public static synchronized InMemoryRepository getInstance() {
        if (instance == null) {
            if (appContext == null) {
                throw new IllegalStateException(
                        "InMemoryRepository belum diinisialisasi. Pastikan CollegeSchedulerApp terdaftar di AndroidManifest.xml atau panggil InMemoryRepository.init(context)."
                );
            }
            instance = new InMemoryRepository(appContext);
        }
        return instance;
    }

    // ==========================================
    // METODE KELAS (CourseClass)
    // ==========================================

    public synchronized List<CourseClass> getAllClasses() {
        return classDao.getAllClasses();
    }

    public synchronized CourseClass getClassById(long id) {
        return classDao.getClassById(id);
    }

    public synchronized void addClass(CourseClass courseClass) {
        classDao.addClass(courseClass);
    }

    public synchronized boolean updateClass(CourseClass updated) {
        return classDao.updateClass(updated);
    }

    public synchronized boolean deleteClass(long id) {
        return classDao.deleteClass(id);
    }

    // ==========================================
    // METODE TUGAS (Assignment)
    // ==========================================

    public synchronized List<Assignment> getAllAssignments() {
        return assignmentDao.getAllAssignments();
    }

    public synchronized Assignment getAssignmentById(long id) {
        return assignmentDao.getAssignmentById(id);
    }

    public synchronized void addAssignment(Assignment assignment) {
        assignmentDao.addAssignment(assignment);
        if (appContext != null) {
            DeadlineAlarmScheduler.scheduleAssignmentAlarm(appContext, assignment);
        }
    }

    public synchronized boolean updateAssignment(Assignment updated) {
        boolean result = assignmentDao.updateAssignment(updated);
        if (result && appContext != null) {
            DeadlineAlarmScheduler.scheduleAssignmentAlarm(appContext, updated);
        }
        return result;
    }

    public synchronized boolean deleteAssignment(long id) {
        boolean result = assignmentDao.deleteAssignment(id);
        if (result && appContext != null) {
            DeadlineAlarmScheduler.cancelAssignmentAlarm(appContext, id);
        }
        return result;
    }

    public synchronized boolean setAssignmentCompleted(long id, boolean isCompleted) {
        boolean result = assignmentDao.setAssignmentCompleted(id, isCompleted);
        if (result && appContext != null) {
            if (isCompleted) {
                DeadlineAlarmScheduler.cancelAssignmentAlarm(appContext, id);
            } else {
                Assignment assignment = assignmentDao.getAssignmentById(id);
                DeadlineAlarmScheduler.scheduleAssignmentAlarm(appContext, assignment);
            }
        }
        return result;
    }

    // ==========================================
    // METODE UJIAN (Exam)
    // ==========================================

    public synchronized List<Exam> getAllExams() {
        return examDao.getAllExams();
    }

    public synchronized Exam getExamById(long id) {
        return examDao.getExamById(id);
    }

    public synchronized void addExam(Exam exam) {
        examDao.addExam(exam);
    }

    public synchronized boolean updateExam(Exam updated) {
        return examDao.updateExam(updated);
    }

    public synchronized boolean deleteExam(long id) {
        return examDao.deleteExam(id);
    }

    public synchronized boolean setExamCompleted(long id, boolean isCompleted) {
        return examDao.setExamCompleted(id, isCompleted);
    }

    // ==========================================
    // METODE PEKERJAAN (WorkTask)
    // ==========================================

    public synchronized List<WorkTask> getAllTasks() {
        return taskDao.getAllTasks();
    }

    public synchronized WorkTask getTaskById(long id) {
        return taskDao.getTaskById(id);
    }

    public synchronized void addTask(WorkTask task) {
        taskDao.addTask(task);
    }

    public synchronized boolean updateTask(WorkTask updated) {
        return taskDao.updateTask(updated);
    }

    public synchronized boolean deleteTask(long id) {
        return taskDao.deleteTask(id);
    }

    public synchronized boolean setTaskCompleted(long id, boolean isCompleted) {
        return taskDao.setTaskCompleted(id, isCompleted);
    }

    // ==========================================
    // METODE GABUNGAN RINGKASAN (OverviewItem)
    // ==========================================

    /**
     * Mengambil daftar gabungan dari Tugas (Assignment), Ujian (Exam), dan Pekerjaan (WorkTask).
     * Sesuai panduan FE-11 (FR-5).
     */
    public synchronized List<OverviewItem> getAllOverviewItems() {
        return overviewDao.getAllOverviewItems();
    }

    // ==========================================
    // HELPER TESTING
    // ==========================================

    public synchronized void clearAll() {
        if (appContext != null) {
            for (Assignment assignment : assignmentDao.getAllAssignments()) {
                DeadlineAlarmScheduler.cancelAssignmentAlarm(appContext, assignment.getId());
            }
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(ClassEntry.TABLE_NAME, null, null);
            db.delete(AssignmentEntry.TABLE_NAME, null, null);
            db.delete(ExamEntry.TABLE_NAME, null, null);
            db.delete(TaskEntry.TABLE_NAME, null, null);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public synchronized void resetToSampleData() {
        clearAll();
    }
}
