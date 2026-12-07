package com.example.myapplication;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.myapplication.data.local.AssignmentDao;
import com.example.myapplication.data.local.ExamDao;
import com.example.myapplication.data.local.OverviewDao;
import com.example.myapplication.data.local.SchedulerContract;
import com.example.myapplication.data.local.SchedulerDbHelper;
import com.example.myapplication.data.local.WorkTaskDao;
import com.example.myapplication.model.Assignment;
import com.example.myapplication.model.Exam;
import com.example.myapplication.model.OverviewItem;
import com.example.myapplication.model.WorkTask;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Instrumented test untuk memverifikasi agregasi {@link OverviewItem} dari tabel
 * {@code assignments}, {@code exams}, dan {@code tasks} pada {@link OverviewDao}.
 */
@RunWith(AndroidJUnit4.class)
public class OverviewDaoTest {

    private Context context;
    private SchedulerDbHelper dbHelper;
    private AssignmentDao assignmentDao;
    private ExamDao examDao;
    private WorkTaskDao workTaskDao;
    private OverviewDao overviewDao;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        context.deleteDatabase(SchedulerContract.DATABASE_NAME);
        dbHelper = new SchedulerDbHelper(context);
        assignmentDao = new AssignmentDao(dbHelper);
        examDao = new ExamDao(dbHelper);
        workTaskDao = new WorkTaskDao(dbHelper);
        overviewDao = new OverviewDao(dbHelper);
    }

    @After
    public void tearDown() {
        dbHelper.close();
        context.deleteDatabase(SchedulerContract.DATABASE_NAME);
    }

    @Test
    public void getAllOverviewItems_aggregatesAllTypesAndSortsByNearestDeadline() {
        Assignment assignment = new Assignment(
                "Tugas Basis Data",
                "2026-11-10 23:59",
                "Basis Data",
                false
        );
        Exam exam = new Exam(
                "UTS Pemrograman Bergerak",
                "2026-11-05 08:00",
                "Pemrograman Bergerak",
                "Lab Komputer 2",
                true
        );
        WorkTask task = new WorkTask(
                "Beli Buku Referensi",
                "2026-11-08 17:00",
                "Umum",
                false
        );

        assignmentDao.addAssignment(assignment);
        examDao.addExam(exam);
        workTaskDao.addTask(task);

        List<OverviewItem> items = overviewDao.getAllOverviewItems();
        assertEquals(3, items.size());

        // Indeks 0: Exam (2026-11-05 08:00)
        OverviewItem first = items.get(0);
        assertEquals(OverviewItem.Type.EXAM, first.getType());
        assertEquals(exam.getId(), first.getId());
        assertEquals("UTS Pemrograman Bergerak", first.getName());
        assertEquals("2026-11-05 08:00", first.getDateTime());
        assertEquals("Pemrograman Bergerak", first.getCourse());
        assertEquals("Lab Komputer 2", first.getLocation());
        assertTrue(first.isCompleted());

        // Indeks 1: WorkTask (2026-11-08 17:00)
        OverviewItem second = items.get(1);
        assertEquals(OverviewItem.Type.TASK, second.getType());
        assertEquals(task.getId(), second.getId());
        assertEquals("Beli Buku Referensi", second.getName());
        assertEquals("2026-11-08 17:00", second.getDateTime());
        assertEquals("Umum", second.getCourse());
        assertNull(second.getLocation());
        assertFalse(second.isCompleted());

        // Indeks 2: Assignment (2026-11-10 23:59)
        OverviewItem third = items.get(2);
        assertEquals(OverviewItem.Type.ASSIGNMENT, third.getType());
        assertEquals(assignment.getId(), third.getId());
        assertEquals("Tugas Basis Data", third.getName());
        assertEquals("2026-11-10 23:59", third.getDateTime());
        assertEquals("Basis Data", third.getCourse());
        assertNull(third.getLocation());
        assertFalse(third.isCompleted());
    }

    @Test
    public void getAllOverviewItems_sameDate_sortsByNameAscending() {
        assignmentDao.addAssignment(new Assignment("Zebra Tugas", "2026-11-10 12:00", "MK A", false));
        workTaskDao.addTask(new WorkTask("Alpha Pekerjaan", "2026-11-10 12:00", "MK B", false));

        List<OverviewItem> items = overviewDao.getAllOverviewItems();
        assertEquals(2, items.size());
        assertEquals("Alpha Pekerjaan", items.get(0).getName());
        assertEquals("Zebra Tugas", items.get(1).getName());
    }
}
