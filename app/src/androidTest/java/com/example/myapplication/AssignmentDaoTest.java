package com.example.myapplication;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.myapplication.data.local.AssignmentDao;
import com.example.myapplication.data.local.SchedulerContract;
import com.example.myapplication.data.local.SchedulerDbHelper;
import com.example.myapplication.model.Assignment;
import com.example.myapplication.util.ItemSorter;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Instrumented test untuk memverifikasi operasi CRUD SQLite dan persistensi status selesai
 * pada {@link AssignmentDao}.
 */
@RunWith(AndroidJUnit4.class)
public class AssignmentDaoTest {

    private Context context;
    private SchedulerDbHelper dbHelper;
    private AssignmentDao assignmentDao;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        context.deleteDatabase(SchedulerContract.DATABASE_NAME);
        dbHelper = new SchedulerDbHelper(context);
        assignmentDao = new AssignmentDao(dbHelper);
    }

    @After
    public void tearDown() {
        dbHelper.close();
        context.deleteDatabase(SchedulerContract.DATABASE_NAME);
    }

    @Test
    public void crudOperations_workCorrectly() {
        // 1. Insert
        Assignment created = new Assignment(
                "Tugas Praktikum SQLite",
                "2026-11-05 23:59",
                "Pemrograman Bergerak",
                false
        );
        assignmentDao.addAssignment(created);
        assertTrue(created.getId() > 0);

        // 2. Read by ID & Read All
        Assignment fetched = assignmentDao.getAssignmentById(created.getId());
        assertNotNull(fetched);
        assertEquals(created.getId(), fetched.getId());
        assertEquals("Tugas Praktikum SQLite", fetched.getName());
        assertEquals("2026-11-05 23:59", fetched.getDueDateTime());
        assertEquals("Pemrograman Bergerak", fetched.getCourse());
        assertFalse(fetched.isCompleted());

        List<Assignment> allAssignments = assignmentDao.getAllAssignments();
        assertEquals(1, allAssignments.size());
        assertEquals(created.getId(), allAssignments.get(0).getId());
        assertEquals("Tugas Praktikum SQLite", allAssignments.get(0).getName());

        // 3. Update
        fetched.setName("Tugas Praktikum SQLite Lanjut");
        fetched.setDueDateTime("2026-11-10 18:00");
        fetched.setCourse("Mobile Computing");
        fetched.setCompleted(true);
        assertTrue(assignmentDao.updateAssignment(fetched));

        Assignment updated = assignmentDao.getAssignmentById(created.getId());
        assertNotNull(updated);
        assertEquals("Tugas Praktikum SQLite Lanjut", updated.getName());
        assertEquals("2026-11-10 18:00", updated.getDueDateTime());
        assertEquals("Mobile Computing", updated.getCourse());
        assertTrue(updated.isCompleted());

        // Update non-existent ID returns false
        Assignment missing = new Assignment(99999L, "X", "2026-12-01 12:00", "MK", false);
        assertFalse(assignmentDao.updateAssignment(missing));

        // 4. Delete
        assertTrue(assignmentDao.deleteAssignment(created.getId()));
        assertNull(assignmentDao.getAssignmentById(created.getId()));
        assertTrue(assignmentDao.getAllAssignments().isEmpty());

        // Delete non-existent ID returns false
        assertFalse(assignmentDao.deleteAssignment(created.getId()));
    }

    @Test
    public void setAssignmentCompleted_persistsStatusCorrectly() {
        Assignment item = new Assignment(
                "Laporan Mingguan",
                "2026-11-12 20:00",
                "Rekayasa Perangkat Lunak",
                false
        );
        assignmentDao.addAssignment(item);
        long id = item.getId();
        assertTrue(id > 0);

        // Set completed = true
        assertTrue(assignmentDao.setAssignmentCompleted(id, true));
        Assignment completed = assignmentDao.getAssignmentById(id);
        assertNotNull(completed);
        assertTrue(completed.isCompleted());

        // Set completed = false
        assertTrue(assignmentDao.setAssignmentCompleted(id, false));
        Assignment uncompleted = assignmentDao.getAssignmentById(id);
        assertNotNull(uncompleted);
        assertFalse(uncompleted.isCompleted());

        // Non-existent ID returns false
        assertFalse(assignmentDao.setAssignmentCompleted(99999L, true));
    }

    @Test
    public void getAssignments_filtersAndSortsCorrectly() {
        assignmentDao.addAssignment(new Assignment("Zebra", "2026-11-20 23:59", "Basis Data", true));
        assignmentDao.addAssignment(new Assignment("Alpha", "2026-11-10 23:59", "Pemrograman", false));
        assignmentDao.addAssignment(new Assignment("Beta", "2026-11-15 23:59", "Algoritma", false));

        // Filter INCOMPLETE, sort DATE
        List<Assignment> incompleteByDate = assignmentDao.getAssignments(
                ItemSorter.FilterOption.INCOMPLETE, ItemSorter.SortOption.DATE);
        assertEquals(2, incompleteByDate.size());
        assertEquals("Alpha", incompleteByDate.get(0).getName());
        assertEquals("Beta", incompleteByDate.get(1).getName());

        // Filter COMPLETED
        List<Assignment> completed = assignmentDao.getAssignments(
                ItemSorter.FilterOption.COMPLETED, ItemSorter.SortOption.DATE);
        assertEquals(1, completed.size());
        assertEquals("Zebra", completed.get(0).getName());

        // Filter ALL, sort NAME
        List<Assignment> allByName = assignmentDao.getAssignments(
                ItemSorter.FilterOption.ALL, ItemSorter.SortOption.NAME);
        assertEquals(3, allByName.size());
        assertEquals("Alpha", allByName.get(0).getName());
        assertEquals("Beta", allByName.get(1).getName());
        assertEquals("Zebra", allByName.get(2).getName());

        // Filter ALL, sort COURSE
        List<Assignment> allByCourse = assignmentDao.getAssignments(
                ItemSorter.FilterOption.ALL, ItemSorter.SortOption.COURSE);
        assertEquals(3, allByCourse.size());
        assertEquals("Algoritma", allByCourse.get(0).getCourse());
        assertEquals("Basis Data", allByCourse.get(1).getCourse());
        assertEquals("Pemrograman", allByCourse.get(2).getCourse());
    }
}
