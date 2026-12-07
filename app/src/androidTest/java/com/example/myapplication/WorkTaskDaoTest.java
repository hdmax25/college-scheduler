package com.example.myapplication;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.myapplication.data.local.SchedulerContract;
import com.example.myapplication.data.local.SchedulerDbHelper;
import com.example.myapplication.data.local.WorkTaskDao;
import com.example.myapplication.model.WorkTask;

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
 * pada {@link WorkTaskDao}.
 */
@RunWith(AndroidJUnit4.class)
public class WorkTaskDaoTest {

    private Context context;
    private SchedulerDbHelper dbHelper;
    private WorkTaskDao workTaskDao;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        context.deleteDatabase(SchedulerContract.DATABASE_NAME);
        dbHelper = new SchedulerDbHelper(context);
        workTaskDao = new WorkTaskDao(dbHelper);
    }

    @After
    public void tearDown() {
        dbHelper.close();
        context.deleteDatabase(SchedulerContract.DATABASE_NAME);
    }

    @Test
    public void crudOperations_workCorrectly() {
        // 1. Insert
        WorkTask created = new WorkTask(
                "Persiapan Presentasi Proyek",
                "2026-11-08 19:00",
                "Rekayasa Perangkat Lunak",
                false
        );
        workTaskDao.addTask(created);
        assertTrue(created.getId() > 0);

        // 2. Read by ID & Read All
        WorkTask fetched = workTaskDao.getTaskById(created.getId());
        assertNotNull(fetched);
        assertEquals(created.getId(), fetched.getId());
        assertEquals("Persiapan Presentasi Proyek", fetched.getName());
        assertEquals("2026-11-08 19:00", fetched.getDueDateTime());
        assertEquals("Rekayasa Perangkat Lunak", fetched.getCourse());
        assertFalse(fetched.isCompleted());

        List<WorkTask> allTasks = workTaskDao.getAllTasks();
        assertEquals(1, allTasks.size());
        assertEquals(created.getId(), allTasks.get(0).getId());
        assertEquals("Persiapan Presentasi Proyek", allTasks.get(0).getName());

        // 3. Update
        fetched.setName("Finalisasi Slide Presentasi");
        fetched.setDueDateTime("2026-11-09 21:00");
        fetched.setCourse("Manajemen Proyek");
        fetched.setCompleted(true);
        assertTrue(workTaskDao.updateTask(fetched));

        WorkTask updated = workTaskDao.getTaskById(created.getId());
        assertNotNull(updated);
        assertEquals("Finalisasi Slide Presentasi", updated.getName());
        assertEquals("2026-11-09 21:00", updated.getDueDateTime());
        assertEquals("Manajemen Proyek", updated.getCourse());
        assertTrue(updated.isCompleted());

        // Update non-existent ID returns false
        WorkTask missing = new WorkTask(99999L, "X", "2026-12-01 12:00", "MK", false);
        assertFalse(workTaskDao.updateTask(missing));

        // 4. Delete
        assertTrue(workTaskDao.deleteTask(created.getId()));
        assertNull(workTaskDao.getTaskById(created.getId()));
        assertTrue(workTaskDao.getAllTasks().isEmpty());

        // Delete non-existent ID returns false
        assertFalse(workTaskDao.deleteTask(created.getId()));
    }

    @Test
    public void setTaskCompleted_persistsStatusCorrectly() {
        WorkTask item = new WorkTask(
                "Review Kode Kelompok",
                "2026-11-14 16:00",
                "Pemrograman Bergerak",
                false
        );
        workTaskDao.addTask(item);
        long id = item.getId();
        assertTrue(id > 0);

        // Set completed = true
        assertTrue(workTaskDao.setTaskCompleted(id, true));
        WorkTask completed = workTaskDao.getTaskById(id);
        assertNotNull(completed);
        assertTrue(completed.isCompleted());

        // Set completed = false
        assertTrue(workTaskDao.setTaskCompleted(id, false));
        WorkTask uncompleted = workTaskDao.getTaskById(id);
        assertNotNull(uncompleted);
        assertFalse(uncompleted.isCompleted());

        // Non-existent ID returns false
        assertFalse(workTaskDao.setTaskCompleted(99999L, true));
    }
}
